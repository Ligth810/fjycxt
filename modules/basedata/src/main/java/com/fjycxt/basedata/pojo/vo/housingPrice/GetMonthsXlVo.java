package com.fjycxt.basedata.pojo.vo.housingPrice;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取预测期限下拉框")
public class GetMonthsXlVo implements Serializable {

    @Schema(description = "预测期限名称")
    private String name;

    @Schema(description = "预测期限")
    @NotNull(message = "期限不能为空")
    @Min(value = 1, message = "期限必须在1-24之间")
    @Max(value = 24, message = "期限必须在1-24之间")
    private Integer months;
}
