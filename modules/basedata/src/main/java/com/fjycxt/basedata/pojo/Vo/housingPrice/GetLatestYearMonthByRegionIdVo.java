package com.fjycxt.basedata.pojo.Vo.housingPrice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "获取地区最新年月Vo")
public class GetLatestYearMonthByRegionIdVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "年份")
    private Integer year;
    @Schema(description = "月份")
    private Integer month;
}
