package com.fjycxt.comapi.controller;

import com.fjycxt.common.core.domain.Result;
import com.fjycxt.comapi.pojo.dto.email.EmailCodeRequest;
import com.fjycxt.comapi.pojo.dto.email.EmailResetPasswordDto;
import com.fjycxt.comapi.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/email")
@Tag(name = "邮件服务", description = "邮件验证码发送与验证接口")
@Validated
public class EmailController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/sendCode")
    @Operation(summary = "发送邮箱验证码", description = "发送邮箱验证码到指定邮箱")
    public Result<String> sendVerificationCode(@Valid @RequestBody EmailCodeRequest request) {
        return emailService.sendVerificationCode(request);
    }

    @PostMapping("/verifyCode")
    @Operation(summary = "验证邮箱验证码", description = "验证邮箱验证码是否正确")
    @Parameters({
            @Parameter(description = "邮箱地址", required = true),
            @Parameter(description = "验证码", required = false),
            @Parameter(description = "业务类型", required = false)
    })
    public Result<String> verifyCode(String email, String code, String businessType) {
        return emailService.verifyCode(email, code, businessType);
    }

    @PostMapping("/checkCode")
    @Operation(summary = "检查验证码是否存在", description = "检查验证码是否已发送且未过期")
    @Parameters({
            @Parameter(description = "邮箱地址", required = true),
            @Parameter(description = "业务类型", required = false)
    })
    public Boolean checkCodeExists(String email, String businessType) {
        return emailService.checkCodeExists(email, businessType);
    }

    @PostMapping("/changeEmail")
    @Operation(summary = "修改邮箱", description = "修改邮箱")
    public Result<String> changeEmail(String email, String code) {
        return emailService.changeEmail(email, code);
    }

    @PostMapping("/deleteEmail")
    @Operation(summary = "解绑邮箱", description = "解绑邮箱")
    public Result<String> deleteEmail(String email, String code) {
        return emailService.deleteEmail(email, code);
    }

    @PostMapping("/emailResetPassword")
    @Operation(summary = "重置密码", description = "重置密码")
    public Result<String> emailResetPassword(@Valid @RequestBody EmailResetPasswordDto dto) {
        return emailService.emailResetPassword(dto);
    }
}