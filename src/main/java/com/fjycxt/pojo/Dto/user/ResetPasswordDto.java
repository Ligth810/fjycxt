package com.fjycxt.pojo.Dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "重置密码")
public class ResetPasswordDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "验证码")
    private String code;

    @Schema(description = "新密码")
    private String newPassword;

    @Schema(description = "确认密码")
    private String confirmPassword;
}
