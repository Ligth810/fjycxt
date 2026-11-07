package com.fjycxt.comapi.pojo.Dto.sms;

import com.fjycxt.common.core.constant.RegexConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "绑定手机号dto")
public class UnbindPhoneDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = RegexConstants.PHONE, message = "手机号格式不正确")
    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "验证码")
    @NotBlank(message = "验证码不能为空")
    @Pattern(regexp = RegexConstants.PHONE_CODE, message = "验证码格式不正确")
    private String code;
}

