package com.fjycxt.basedata.pojo.dto.baseRegion;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "添加区域DTO")
public class AddRegionDto implements Serializable {

    private static final long serialVersionUID = 1L;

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

    @Schema(description = "url")
    @NotBlank(message = "url不能为空")
    private String url;
}
