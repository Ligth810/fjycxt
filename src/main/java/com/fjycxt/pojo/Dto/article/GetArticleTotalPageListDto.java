package com.fjycxt.pojo.Dto.article;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取文章列表dto")
public class GetArticleTotalPageListDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "关键字")
    private String keyword;

    @Schema(description = "页码")
    private Integer pageNum;

    @Schema(description = "每页大小")
    private Integer pageSize;
}
