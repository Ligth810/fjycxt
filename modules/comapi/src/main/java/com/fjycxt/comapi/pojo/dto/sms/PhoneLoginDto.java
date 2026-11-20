package com.fjycxt.comapi.pojo.dto.sms;

import com.fjycxt.common.core.constant.RegexConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema(description = "手机号登录参数")
public class PhoneLoginDto {

    @Schema(description = "手机号")
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = RegexConstants.PHONE, message = "手机号格式不正确")
    private String phone;

    @Schema(description = "验证码")
    @NotBlank(message = "验证码不能为空")
    @Pattern(regexp = RegexConstants.PHONE_CODE, message = "验证码格式错误")
    private String code;
}
