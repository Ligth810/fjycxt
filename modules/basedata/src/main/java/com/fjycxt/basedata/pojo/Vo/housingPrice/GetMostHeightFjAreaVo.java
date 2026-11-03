package com.fjycxt.basedata.pojo.Vo.housingPrice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取房价最高的地区Vo")
public class GetMostHeightFjAreaVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "县区")
    private String county;

    @Schema(description = "乡镇")
    private String town;

    @Schema(description = "房价")
    private Integer price;
}
