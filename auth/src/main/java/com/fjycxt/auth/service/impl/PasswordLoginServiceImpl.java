package com.fjycxt.auth.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fjycxt.api.utils.LogUtils;
import com.fjycxt.auth.service.PasswordLoginService;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.common.core.enums.LogRateEnum;
import com.fjycxt.common.core.utils.DateUtils;
import com.fjycxt.common.core.utils.JwtUtil;
import com.fjycxt.user.mapper.UserMapper;
import com.fjycxt.user.mapper.UserTypeMapper;
import com.fjycxt.user.pojo.entity.UserDo;
import com.fjycxt.user.pojo.entity.UserTypeDo;
import com.fjycxt.user.pojo.dto.PasswordLoginDto;
import com.fjycxt.auth.utils.PasswordLoginUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.io.IOException;
import java.util.Date;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class PasswordLoginServiceImpl implements PasswordLoginService {

    @Resource
    private PasswordLoginUtil passwordLoginUtil;

    @Resource
    private LogUtils logUtils;

    @Resource
    private UserMapper userMapper;

    @Resource
    private UserTypeMapper userTypeMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result<String> passwordLogin(PasswordLoginDto dto) {
        // 1. 先检查是否被锁定
        String lockKey = "login:lock:" + dto.getUsername();
        ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();

        // 检查用户是否被锁定
        String lockValue = valueOperations.get(lockKey);
        if (lockValue != null) {
            Long expireTime = stringRedisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
            return Result.error("账号已被锁定，请在" + expireTime + "秒后重试");
        }

        // 2. 验证码验证
        if (!StringUtils.hasText(dto.getCaptcha()) || !StringUtils.hasText(dto.getCaptchaKey())) {
            return Result.error("请输入验证码");
        }

        String storedCaptcha = valueOperations.get("captcha:" + dto.getCaptchaKey());
        if (storedCaptcha == null) {
            return Result.error("验证码已过期");
        }
        if (!dto.getCaptcha().equalsIgnoreCase(storedCaptcha)) {
            return Result.error("验证码错误");
        }
        stringRedisTemplate.delete("captcha:" + dto.getCaptchaKey());

        // 3. 查询用户
        UserDo user = userMapper.selectOne(new LambdaQueryWrapper<UserDo>().eq(UserDo::getUsername, dto.getUsername()));
        if(user == null){
            return Result.error("用户不存在");
        }
        Long disable = user.getDisable();
        Long deleted = user.getDeleted();
        if (disable != 0 || deleted != 0) {
            return Result.error("您的账号存在异常，请联系管理员!");
        }
        // 4. 验证密码
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            return passwordLoginUtil.handleFailedLogin(dto.getUsername(), user);
        }

        // 5. 密码正确，清除错误计数
        passwordLoginUtil.clearLoginFailureCount(dto.getUsername());

        // 6. 原有的登录成功逻辑
        Map<String, Object> claims = new ConcurrentHashMap<>();
        claims.put("id", user.getId());
        claims.put("userTypeDm", user.getUserTypeDm());
        claims.put("username", user.getUsername());
        String jwtToken = JwtUtil.genToken(claims);
        UserTypeDo userType = userTypeMapper.selectById(user.getUserTypeDm());

        // 将token存入Redis，设置过期时间12小时
        valueOperations.set(jwtToken, jwtToken, 12, TimeUnit.HOURS);

        // 更新最后登录时间
        Date now = new Date();
        user.setLastLoginTime(now);
        userMapper.updateById(user);
        String logStr = "[" + DateUtils.formatDateTime(now) + "]" + dto.getUsername() + "登录系统";
        logUtils.insertLog(user.getId(),user.getUsername(),logStr, user.getUserTypeDm(),  userType.getTypeName(), "login", LogRateEnum.INFO.getRate());
        return Result.success(user.getName()+"，欢迎登录房价预测系统",jwtToken);
    }

    @Override
    public Result<String> simpleLogin(String username, String password) {
        // 1. 先检查是否被锁定
        String lockKey = "login:lock:" + username;
        ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();

        // 检查用户是否被锁定
        String lockValue = valueOperations.get(lockKey);
        if (lockValue != null) {
            Long expireTime = stringRedisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
            return Result.error("账号已被锁定，请在" + expireTime + "秒后重试");
        }
        // 3. 查询用户
        UserDo user = userMapper.selectOne(new LambdaQueryWrapper<UserDo>().eq(UserDo::getUsername, username));
        if(user == null){
            return Result.error("用户不存在");
        }
        Long disable = user.getDisable();
        Long deleted = user.getDeleted();
        if (disable != 0 || deleted != 0) {
            return Result.error("您的账号存在异常，请联系管理员!");
        }
        // 4. 验证密码
        if (!BCrypt.checkpw(password, user.getPassword())) {
            return passwordLoginUtil.handleFailedLogin(username, user);
        }

        // 5. 密码正确，清除错误计数
        passwordLoginUtil.clearLoginFailureCount(username);

        // 6. 原有的登录成功逻辑
        Map<String, Object> claims = new ConcurrentHashMap<>();
        claims.put("id", user.getId());
        claims.put("userTypeDm", user.getUserTypeDm());
        claims.put("username", user.getUsername());
        String jwtToken = JwtUtil.genToken(claims);
        UserTypeDo userType = userTypeMapper.selectById(user.getUserTypeDm());

        // 将token存入Redis，设置过期时间12小时
        valueOperations.set(jwtToken, jwtToken, 12, TimeUnit.HOURS);

        // 更新最后登录时间
        Date now = new Date();
        user.setLastLoginTime(now);
        userMapper.updateById(user);
        String logStr = "[" + DateUtils.formatDateTime(now) + "]" + username + "登录系统";
        logUtils.insertLog(user.getId(),user.getUsername(),logStr, user.getUserTypeDm(),  userType.getTypeName(), "login", LogRateEnum.INFO.getRate());
        return Result.success(user.getName()+"，欢迎登录房价预测系统",jwtToken);
    }

    @Override
    public void getLineCaptchaStream(HttpServletResponse response) {
        try {
            // 生成验证码
            LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(200, 100,4,20);
            String code = lineCaptcha.getCode();
            String captchaKey = "captcha_" + UUID.randomUUID();

            // 存储到Redis
            ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();
            valueOperations.set("captcha:" + captchaKey, code, 5, TimeUnit.MINUTES);

            // 设置响应头
            response.setContentType("image/png");
            response.setHeader("Captcha-Key", captchaKey); // 在header中返回key
            response.setHeader("Access-Control-Expose-Headers", "Captcha-Key"); // 允许前端读取自定义header

            // 直接写入图片流
            lineCaptcha.write(response.getOutputStream());
        } catch (Exception e) {
            e.printStackTrace();
            try {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "生成验证码失败");
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }
}
