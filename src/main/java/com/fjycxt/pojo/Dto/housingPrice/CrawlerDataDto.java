package com.fjycxt.pojo.Dto.housingPrice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "批量插入爬虫数据参数")
public class CrawlerDataDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "区域ID")
    private String regionId;

    @Schema(description = "年份")
    private Integer year;

    @Schema(description = "月份")
    private Integer month;

    @Schema(description = "价格")
    private Integer price;

    @Schema(description = "涨幅")
    private Double change;
}
