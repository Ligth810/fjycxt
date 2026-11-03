package com.fjycxt.basedata.pojo.Vo.housingPrice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取房价详情Vo")
public class GetFjxqByIdVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "id")
    private Long id;
    @Schema(description = "区域ID")
    private Long regionId;
    @Schema(description = "省")
    private String province;
    @Schema(description = "市")
    private String city;
    @Schema(description = "县")
    private String county;
    @Schema(description = "乡")
    private String town;
    @Schema(description = "年份")
    private Integer year;
    @Schema(description = "月份")
    private Integer month;
    @Schema(description = "价格")
    private Integer price;
    @Schema(description = "涨幅")
    private Double changeRate ;
}
