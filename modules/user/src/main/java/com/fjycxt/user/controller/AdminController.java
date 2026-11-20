package com.fjycxt.user.controller;

import com.fjycxt.common.core.domain.Result;
import com.fjycxt.user.pojo.dto.AddUserDto;
import com.fjycxt.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Validated
@RestController
@RequestMapping("/admin")
@Tag(name = "管理员管理")
public class AdminController {

    @Autowired
    private UserService userService;

    @PostMapping("/deleteUserByAdmin")
    @Operation(summary = "超级管理员删除用户")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    public Result<String> deleteUserByAdmin(@RequestParam @NotBlank(message = "用户id不能为空") String id) {
        return userService.deleteUserByAdmin(id);
    }

    @PostMapping("/recoverUserByAdmin")
    @Operation(summary = "超级管理员恢复用户")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    public Result<String> recoverUserByAdmin(@RequestParam @NotBlank(message = "用户id不能为空") String id) {
        return userService.recoverUserByAdmin(id);
    }

    @PostMapping("/deleteUser")
    @Operation(summary = "管理员删除用户")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    public Result<String> deleteUser(@RequestParam @NotBlank(message = "用户id不能为空") String id) {
        return userService.deleteUser(id);
    }

    @PostMapping("/deleteUsersByAdmin")
    @Operation(summary = "超级管理员批量删除用户")
    public Result<String> deleteUsersByAdmin(@RequestBody @NotEmpty(message = "用户id不能为空") List<String> ids) {
        return userService.deleteUsersByAdmin(ids);
    }

    @PostMapping("/recoverUsersByAdmin")
    @Operation(summary = "超级管理员批量恢复用户")
    public Result<String> recoverUsersByAdmin(@RequestBody @NotEmpty(message = "用户id不能为空") List<String> ids) {
        return userService.recoverUsersByAdmin(ids);
    }

    @PostMapping("/deleteUsers")
    @Operation(summary = "管理员批量删除用户")
    public Result<String> deleteUsers(@RequestBody @NotEmpty(message = "用户id不能为空") List<String> ids) {
        return userService.deleteUsers(ids);
    }

    @PostMapping("/addSystemAdmin")
    @Operation(summary = "超级管理员设置系统管理员")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    public Result<String> addSystemAdmin(@RequestParam @NotBlank(message = "用户id不能为空") String id) {
        return userService.addSystemAdmin(id);
    }

    @PostMapping("/removeSystemAdmin")
    @Operation(summary = "超级管理员撤销系统管理员")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    public Result<String> removeSystemAdmin(@RequestParam @NotBlank(message = "用户id不能为空") String id) {
        return userService.removeSystemAdmin(id);
    }

    @PostMapping("/reset-login-failure")
    @Operation(summary ="清除登录时间限制")
    @Parameters({
            @Parameter(name = "username", description = "用户名")
    })
    public Result<String> resetLoginFailure(@Valid @NotBlank(message = "用户名不能为空") String username) {
        return userService.resetLoginFailure(username);
    }

    @PostMapping("/addUser")
    @Operation(summary = "添加用户")
    public Result<String> addUser(@Valid @RequestBody AddUserDto dto) {
        return userService.addUser(dto);
    }

    @PostMapping("/resetUserPassword")
    @Operation(summary = "重置用户密码")
    @Parameters({
            @Parameter(name = "username", description = "用户名")
    })
    public Result<String> resetUserPassword(@Valid @NotBlank(message = "用户名不能为空") String username) {
        return userService.resetUserPassword(username);
    }

    @PostMapping("/disableUser")
    @Operation(summary = "禁用用户")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    public Result<String> disableUser(@RequestParam @NotBlank(message = "用户id不能为空") String id) {
        return userService.disableUser(id);
    }

    @PostMapping("/cancelDisableUser")
    @Operation(summary = "取消禁用用户")
    @Parameters({
            @Parameter(name = "id", description = "用户id")
    })
    public Result<String> cancelDisableUser(@RequestParam @NotBlank(message = "用户id不能为空") String id) {
        return userService.cancelDisableUser(id);
    }
}
