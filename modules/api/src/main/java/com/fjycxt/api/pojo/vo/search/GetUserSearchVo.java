package com.fjycxt.api.pojo.vo.search;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "用户搜索词VO")
public class GetUserSearchVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "搜索词id")
    private Long id;

    @Schema(description = "关键字")
    private String keyword;
}
