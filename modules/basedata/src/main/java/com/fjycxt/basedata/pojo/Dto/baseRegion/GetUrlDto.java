package com.fjycxt.basedata.pojo.Dto.baseRegion;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取url参数")
public class GetUrlDto implements Serializable {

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

    @Schema(description = "乡")
    @NotBlank(message = "乡不能为空")
    private String town;
}
