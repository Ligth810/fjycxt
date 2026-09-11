package com.fjycxt.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fjycxt.common.enums.LogRateEnum;
import com.fjycxt.common.utils.DateUtils;
import com.fjycxt.common.utils.MailUtil;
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
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result<String> sendVerificationCode(EmailCodeRequest request) {
        String email = request.getEmail();
        String businessType = StrUtil.isNotBlank(request.getBusinessType()) ? request.getBusinessType() : EmailBusinessType.DEFAULT;
        // 检查发送频率 - 如果需要保留，可以基于邮箱限制
        String lockKey = MailUtil.buildFrequencyKey(email);
        if (stringRedisTemplate.hasKey(lockKey)) {
            return Result.error("发送过于频繁，请稍后再试");
        }
        // 生成验证码
        threadPoolTaskExecutor.submit(() -> {
            String code = RandomUtil.randomNumbers(6);
            // 构建邮件内容
            String emailContent = MailUtil.buildEmailContent(code, businessType);
            String emailSubject = MailUtil.buildEmailSubject(businessType);
            // 发送邮件
            MailUtils.sendHtml(email, emailSubject, emailContent);
            // 保存验证码到Redis
            String redisKey = MailUtil.buildKey(email);
            stringRedisTemplate.opsForValue().set(redisKey, code, 5, TimeUnit.MINUTES);
            // 设置发送频率限制
            stringRedisTemplate.opsForValue().set(MailUtil.buildFrequencyKey(email), "1", 1, TimeUnit.MINUTES);
        });
        return Result.success("验证码已发送");
    }

    @Override
    public Result<String> verifyCode(String email, String code, String businessType) {
        if (StrUtil.isBlank(email) || StrUtil.isBlank(code)) {
            return Result.error("邮箱或验证码不能为空");
        }
        String redisKey = MailUtil.buildKey(email);
        String storedCode = stringRedisTemplate.opsForValue().get(redisKey);
        if (StrUtil.isBlank(storedCode)) {
            return Result.error("验证码已过期或不存在");
        }
        if (!code.equals(storedCode)) {
            return Result.error("验证码不正确");
        }
        // 验证成功后删除验证码（防止重复使用）
        stringRedisTemplate.delete(redisKey);
        return Result.success("验证成功");
    }

    @Override
    public boolean checkCodeExists(String email, String businessType) {
        String redisKey = MailUtil.buildKey(email);
        String storedCode = stringRedisTemplate.opsForValue().get(redisKey);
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
        String redisKey = MailUtil.buildKey(email);
        String storedCode = stringRedisTemplate.opsForValue().get(redisKey);
        if (StrUtil.isBlank(storedCode)) {
            return Result.error("验证码已过期或不存在");
        }
        if (!code.equals(storedCode)) {
            return Result.error("验证码不正确");
        }
        Date now = new Date();
        UserDo user = userMapper.selectById(id);
        UserTypeDo userType= userTypeMapper.selectById(Long.valueOf(typeDm));
        user.setEmail(email);
        user.setUpdateTime(now);
        userMapper.updateById(user);
        // 验证成功后删除验证码（防止重复使用）
        stringRedisTemplate.delete(redisKey);
        String logStr = "[" + DateUtils.formatDateTime(now) + "]" + userType.getTypeName()+username  + "修改了邮箱信息";
        logUtils.insertLog(id,username,logStr, userType.getTypeDm(), userType.getTypeName(), "system", LogRateEnum.INFO.getRate());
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

        String redisKey = MailUtil.buildKey(email);
        String storedCode = stringRedisTemplate.opsForValue().get(redisKey);
        if (StrUtil.isBlank(storedCode)) {
            return Result.error("验证码已过期或不存在");
        }
        if (!code.equals(storedCode)) {
            return Result.error("验证码不正确");
        }

        Date now = new Date();
        LambdaUpdateWrapper<UserDo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(UserDo::getId, id).set(UserDo::getEmail, null).set(UserDo::getUpdateTime, now);
        userMapper.update(null, updateWrapper);
        UserTypeDo userType = userTypeMapper.selectById(Long.valueOf(typeDm));

        // 验证成功后删除验证码
        stringRedisTemplate.delete(redisKey);
        String logStr = "[" + DateUtils.formatDateTime(now) + "]" + userType.getTypeName() + username + "解绑了邮箱信息";
        logUtils.insertLog(id, username, logStr, userType.getTypeDm(), userType.getTypeName(), "system", LogRateEnum.WARN.getRate());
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
        String redisKey = MailUtil.buildKey(dto.getEmail());
        String storedCode = stringRedisTemplate.opsForValue().get(redisKey);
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
        stringRedisTemplate.delete(redisKey);
        String logStr = "[" + DateUtils.formatDateTime(now) + "]" + user.getUserTypeName() + user.getUsername() + "通过邮箱重置密码";
        logUtils.insertLog(user.getId(), user.getUsername(), logStr, user.getUserTypeDm(), user.getUserTypeName(), "system", LogRateEnum.WARN.getRate());
        return Result.success("重置密码成功");
    }
}