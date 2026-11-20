package com.fjycxt.comapi.pojo.dto.sms;

import com.fjycxt.common.core.constant.RegexConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema(description = "发送验证码参数")
public class SendCodeDto {

    @Schema(description = "手机号")
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = RegexConstants.PHONE, message = "手机号格式不正确")
    private String phone;
}
