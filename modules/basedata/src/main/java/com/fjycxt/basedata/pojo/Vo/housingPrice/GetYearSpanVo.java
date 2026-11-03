package com.fjycxt.basedata.pojo.Vo.housingPrice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取年份跨度Vo")
public class GetYearSpanVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "开始年份")
    private Integer startYear;

    @Schema(description = "结束年份")
    private Integer endYear;

    @Schema(description = "跨度")
    private Integer span;
}
