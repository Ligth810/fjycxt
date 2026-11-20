package com.fjycxt.basedata.pojo.dto.housingPrice;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取某一月房价Dto")
public class GetFjdbDto implements Serializable {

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

    @Schema(description = "年份")
    @NotNull(message = "年份不能为空")
    private Integer year;

    @Schema(description = "月份")
    @NotNull(message = "月份不能为空")
    private Integer month;
}
