package com.fjycxt.comapi.pojo.dto.sms;

import com.fjycxt.common.core.constant.RegexConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "手机号重置密码")
public class PhoneResetPasswordDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "手机号")
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = RegexConstants.PHONE, message = "手机号格式不正确")
    private String phone;

    @Schema(description = "验证码")
    @NotBlank(message = "验证码不能为空")
    @Pattern(regexp = RegexConstants.PHONE_CODE, message = "验证码格式不正确")
    private String code;

    @Schema(description = "新密码")
    @NotBlank(message = "新密码不能为空")
    @Pattern(regexp = RegexConstants.PASSWORD, message = "新密码必须包含大写字母、小写字母、数字和特殊字符(@$!%*?&)，且长度不少于8位")
    private String newPassword;

    @Schema(description = "确认密码")
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;
}
