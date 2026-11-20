package com.fjycxt.comapi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fjycxt.api.utils.LogUtils;
import com.fjycxt.common.core.utils.DateUtils;
import com.fjycxt.common.core.utils.ThreadLocalUtil;
import com.fjycxt.common.core.enums.LogRateEnum;
import com.fjycxt.common.core.enums.SmsEnum;
import com.fjycxt.user.mapper.UserMapper;
import com.fjycxt.user.pojo.entity.UserDo;
import com.fjycxt.comapi.pojo.dto.sms.BindPhoneDto;
import com.fjycxt.comapi.pojo.dto.sms.PhoneResetPasswordDto;
import com.fjycxt.comapi.pojo.dto.sms.UnbindPhoneDto;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.comapi.service.SmsService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.Map;

@Slf4j
@Service
@Transactional
public class SmsServiceImpl implements SmsService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private LogUtils logUtils;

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
        String key = SmsEnum.PREFIX_VERIFICATION_CODE.getMsg() + dto.getPhone();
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
        UserDo existingUser = userMapper.selectOne(new LambdaQueryWrapper<UserDo>().eq(UserDo::getPhone, dto.getPhone()));
        if (existingUser != null) {
            return Result.error("该手机号已被其他账号绑定");
        }

        // 7. 更新用户手机号
        Date now = new Date();
        currentUser.setPhone(dto.getPhone());
        currentUser.setUpdateTime(now);
        userMapper.updateById(currentUser);

        String logStr = "[" + DateUtils.formatDateTime(now) + "]" + currentUser.getUsername() + "绑定了手机号";
        logUtils.insertLog(currentUser.getId(), currentUser.getUsername(), logStr, currentUser.getUserTypeDm(), currentUser.getUserTypeName(), "system", LogRateEnum.INFO.getRate());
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
        String key = SmsEnum.PREFIX_VERIFICATION_CODE.getMsg() + currentUser.getPhone();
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
        String logStr = "[" + DateUtils.formatDateTime(now) + "]" + currentUser.getUsername() + "解绑了手机号";
        logUtils.insertLog(currentUser.getId(), currentUser.getUsername(), logStr, currentUser.getUserTypeDm(), currentUser.getUserTypeName(), "system", LogRateEnum.WARN.getRate());
        return Result.success("手机号解绑成功");
    }

    @Override
    public Result<String> phoneResetPassword(PhoneResetPasswordDto dto) {
        ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();
        LambdaQueryWrapper<UserDo> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(UserDo::getPhone, dto.getPhone());
        UserDo user = userMapper.selectOne(lambdaQueryWrapper);
        if (user == null){
            return Result.error("该手机号尚未绑定账号");
        }
        String key = SmsEnum.PREFIX_VERIFICATION_CODE.getMsg() + dto.getPhone();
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
        stringRedisTemplate.delete(key);
        String logStr = "[" + DateUtils.formatDateTime(now) + "]" + user.getUserTypeName() + user.getUsername() + "通过手机号重置密码";
        logUtils.insertLog(user.getId(), user.getUsername(), logStr, user.getUserTypeDm(), user.getUserTypeName(), "system", LogRateEnum.WARN.getRate());
        return Result.success("重置密码成功");
    }
}
