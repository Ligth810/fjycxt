package com.fjycxt.basedata.pojo.Dto.baseRegion;

import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "获取区域数据信息dto")
public class GetRegionInfoDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "省")
    @NotBlank(message = "省不能为空")
    private String province;

    @Schema(description = "市")
    @NotBlank(message = "市不能为空")
    private String city;

    @Schema(description = "县")
    @NotBlank(message = "县不能为空")
    private String county;

    @Schema(description = "镇")
    @NotBlank(message = "镇不能为空")
    private String town;
}
