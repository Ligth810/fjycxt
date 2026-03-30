package com.fjycxt.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fjycxt.common.utils.JwtUtil;
import com.fjycxt.common.utils.LogUtils;
import com.fjycxt.common.utils.ThreadLocalUtil;
import com.fjycxt.mapper.UserMapper;
import com.fjycxt.mapper.UserTypeMapper;
import com.fjycxt.pojo.Do.UserDo;
import com.fjycxt.pojo.Do.UserTypeDo;
import com.fjycxt.pojo.Dto.sms.BindPhoneDto;
import com.fjycxt.pojo.Dto.sms.PhoneResetPasswordDto;
import com.fjycxt.pojo.Dto.sms.UnbindPhoneDto;
import com.fjycxt.common.domain.Result;
import com.fjycxt.pojo.Dto.sms.PhoneLoginDto;
import com.fjycxt.common.sms.config.AliyunSmsHelper;
import com.fjycxt.service.SmsService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@Transactional
public class SmsServiceImpl implements SmsService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private UserTypeMapper userTypeMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private LogUtils logUtils;

    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Resource
    private AliyunSmsHelper aliyunSmsHelper;

    // 统一使用相同的前缀风格
    private static final String PREFIX_VERIFICATION_CODE = "auth:verification:code:";      // 验证码存储
    private static final String PREFIX_VERIFICATION_CODE_FREQUENCY = "auth:verification:freq:"; // 频率限制

    @Override
    public Result<String> sendCode(String phone) {
        // 1. 检查是否频繁发送（1分钟内）
        String frequencyKey = PREFIX_VERIFICATION_CODE_FREQUENCY + phone; // 用于频率限制的key
        boolean isFrequent = Boolean.TRUE.equals(stringRedisTemplate.hasKey(frequencyKey));
        if (isFrequent) {
            // 获取剩余时间
            Long expireTime = stringRedisTemplate.getExpire(frequencyKey, TimeUnit.SECONDS);
            return Result.error("发送太频繁，请" + expireTime + "秒后再试");
        }

        // 2. 生成6位随机数字验证码
        String verificationCode = RandomUtil.randomNumbers(6);

        // 3. 删除该手机号之前的所有验证码记录
        String codeKey = PREFIX_VERIFICATION_CODE + phone;
        stringRedisTemplate.delete(codeKey);
//        try {
//            // 3. 同步发送短信
//            String signName = "速通互联验证码";
//            String templateCode = "100001";
//            String templateParam = String.format("{\"code\":\"%s\",\"min\":\"3\"}", verificationCode);
//
//            // 调用短信接口，这里假设sendMessage返回boolean或抛出异常
//            aliyunSmsHelper.sendMessage(signName, templateCode, phone, templateParam);
//
//            // 4. 发送成功存Redis
//            stringRedisTemplate.opsForValue().set(key, verificationCode, 3, TimeUnit.MINUTES);
//            return R.ok("验证码发送成功");
//        } catch (Exception e) {
//            return R.checkFail("短信发送失败，请稍后重试");
//        }
        // 4. 异步发送短信
        threadPoolTaskExecutor.submit(() -> {
            String signName = "速通互联验证码";
            String templateCode = "100001";
            String templateParam = String.format("{\"code\":\"%s\",\"min\":\"3\"}", verificationCode);

            // 调用短信接口
            aliyunSmsHelper.sendMessage(signName, templateCode, phone, templateParam);

            // 5. 发送成功，存储验证码（有效期3分钟）
            stringRedisTemplate.opsForValue().set(codeKey, verificationCode, 3, TimeUnit.MINUTES);

            // 6. 设置频率限制标记（有效期1分钟）
            stringRedisTemplate.opsForValue().set(frequencyKey, "1", 1, TimeUnit.MINUTES);
            log.info("短信发送成功，手机号: {}, 验证码: {}", phone, verificationCode);
        });
        return Result.success("验证码发送中");
    }

    @Override
    public Result<String> login(PhoneLoginDto dto) {

        // 查询用户
        QueryWrapper<UserDo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", dto.getPhone());
        UserDo user = userMapper.selectOne(queryWrapper);
        if (user == null){
            return Result.error("该手机号尚未绑定账号");
        }

        // 检查账号是否被禁用
        Long disable = user.getDisable();
        Long deleted = user.getDeleted();
        if (disable != 0 || deleted != 0) {
            return Result.error("您的账号存在异常，请联系管理员!");
        }

        // 先检查是否被锁定（使用手机号作为锁定key）
        String lockKey = "login:lock:" + dto.getPhone();
        ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();

        // 检查用户是否被锁定
        String lockValue = valueOperations.get(lockKey);
        if (lockValue != null) {
            Long expireTime = stringRedisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
            return Result.error("账号已被锁定，请在" + expireTime + "秒后重试");
        }

        // 从Redis获取验证码
        String key = PREFIX_VERIFICATION_CODE + dto.getPhone();
        String storedCode = valueOperations.get(key);
        if (storedCode == null) {
            return Result.error("验证码已过期");
        }
        if (!dto.getCode().equals(storedCode)) {
            // 验证码错误，处理失败计数
            return handlePhoneLoginFailed(dto.getPhone(), user);
        }
        // 验证成功后删除验证码
        stringRedisTemplate.delete(key);

        // 删除频率限制的key
        String frequencyKey = PREFIX_VERIFICATION_CODE_FREQUENCY + dto.getPhone();
        stringRedisTemplate.delete(frequencyKey);

        // 验证码正确，清除错误计数
        clearPhoneLoginFailureCount(dto.getPhone());

        // 登录成功逻辑
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        claims.put("userTypeDm", user.getUserTypeDm());
        claims.put("username", user.getUsername());
        String jwtToken = JwtUtil.genToken(claims);

        // 查询用户类型名称
        UserTypeDo userType = userTypeMapper.selectById(user.getUserTypeDm());

        // 将token存入Redis，设置过期时间12小时
        valueOperations.set(jwtToken, jwtToken, 12, TimeUnit.HOURS);

        // 更新最后登录时间
        Date now = new Date();
        user.setLastLoginTime(now);
        userMapper.updateById(user);

        // 创建日期格式化器，精确到毫秒
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        String logStr = "[" + formattedTime + "]" + user.getUsername() + "使用手机号登录系统";

        // 插入登录日志
        logUtils.insertLog(user.getId(), user.getUsername(), logStr, user.getUserTypeDm(), userType.getTypeName(), "login");
        return Result.success("登录成功", jwtToken);
    }

    /**
     * 处理手机号登录失败
     */
    private Result<String> handlePhoneLoginFailed(String phone, UserDo user) {
        String failKey = "login:fail:phone:" + phone;
        ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();

        // 获取当前失败次数
        String failCountStr = valueOperations.get(failKey);
        int failCount = failCountStr == null ? 0 : Integer.parseInt(failCountStr);

        // 失败次数加1
        failCount++;
        valueOperations.set(failKey, String.valueOf(failCount), 24, TimeUnit.HOURS);

        // 如果失败次数达到5次，锁定账号
        if (failCount >= 5) {
            String lockKey = "login:lock:" + phone;
            // 锁定15分钟
            valueOperations.set(lockKey, "locked", 15, TimeUnit.MINUTES);
            // 记录锁定日志（如果用户存在）
            if (user != null) {
                recordPhoneLockLog(user);
            }
            return Result.error("验证码错误次数过多，账号已被锁定15分钟");
        }

        // 返回剩余尝试次数
        int remainingAttempts = 5 - failCount;
        String errorMsg = "验证码错误或手机号未注册";
        if (remainingAttempts > 0) {
            errorMsg += "，剩余尝试次数：" + remainingAttempts + "次";
        }
        return Result.error(errorMsg);
    }

    /**
     * 清除手机号登录失败计数
     */
    private void clearPhoneLoginFailureCount(String phone) {
        String failKey = "login:fail:phone:" + phone;
        stringRedisTemplate.delete(failKey);
        // 同时清除锁定状态（如果存在）
        String lockKey = "login:lock:" + phone;
        stringRedisTemplate.delete(lockKey);
    }

    /**
     * 记录手机号登录锁定日志
     */
    private void recordPhoneLockLog(UserDo user) {
        try {
            Date now = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
            String formattedTime = sdf.format(now);
            String logStr = "[" + formattedTime + "]" + user.getUsername() + "因验证码错误次数过多被锁定";
            UserTypeDo userType = userTypeMapper.selectById(user.getUserTypeDm());
            logUtils.insertLog(user.getId(), user.getUsername(), logStr, user.getUserTypeDm(), userType.getTypeName(), "login");
        } catch (Exception e) {
            log.error("记录锁定日志失败", e);
        }
    }

    @Override
    public Result<String> bindPhone(BindPhoneDto dto) {

        ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();

        // 2. 从ThreadLocal获取当前用户信息
        Map<String, Object> claims = ThreadLocalUtil.get();
        String id = claims.get("id").toString();
        UserDo currentUser = userMapper.selectById(id);

        // 3. 检查用户是否已经绑定手机号
        if (currentUser.getPhone() != null && !currentUser.getPhone().isEmpty()) {
            return Result.error("您已经绑定了手机号");
        }

        // 4. 从Redis获取验证码并验证
        String key = PREFIX_VERIFICATION_CODE + dto.getPhone();
        String storedCode = valueOperations.get(key);
        if (storedCode == null) {
            return Result.error("验证码已过期，请重新获取");
        }

        if (!dto.getCode().equals(storedCode)) {
            // 验证码错误，可以添加错误计数逻辑
            return Result.error("验证码错误");
        }

        // 5. 验证成功后删除验证码
        stringRedisTemplate.delete(key);

        // 6. 检查该手机号是否已被其他账号绑定
        QueryWrapper<UserDo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", dto.getPhone());
        UserDo existingUser = userMapper.selectOne(queryWrapper);
        if (existingUser != null) {
            return Result.error("该手机号已被其他账号绑定");
        }

        // 7. 更新用户手机号
        Date now = new Date();
        currentUser.setPhone(dto.getPhone());
        currentUser.setUpdateTime(now);
        userMapper.updateById(currentUser);

        // 8. 记录操作日志
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        String logStr = "[" + formattedTime + "]" + currentUser.getUsername() + "绑定了手机号";

        logUtils.insertLog(currentUser.getId(), currentUser.getUsername(), logStr, currentUser.getUserTypeDm(), currentUser.getUserTypeName(), "system");
        return Result.success("手机号绑定成功");
    }

    @Override
    public Result<String> unbindPhone(UnbindPhoneDto dto) {

        // 1. 获取Redis操作对象
        ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();

        // 2. 从ThreadLocal获取当前用户信息
        Map<String, Object> claims = ThreadLocalUtil.get();
        String id = claims.get("id").toString();
        UserDo currentUser = userMapper.selectById(id);

        // 3. 检查用户是否已经绑定手机号
        String boundPhone = currentUser.getPhone();
        if (boundPhone == null || boundPhone.trim().isEmpty()) {
            return Result.error("您尚未绑定手机号，无需解绑");
        }

        // 4. 从Redis获取验证码并验证
        String key = PREFIX_VERIFICATION_CODE + currentUser.getPhone();
        String storedCode = valueOperations.get(key);
        if (storedCode == null) {
            return Result.error("验证码已过期，请重新获取");
        }

        if (!dto.getCode().equals(storedCode)) {
            // 验证码错误，可以添加错误计数逻辑
            return Result.error("验证码错误");
        }

        // 5. 验证成功后删除验证码
        stringRedisTemplate.delete(key);

        // 6. 更新用户手机号
        Date now = new Date();
        currentUser.setPhone("");
        currentUser.setUpdateTime(now);
        userMapper.updateById(currentUser);

        // 7. 记录操作日志
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        String logStr = "[" + formattedTime + "]" + currentUser.getUsername() + "解绑了手机号";

        logUtils.insertLog(currentUser.getId(), currentUser.getUsername(), logStr, currentUser.getUserTypeDm(), currentUser.getUserTypeName(), "system");
        return Result.success("手机号解绑成功");
    }

    @Override
    public Result<String> phoneResetPassword(PhoneResetPasswordDto dto) {
        ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();
        QueryWrapper<UserDo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", dto.getPhone());
        UserDo user = userMapper.selectOne(queryWrapper);
        if (user == null){
            return Result.error("该手机号尚未绑定账号");
        }
        String key = PREFIX_VERIFICATION_CODE + dto.getPhone();
        String storedCode = valueOperations.get(key);
        if (storedCode == null) {
            return Result.error("验证码已过期，请重新获取");
        }

        if (!dto.getCode().equals(storedCode)) {
            // 验证码错误，可以添加错误计数逻辑
            return Result.error("验证码错误");
        }
        if(!dto.getNewPassword().equals(dto.getConfirmPassword())){
            return Result.error("新密码与确认密码不一致");
        }
        Date now = new Date();
        user.setPassword(BCrypt.hashpw(dto.getNewPassword(), BCrypt.gensalt()));
        user.setUpdateTime(now);
        userMapper.updateById(user);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        stringRedisTemplate.delete(key);
        String logStr = "[" + formattedTime + "]" + user.getUserTypeName() + user.getUsername() + "通过手机号重置密码";
        logUtils.insertLog(user.getId(), user.getUsername(), logStr, user.getUserTypeDm(), user.getUserTypeName(), "system");
        return Result.success("重置密码成功");
    }
}
