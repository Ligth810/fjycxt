package com.fjycxt.user.pojo.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

@Data
@Schema(description = "更新用户信息Dto")
public class UpdateInfoDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "用户昵称")
    @Size(min = 2, max = 10, message = "用户昵称长度为2-10字符")
    private String name;

    @Schema(description = "性别")
    private Long sex;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "用户生日")
    private Date birthday;

    @Schema(description = "个人介绍")
    private String presentation;
}
