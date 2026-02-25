package com.fjycxt.pojo.Dto.fj;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description= "获取房价数据dto")
public  class GetFjPageListDto implements Serializable {

    private  static final long serialVersionUID = -1L;

    @Schema(description = "省")
    private String province;

    @Schema(description = "市")
    private String city;

    @Schema(description = "县")
    private String county;

    @Schema(description = "镇")
    private String town;

    @Schema(description = "开始时间，格式：yyyy-MM")
    private String startTime;

    @Schema(description = "结束时间，格式：yyyy-MM")
    private String endTime;

    @Schema(description = "页码")
    private Integer pageNum;

    @Schema(description = "每页大小")
    private Integer pageSize;
}
