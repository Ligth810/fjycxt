package com.fjycxt.pojo.Vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取用户列表Vo")
public class GetUserListVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "用户ID")
    private String id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String name;

    @Schema(description = "用户类型代码")
    private Long userTypeDm;

    @Schema(description = "用户类型名称")
    private String userTypeName;

    @Schema(description = "性别")
    private Long sex;

    @Schema(description = "生日")
    private String birthday;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "最后登录时间")
    private String lastLoginTime;

    @Schema(description = "个人介绍")
    private String presentation;

    @Schema(description = "状态")
    private Long disable;
}
