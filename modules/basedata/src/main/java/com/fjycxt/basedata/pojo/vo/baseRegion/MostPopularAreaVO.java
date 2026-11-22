package com.fjycxt.basedata.pojo.vo.baseRegion;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "最热门区域")
public class MostPopularAreaVO implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "区域")
    private String area;

    @Schema(description = "次数")
    private int count;
}
