package com.fjycxt.auth.controller;

import com.fjycxt.auth.service.SmsLoginService;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.comapi.pojo.dto.sms.PhoneLoginDto;
import com.fjycxt.comapi.pojo.dto.sms.SendCodeDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/smsLogin")
@Tag(name = "短信登录",description = "短信登录")
public class SmsLoginController {

    @Autowired
    private SmsLoginService smsLoginService;

    @PostMapping("/sendCode")
    @Operation(summary = "发送验证码")
    public Result<String> sendVerificationCode(@Valid @RequestBody SendCodeDto dto) {
        return smsLoginService.sendCode(dto.getPhone());
    }

    @PostMapping("/login")
    @Operation(summary = "手机号登录")
    public Result<String> login(@Valid @RequestBody PhoneLoginDto dto) {
        return smsLoginService.login(dto);
    }
}
