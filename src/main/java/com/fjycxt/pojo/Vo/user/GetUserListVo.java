package com.fjycxt.pojo.Vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取用户列表Vo")
public class GetUserListVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "昵称")
    private String name;

    @Schema(description = "性别")
    private String sexStr;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "个人介绍")
    private String presentation;

    @Schema(description = "生日")
    private String birthday;
}
