package com.fjycxt.basedata.pojo.Vo.baseRegion;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取urlvo")
public class GetUrlVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "id")
    private Long id;

    @Schema(description = "url")
    private String url;
}
