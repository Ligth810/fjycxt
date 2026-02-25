package com.fjycxt.pojo.Vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "用户信息vo")
public class UserInfoVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "用户id")
    private String id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "用户昵称")
    private String name;

    @Schema(description = "性别")
    private String sex;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "用户类型id")
    private Long userTypeDm;

    @Schema(description = "用户类型名称")
    private String userTypeName;

    @Schema(description = "用户头像")
    private String userPic;

    @Schema(description = "用户生日")
    private String birthday;

    @Schema(description = "个人介绍")
    private String presentation;
}
