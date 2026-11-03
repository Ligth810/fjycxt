package com.fjycxt.basedata.pojo.Dto.housingPrice;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "添加房价Dto")
public class AddFjDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "省")
    @NotBlank(message = "省不能为空")
    private String province;

    @Schema(description = "市")
    @NotBlank(message = "市不能为空")
    private String city;

    @Schema(description = "县")
    @NotBlank(message = "县不能为空")
    private String county;

    @Schema(description = "镇")
    @NotBlank(message = "镇不能为空")
    private String town;

    @Schema(description = "年")
    @NotNull(message = "年不能为空")
    private Integer year;

    @Schema(description = "月")
    @NotNull(message = "月不能为空")
    private Integer month;

    @Schema(description = "房价")
    @NotNull(message = "房价不能为空")
    private Integer price;

    @Schema(description = "涨幅")
    @NotNull(message = "涨幅不能为空")
    private Double changeRate;
}
