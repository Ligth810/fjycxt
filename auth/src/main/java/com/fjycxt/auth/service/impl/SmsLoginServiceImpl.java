package com.fjycxt.auth.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fjycxt.api.utils.LogUtils;
import com.fjycxt.auth.service.SmsLoginService;
import com.fjycxt.auth.utils.PhoneLoginUtil;
import com.fjycxt.comapi.pojo.Dto.sms.PhoneLoginDto;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.common.core.enums.LogRateEnum;
import com.fjycxt.common.core.enums.SmsEnum;
import com.fjycxt.common.sms.config.AliyunSmsHelper;
import com.fjycxt.common.core.utils.DateUtils;
import com.fjycxt.common.core.utils.JwtUtil;
import com.fjycxt.user.mapper.UserMapper;
import com.fjycxt.user.mapper.UserTypeMapper;
import com.fjycxt.user.pojo.Do.UserDo;
import com.fjycxt.user.pojo.Do.UserTypeDo;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class SmsLoginServiceImpl implements SmsLoginService {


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

    @Resource
    private PhoneLoginUtil phoneLoginUtil;

    @Override
    public Result<String> sendCode(String phone) {
        // 1. 检查是否频繁发送（1分钟内）
        String frequencyKey = SmsEnum.PREFIX_VERIFICATION_CODE_FREQUENCY.getMsg() + phone; // 用于频率限制的key
        boolean isFrequent = Boolean.TRUE.equals(stringRedisTemplate.hasKey(frequencyKey));
        if (isFrequent) {
            // 获取剩余时间
            Long expireTime = stringRedisTemplate.getExpire(frequencyKey, TimeUnit.SECONDS);
            return Result.error("发送太频繁，请" + expireTime + "秒后再试");
        }

        // 2. 生成6位随机数字验证码
        String verificationCode = RandomUtil.randomNumbers(6);

        // 3. 删除该手机号之前的所有验证码记录
        String codeKey = SmsEnum.PREFIX_VERIFICATION_CODE.getMsg() + phone;
        stringRedisTemplate.delete(codeKey);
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
        UserDo user = userMapper.selectOne(new LambdaQueryWrapper<UserDo>().eq(UserDo::getPhone, dto.getPhone()));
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
        String key = SmsEnum.PREFIX_VERIFICATION_CODE.getMsg() + dto.getPhone();
        String storedCode = valueOperations.get(key);
        if (storedCode == null) {
            return Result.error("验证码已过期");
        }
        if (!dto.getCode().equals(storedCode)) {
            // 验证码错误，处理失败计数
            return phoneLoginUtil.handlePhoneLoginFailed(dto.getPhone(), user);
        }
        // 验证成功后删除验证码
        stringRedisTemplate.delete(key);

        // 删除频率限制的key
        String frequencyKey = SmsEnum.PREFIX_VERIFICATION_CODE_FREQUENCY.getMsg() + dto.getPhone();
        stringRedisTemplate.delete(frequencyKey);

        // 验证码正确，清除错误计数
        phoneLoginUtil.clearPhoneLoginFailureCount(dto.getPhone());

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

        String logStr = "[" + DateUtils.formatDateTime(now) + "]" + user.getUsername() + "使用手机号登录系统";
        logUtils.insertLog(user.getId(), user.getUsername(), logStr, user.getUserTypeDm(), userType.getTypeName(), "login", LogRateEnum.INFO.getRate());
        return Result.success(user.getName()+"，欢迎登录房价预测系统",jwtToken);
    }
}
