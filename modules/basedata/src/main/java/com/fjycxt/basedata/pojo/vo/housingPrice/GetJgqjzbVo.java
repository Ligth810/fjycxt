package com.fjycxt.basedata.pojo.vo.housingPrice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取价格区间占比Vo")
public class GetJgqjzbVo implements Serializable{

    private static final long serialVersionUID = -1L;

    @Schema(description = "价格区间")
    private String priceRange;

    @Schema(description = "占比")
    private Double ratio;
}
