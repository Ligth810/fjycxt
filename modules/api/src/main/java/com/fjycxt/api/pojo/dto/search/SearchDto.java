package com.fjycxt.api.pojo.dto.search;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "搜索词表")
public class SearchDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "搜索词用户id")
    private Long userId;

    @Schema(description = "搜索词")
    private String keyword;

    @Schema(description = "搜索菜单")
    private String menu;
}
