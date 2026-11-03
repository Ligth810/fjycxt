package com.fjycxt.basedata.pojo.Vo.baseRegion;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "查询区域列表vo")
public class GetRecycleRegionPageVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "省")
    private String province;

    @Schema(description = "市")
    private String city;

    @Schema(description = "县")
    private String county;

    @Schema(description = "乡")
    private String town;

    @Schema(description = "url")
    private String url;
}
