package com.fjycxt.user.controller;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.common.file.FileUtils;
import com.fjycxt.common.core.utils.ServletUtils;
import com.fjycxt.common.mybatisplus.page.PageParam;
import com.fjycxt.common.core.utils.BeanCopyUtils;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.user.pojo.dto.GetUserListDto;
import com.fjycxt.user.pojo.dto.UpdateInfoDto;
import com.fjycxt.user.pojo.dto.UpdatePasswordDto;
import com.fjycxt.user.pojo.dto.UserRegisterDto;
import com.fjycxt.user.pojo.vo.GetUserListVo;
import com.fjycxt.user.pojo.vo.UserInfoByUsernameVo;
import com.fjycxt.user.pojo.vo.UserInfoVo;
import com.fjycxt.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.List;

@Validated
@RestController
@RequestMapping("/user")
@Tag(name = "用户管理", description = "用户管理")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/getUserList")
    @Operation(summary = "获取用户列表")
    public Result<IPage<GetUserListVo>> getUserList(@Valid @RequestBody GetUserListDto dto) {
        PageParam pageParam= BeanCopyUtils.copy(dto, new PageParam());
        IPage<GetUserListVo> page = userService.getUserList(pageParam, dto);
        return Result.success(page);
    }

    @PostMapping("/exportUserList")
    @Operation(summary = "导出用户列表")
    public void exportUserList(@Valid @RequestBody GetUserListDto dto) {
        Page<GetUserListVo> page = userService.getUserList(null, dto);
        List<GetUserListVo> data = page.getRecords();
        try {
            final HttpServletResponse response = ServletUtils.getResponse();
            FileUtils.setAttachmentResponseHeader(response, "用户列表" + DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN) + ".csv");
            EasyExcel.write(response.getOutputStream(), GetUserListVo.class)
                    .excelType(ExcelTypeEnum.CSV)
                    //一定要设置true，否则写入结束时不会自动关闭文件流
                    .autoCloseStream(true)
                    .sheet("Sheet1")
                    .doWrite(data);
        }catch (Exception e){
            e.printStackTrace();
            Result.error("导出失败",e.getMessage());
        }
    }

    @PostMapping("/getUserRecycleList")
    @Operation(summary = "获取用户回收站列表")
    public Result<IPage<GetUserListVo>> getUserRecycleList(@Valid @RequestBody GetUserListDto dto) {
        PageParam pageParam= BeanCopyUtils.copy(dto, new PageParam());
        IPage<GetUserListVo> page = userService.getUserRecycleList(pageParam, dto);
        return Result.success(page);
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<String> register(@Valid @RequestBody UserRegisterDto dto) {
        return userService.register(dto);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户退出登录")
    public Result<String> logout(@RequestHeader("Authorization") String token) {
        return userService.logout(token);
    }

    @PostMapping("/getUserInfo")
    @Operation(summary = "获取用户信息")
    public Result<UserInfoVo> getUserInfo() {
        UserInfoVo userInfo = userService.getUserInfo();
        return Result.success(userInfo);
    }

    @PostMapping("/updateInfo")
    @Operation(summary = "更新用户信息")
    public Result<String> updateInfo(@Valid @RequestBody UpdateInfoDto dto) {
        return userService.updateUserInfo(dto);
    }

    @PostMapping("/updatePassword")
    @Operation(summary = "更新用户密码")
    public Result<String> updatePassword(@Valid @RequestBody UpdatePasswordDto dto, @RequestHeader("Authorization") String token) {
        return userService.updatePassword(dto, token);
    }

    @PatchMapping("/updateAvatar")
    @Operation(summary = "更新用户头像")
    @Parameters({
            @Parameter(name = "avatarUrl", description = "头像url")
    })
    public Result updateAvatar(@RequestParam @URL String avatarUrl){
        userService.updateAvatar(avatarUrl);
        return Result.success("更新用户头像成功");
    }

    @PostMapping("/getUserInfoByUsername")
    @Operation(summary = "根据用户名获取用户信息")
    @Parameters({
            @Parameter(name = "username", description = "用户名")
    })
    public Result<UserInfoByUsernameVo> getUserInfoByUsername(@Valid @NotBlank(message = "用户名不能为空") String username) {
        return userService.getUserInfoByUsername(username);
    }

    @PostMapping("/deleteByPassword")
    @Operation(summary = "密码注销账号")
    @Parameters({
            @Parameter(name = "password", description = "密码"),
            @Parameter(name = "code", description = "验证码")
    })
    public Result<String> deleteUser(@Valid @NotBlank(message = "请输入密码") String password,
                                    @Valid @NotBlank(message = "请输入验证码") String captcha,
                                    String captchaKey,
                                    @RequestHeader("Authorization") String token) {
        return userService.deleteByPassword(password, captcha, captchaKey, token);
    }

    @PostMapping("/deleteByPhone")
    @Operation(summary = "手机注销账号")
    @Parameters({
            @Parameter(name = "phone", description = "手机号"),
            @Parameter(name = "code", description = "验证码")
    })
    public Result<String> deleteUserByPhone(@Valid @NotBlank(message = "请输入手机号") String phone,
                                           @Valid @NotBlank(message = "请输入验证码") String captcha,
                                           @RequestHeader("Authorization") String token) {
        return userService.deleteByPhone(phone, captcha, token);
    }
}