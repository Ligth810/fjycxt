package com.fjycxt.pojo.Dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "添加用户DTO")
public class AddUserDto implements Serializable {

    @Schema(description = "用户名")
    @NotBlank(message = "用户名不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]{1,10}$",
            message = "用户名只能包含字母、数字或特殊字符，长度为1-10个字符")
    private String username;

    @Schema(description = "用户昵称")
    @Size(min = 2, max = 10, message = "用户昵称长度为2-10字符")
    private String name;

    @Schema(description = "密码")
    @NotBlank(message = "密码不能为空")
    @Size(min = 8, message = "密码长度不能少于8位")
    @Size(max = 20, message = "密码长度不能超过20位")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "密码必须包含字母、数字和特殊字符(@$!%*?&)")
    private String password;

    @Schema(description = "性别")
    private Long sex;

    @Schema(description = "手机号")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "邮箱")
    @Email(message = "邮箱格式不正确")
    private String email;

    @Schema(description = "用户类型")
    private Long userTypeDm;

    @Schema(description = "用户头像")
    private String userPic;

    @Schema(description = "用户生日")
    private String birthday;

    @Schema(description = "个人介绍")
    private String presentation;
}
