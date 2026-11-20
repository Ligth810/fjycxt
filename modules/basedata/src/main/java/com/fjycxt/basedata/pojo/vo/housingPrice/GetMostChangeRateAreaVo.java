package com.fjycxt.basedata.pojo.vo.housingPrice;

import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "获取涨幅最高的地区Vo")
public class GetMostChangeRateAreaVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "县区")
    private String county;

    @Schema(description = "乡镇")
    private String town;

    @Schema(description = "涨幅")
    private Double changeRate;
}
