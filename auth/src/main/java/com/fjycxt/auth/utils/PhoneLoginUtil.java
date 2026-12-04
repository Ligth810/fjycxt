package com.fjycxt.auth.utils;

import com.fjycxt.common.core.domain.Result;
import com.fjycxt.common.core.enums.LogRateEnum;
import com.fjycxt.api.utils.LogUtils;
import com.fjycxt.common.core.utils.SpringUtils;
import com.fjycxt.user.mapper.UserTypeMapper;
import com.fjycxt.user.pojo.entity.UserDo;
import com.fjycxt.user.pojo.entity.UserTypeDo;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class PhoneLoginUtil {

    private static final StringRedisTemplate stringRedisTemplate = SpringUtils.getBean(StringRedisTemplate.class);
    private static final UserTypeMapper userTypeMapper = SpringUtils.getBean(UserTypeMapper.class);

    /**
     * 处理手机号登录失败
     */
    public static Result<String> handlePhoneLoginFailed(String phone, UserDo user) {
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
    public static void clearPhoneLoginFailureCount(String phone) {
        String failKey = "login:fail:phone:" + phone;
        stringRedisTemplate.delete(failKey);
        // 同时清除锁定状态（如果存在）
        String lockKey = "login:lock:" + phone;
        stringRedisTemplate.delete(lockKey);
    }

    /**
     * 记录手机号登录锁定日志
     */
    private static void recordPhoneLockLog(UserDo user) {
        try {
            Date now = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
            String formattedTime = sdf.format(now);
            String logStr = "[" + formattedTime + "]" + user.getUsername() + "因验证码错误次数过多被锁定";
            UserTypeDo userType = userTypeMapper.selectById(user.getUserTypeDm());
            LogUtils.insertLog(user.getId(), user.getUsername(), logStr, user.getUserTypeDm(), userType.getTypeName(), "login", LogRateEnum.ERROR.getRate());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
