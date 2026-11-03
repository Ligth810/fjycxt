package com.fjycxt.basedata.pojo.Dto.housingPrice;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取价格区间占比参数")
public class GetJgqjzbDto implements Serializable{

    private static final long serialVersionUID = -1L;

    @Schema(description = "省")
    private String province;

    @Schema(description = "市")
    private String city;

    @Schema(description = "年份")
    @NotNull(message = "年份不能为空")
    private Integer year;

    @Schema(description = "月份")
    @NotNull(message = "月份不能为空")
    private Integer month;
}
