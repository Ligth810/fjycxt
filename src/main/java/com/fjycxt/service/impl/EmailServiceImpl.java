package com.fjycxt.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fjycxt.pojo.Dto.email.EmailCodeRequest;
import com.fjycxt.common.email.constant.EmailBusinessType;
import com.fjycxt.pojo.Dto.email.EmailResetPasswordDto;
import com.fjycxt.service.EmailService;
import com.fjycxt.common.email.utils.MailUtils;
import com.fjycxt.mapper.UserMapper;
import com.fjycxt.mapper.UserTypeMapper;
import com.fjycxt.pojo.Do.UserDo;
import com.fjycxt.pojo.Do.UserTypeDo;
import com.fjycxt.common.domain.Result;
import com.fjycxt.common.utils.LogUtils;
import com.fjycxt.common.utils.ThreadLocalUtil;
import jakarta.annotation.Resource;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Transactional
public class EmailServiceImpl implements EmailService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private UserTypeMapper userTypeMapper;

    @Resource
    private LogUtils logUtils;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    // 验证码有效期（分钟）
    private static final long CODE_EXPIRE_MINUTES = 5;

    // Redis key 前缀
    private static final String REDIS_KEY_PREFIX = "email:code:";

    // 发送频率限制（秒）- 如果需要保留频率限制，可以考虑基于IP或邮箱
    private static final long SEND_INTERVAL_SECONDS = 60;

    @Override
    public Result<String> sendVerificationCode(EmailCodeRequest request) {
        try {
            String email = request.getEmail();
            String businessType = StrUtil.isNotBlank(request.getBusinessType()) ? request.getBusinessType() : EmailBusinessType.DEFAULT;
            // 检查发送频率 - 如果需要保留，可以基于邮箱限制
            if (checkSendFrequency(email)) {
                return Result.error("发送过于频繁，请稍后再试");
            }
            // 生成验证码
            String code = RandomUtil.randomNumbers(6);
            // 构建邮件内容
            String emailContent = buildEmailContent(code, businessType);
            String emailSubject = buildEmailSubject(businessType);
            // 发送邮件
            String messageId = MailUtils.sendHtml(email, emailSubject, emailContent);
            if (StrUtil.isNotBlank(messageId)) {
                // 保存验证码到Redis
                String redisKey = buildKey(email);
                redisTemplate.opsForValue().set(redisKey, code, CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);
                // 设置发送频率限制
                String lockKey = buildFrequencyKey(email);
                redisTemplate.opsForValue().set(lockKey, "1", SEND_INTERVAL_SECONDS, TimeUnit.SECONDS);
                return Result.success("验证码发送成功");
            } else {
                return Result.error("验证码发送失败");
            }
        } catch (Exception e) {
            return Result.error("系统异常，请稍后重试");
        }
    }

    @Override
    public Result<String> verifyCode(String email, String code, String businessType) {
        if (StrUtil.isBlank(email) || StrUtil.isBlank(code)) {
            return Result.error("邮箱或验证码不能为空");
        }
        String redisKey = buildKey(email);
        String storedCode = redisTemplate.opsForValue().get(redisKey);
        if (StrUtil.isBlank(storedCode)) {
            return Result.error("验证码已过期或不存在");
        }
        if (!code.equals(storedCode)) {
            return Result.error("验证码不正确");
        }
        // 验证成功后删除验证码（防止重复使用）
        redisTemplate.delete(redisKey);
        return Result.success("验证成功");
    }

    @Override
    public boolean checkCodeExists(String email, String businessType) {
        String redisKey = buildKey(email);
        String storedCode = redisTemplate.opsForValue().get(redisKey);
        return StrUtil.isNotBlank(storedCode);
    }

    @Override
    public Result<String> changeEmail(String email, String code) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String id = (String) claims.get("id");
        String username= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        if (StrUtil.isBlank(email) || StrUtil.isBlank(code)) {
            return Result.error("邮箱或验证码不能为空");
        }
        // 查询用户
        LambdaQueryWrapper<UserDo> lambdaQueryWrapper = Wrappers.lambdaQuery();
        lambdaQueryWrapper.eq(UserDo::getEmail, email);
        UserDo user1 = userMapper.selectOne(lambdaQueryWrapper);
        if (user1 != null) {
            return Result.error("邮箱已与其他账号绑定");
        }
        String redisKey = buildKey(email);
        String storedCode = redisTemplate.opsForValue().get(redisKey);
        if (StrUtil.isBlank(storedCode)) {
            return Result.error("验证码已过期或不存在");
        }
        if (!code.equals(storedCode)) {
            return Result.error("验证码不正确");
        }
        Date now = new Date();
        // 创建日期格式化器，精确到毫秒
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        UserDo user = userMapper.selectById(id);
        UserTypeDo userType= userTypeMapper.selectById(Long.valueOf(typeDm));
        user.setEmail(email);
        user.setUpdateTime(now);
        userMapper.updateById(user);
        // 验证成功后删除验证码（防止重复使用）
        redisTemplate.delete(redisKey);
        String logStr = "[" + formattedTime + "]" + userType.getTypeName()+username  + "修改了邮箱信息";
        logUtils.insertLog(id,username,logStr, userType.getTypeDm(), userType.getTypeName(), "system");
        return Result.success("修改邮箱成功");
    }

    @Override
    public Result<String> deleteEmail(String email, String code) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String id = (String) claims.get("id");
        String username = (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");

        if (StrUtil.isBlank(email) || StrUtil.isBlank(code)) {
            return Result.error("邮箱或验证码不能为空");
        }

        String redisKey = buildKey(email);
        String storedCode = redisTemplate.opsForValue().get(redisKey);
        if (StrUtil.isBlank(storedCode)) {
            return Result.error("验证码已过期或不存在");
        }
        if (!code.equals(storedCode)) {
            return Result.error("验证码不正确");
        }

        Date now = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);

        // 使用 UpdateWrapper
        LambdaUpdateWrapper<UserDo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(UserDo::getId, id).set(UserDo::getEmail, null).set(UserDo::getUpdateTime, now);
        userMapper.update(null, updateWrapper);
        UserTypeDo userType = userTypeMapper.selectById(Long.valueOf(typeDm));

        // 验证成功后删除验证码
        redisTemplate.delete(redisKey);
        String logStr = "[" + formattedTime + "]" + userType.getTypeName() + username + "解绑了邮箱信息";
        logUtils.insertLog(id, username, logStr, userType.getTypeDm(), userType.getTypeName(), "system");
        return Result.success("解绑邮箱成功");
    }

    @Override
    public Result<String> emailResetPassword(EmailResetPasswordDto dto) {
        LambdaQueryWrapper<UserDo> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(UserDo::getEmail, dto.getEmail());
        UserDo user = userMapper.selectOne(lambdaQueryWrapper);
        if (user == null){
            return Result.error("该邮箱尚未绑定账号");
        }
        String redisKey = buildKey(dto.getEmail());
        String storedCode = redisTemplate.opsForValue().get(redisKey);
        if (StrUtil.isBlank(storedCode)) {
            return Result.error("验证码已过期或不存在");
        }
        if (!dto.getCode().equals(storedCode)) {
            return Result.error("验证码不正确");
        }
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            return Result.error("新密码与确认密码不一致");
        }
        Date now = new Date();
        user.setPassword(BCrypt.hashpw(dto.getNewPassword(), BCrypt.gensalt()));
        user.setUpdateTime(now);
        userMapper.updateById(user);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        redisTemplate.delete(redisKey);
        String logStr = "[" + formattedTime + "]" + user.getUserTypeName() + user.getUsername() + "通过邮箱重置密码";
        logUtils.insertLog(user.getId(), user.getUsername(), logStr, user.getUserTypeDm(), user.getUserTypeName(), "system");
        return Result.success("重置密码成功");
    }

    // ==================== 私有方法 ====================

    /**
     * 构建Redis Key
     * @param email 邮箱
     * @return Redis key
     */
    private String buildKey(String email) {
        return REDIS_KEY_PREFIX + email;
    }

    /**
     * 构建频率限制的Redis Key
     * @param email 邮箱
     * @return Redis key
     */
    private String buildFrequencyKey(String email) {
        return REDIS_KEY_PREFIX + "lock:" + email;
    }

    /**
     * 构建邮件主题
     */
    private String buildEmailSubject(String businessType) {
        switch (businessType) {
            case EmailBusinessType.USER_REGISTER:
                return "账号注册验证码";
            case EmailBusinessType.RESET_PASSWORD:
                return "密码重置验证码";
            case EmailBusinessType.USER_LOGIN:
                return "登录验证码";
            case EmailBusinessType.CHANGE_EMAIL:
                return "修改邮箱验证码";
            case EmailBusinessType.BIND_EMAIL:
                return "绑定邮箱验证码";
            case EmailBusinessType.UNBIND_EMAIL:
                return "解绑邮箱验证码";
            case EmailBusinessType.PAYMENT_VERIFY:
                return "支付验证码";
            case EmailBusinessType.IDENTITY_VERIFY:
                return "身份验证码";
            case EmailBusinessType.SECURITY_OPERATION:
                return "安全操作验证码";
            case EmailBusinessType.TEST:
                return "测试验证码";
            default:
                return "邮箱验证码";
        }
    }

    /**
     * 获取操作描述
     */
    private String getOperationDescription(String businessType) {
        switch (businessType) {
            case EmailBusinessType.USER_REGISTER:
                return "账号注册";
            case EmailBusinessType.RESET_PASSWORD:
                return "密码重置";
            case EmailBusinessType.USER_LOGIN:
                return "登录验证";
            case EmailBusinessType.CHANGE_EMAIL:
                return "修改邮箱";
            case EmailBusinessType.BIND_EMAIL:
                return "绑定邮箱";
            case EmailBusinessType.UNBIND_EMAIL:
                return "解绑邮箱";
            case EmailBusinessType.PAYMENT_VERIFY:
                return "支付验证";
            case EmailBusinessType.IDENTITY_VERIFY:
                return "身份验证";
            case EmailBusinessType.SECURITY_OPERATION:
                return "安全操作";
            case EmailBusinessType.TEST:
                return "测试";
            default:
                return "邮箱验证";
        }
    }

    /**
     * 构建邮件内容
     */
    private String buildEmailContent(String code, String businessType) {
        String operation = getOperationDescription(businessType);

        String emailTemplate = """
            <h2 style="margin: 5px 0px; ">
                <font color="#333333" style="line-height: 20px; ">
                    <font style="line-height: 22px; " size="4">
                        尊敬的用户：</font>
                </font>
            </h2>
            <p>您好！感谢您使用房价预测系统，您正在进行%s操作，验证码为：<font color="#ff8c00">%s</font>，有效期5分钟，请尽快填写验证码完成操作！</p><br>
            <div style="width:100%%;margin:0 auto;">
                <div style="padding:10px 10px 0;border-top:1px solid #ccc;color:#747474;margin-bottom:20px;line-height:1.3em;font-size:12px;">
                    <p>房价预测系统</p>
                    <p>联系我们：15078314216</p>
                    <br>
                    <p>此为系统邮件，请勿回复</p>
                </div>
            </div>
        """;
        return String.format(emailTemplate, operation, code, operation.toLowerCase(), code);
    }

    /**
     * 检查发送频率
     */
    private boolean checkSendFrequency(String email) {
        String lockKey = buildFrequencyKey(email);
        Boolean hasKey = redisTemplate.hasKey(lockKey);
        return hasKey != null && hasKey;
    }
}