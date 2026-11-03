package com.fjycxt.comapi.pojo.Dto.email;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "发送邮箱验证码请求参数")
public class EmailCodeRequest implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "接收邮箱地址")
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;

    @Schema(description = "验证码（如果是发送验证码，可不传，系统自动生成）")
    private String code;

    @Schema(description = "业务类型")
    private String businessType;
}