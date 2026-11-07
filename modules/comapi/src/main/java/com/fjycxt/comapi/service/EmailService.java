package com.fjycxt.comapi.service;

import com.fjycxt.comapi.pojo.Dto.email.EmailCodeRequest;
import com.fjycxt.comapi.pojo.Dto.email.EmailResetPasswordDto;
import com.fjycxt.common.core.domain.Result;

public interface EmailService {

    /**
     * 发送验证码邮件
     * @param request 发送请求参数
     * @return 发送结果
     */
    Result<String> sendVerificationCode(EmailCodeRequest request);

    /**
     * 验证邮箱验证码
     * @param email 邮箱地址
     * @param code 验证码
     * @param businessType 业务类型
     * @return 验证结果
     */
    Result<String> verifyCode(String email, String code, String businessType);

    /**
     * 检查验证码是否存在
     * @param email 邮箱地址
     * @param businessType 业务类型
     * @return 是否存在
     */
    boolean checkCodeExists(String email, String businessType);

    /**
     * 修改邮箱
     * @param email 邮箱地址
     * code 验证码
     * @return Result
     */
    Result<String> changeEmail(String email, String code);

    /**
     * @description 解绑邮箱
     * @author 黄家力
     * @date 2026/2/25 上午8:53
     * @param  email, code
     * @return Result<String>
     */
    Result<String> deleteEmail(String email, String code);

    /**
     * @description 重置密码
     * @author 黄家力
     * @date 2026/3/25 下午3:07
     * @param dto
     * @return Result<String>
     */
    Result<String> emailResetPassword(EmailResetPasswordDto dto);
}