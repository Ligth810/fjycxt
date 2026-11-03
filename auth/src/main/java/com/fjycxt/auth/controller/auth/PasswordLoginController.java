package com.fjycxt.auth.controller.auth;

import com.fjycxt.common.domain.Result;
import com.fjycxt.common.utils.JwtUtil;
import com.fjycxt.user.pojo.Dto.PasswordLoginDto;
import com.fjycxt.user.service.UserService;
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
    private UserService userService;

    @PostMapping("/stream")
    @Operation(summary = "获取验证码")
    public void getLineCaptchaStream(HttpServletResponse response) {
        userService.getLineCaptchaStream(response);
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<String> login(@Valid @RequestBody PasswordLoginDto dto) {
        return userService.passwordLogin(dto);
    }

    @PostMapping("/simpleLogin")
    @Operation(summary = "用户登录（简单模式）")
    public Result<String> simpleLogin(String username, String password) {
        return userService.simpleLogin(username, password);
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
