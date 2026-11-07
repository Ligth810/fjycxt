package com.fjycxt.auth.controller;

import com.fjycxt.auth.service.PasswordLoginService;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.common.core.utils.JwtUtil;
import com.fjycxt.user.pojo.Dto.PasswordLoginDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/passwordLogin")
@Tag(name = "密码登录", description = "密码登录")
public class PasswordLoginController {

    @Autowired
    private PasswordLoginService passwordLoginService;

    @PostMapping("/stream")
    @Operation(summary = "获取验证码")
    public void getLineCaptchaStream(HttpServletResponse response) {
        passwordLoginService.getLineCaptchaStream(response);
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<String> login(@Valid @RequestBody PasswordLoginDto dto) {
        return passwordLoginService.passwordLogin(dto);
    }

    @PostMapping("/simpleLogin")
    @Operation(summary = "用户登录（简单模式）")
    public Result<String> simpleLogin(String username, String password) {
        return passwordLoginService.simpleLogin(username, password);
    }

    @PostMapping("/getTokenInfo")
    @Operation(summary = "根据token获取用户payload信息")
    public Result<String> getTokenInfo(@RequestHeader("Authorization") String token) {
        return Result.success(JwtUtil.parseToken(token).toString());
    }

    @PostMapping("/validateToken")
    @Operation(summary = "验证token")
    public Result<Boolean> validateToken(@RequestHeader("Authorization") String token) {
        return Result.success(JwtUtil.validateJwtToken(token));
    }
}
