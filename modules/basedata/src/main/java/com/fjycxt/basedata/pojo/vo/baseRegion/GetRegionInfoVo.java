package com.fjycxt.basedata.pojo.vo.baseRegion;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取区域数据信息vo")
public class GetRegionInfoVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "最大年份")
    private Integer maxYear;

    @Schema(description = "最小年份")
    private Integer minYear;

    @Schema(description = "最大月份")
    private Integer maxMonth;

    @Schema(description = "最小月份")
    private Integer minMonth;

    @Schema(description = "数据点数")
    private Integer dataCount;
}
