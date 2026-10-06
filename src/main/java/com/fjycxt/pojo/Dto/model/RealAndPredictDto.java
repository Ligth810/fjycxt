package com.fjycxt.pojo.Dto.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "真实数据和预测数据DTO")
public class RealAndPredictDto implements Serializable {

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
}
