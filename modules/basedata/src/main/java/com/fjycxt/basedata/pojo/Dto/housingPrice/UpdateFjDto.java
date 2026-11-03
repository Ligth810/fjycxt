package com.fjycxt.basedata.pojo.Dto.housingPrice;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "更新房价数据dto")
public class UpdateFjDto implements Serializable {

    @Schema(description = "id")
    @NotBlank(message = "id不能为空")
    private String id;

    @Schema(description = "房价")
    @NotNull(message = "房价不能为空")
    private Integer price;

    @Schema(description = "涨幅")
    @NotNull(message = "涨幅不能为空")
    private Double changeRate;
}
