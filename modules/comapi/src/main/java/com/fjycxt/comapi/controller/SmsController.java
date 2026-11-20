package com.fjycxt.comapi.controller;

import com.fjycxt.comapi.pojo.dto.sms.BindPhoneDto;
import com.fjycxt.comapi.pojo.dto.sms.PhoneResetPasswordDto;
import com.fjycxt.comapi.pojo.dto.sms.UnbindPhoneDto;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.comapi.service.SmsService;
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
@RequestMapping("/sms")
@Tag(name = "短信服务")
public class SmsController {

    @Autowired
    private SmsService smsService;

    @PostMapping("/bindPhone")
    @Operation(summary = "绑定手机号")
    public Result<String> bindPhone(@Valid @RequestBody BindPhoneDto dto) {
        return smsService.bindPhone(dto);
    }

    @PostMapping("/unbindPhone")
    @Operation(summary = "解绑手机号")
    public Result<String> unbindPhone(@Valid @RequestBody UnbindPhoneDto dto) {
        return smsService.unbindPhone(dto);
    }

    @PostMapping("/phoneResetPassword")
    @Operation(summary = "重置密码")
    public Result<String> phoneResetPassword(@Valid @RequestBody PhoneResetPasswordDto dto) {
        return smsService.phoneResetPassword(dto);
    }
}
