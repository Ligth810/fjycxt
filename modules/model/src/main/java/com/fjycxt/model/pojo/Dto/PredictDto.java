package com.fjycxt.model.pojo.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "预测数据DTO")
public class PredictDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "省")
    @NotBlank(message = "省不能为空")
    private String province;

    @Schema(description = "市")
    @NotBlank(message = "市不能为空")
    private String city;

    @Schema(description = "县")
    private String county;

    @Schema(description = "镇")
    private String town;

    @Schema(description = "期限")
    @NotNull(message = "期限不能为空")
    @Min(value = 1, message = "期限必须在1-24之间")
    @Max(value = 24, message = "期限必须在1-24之间")
    private Integer months;
}
