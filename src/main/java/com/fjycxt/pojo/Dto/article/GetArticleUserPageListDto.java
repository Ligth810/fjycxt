package com.fjycxt.pojo.Dto.article;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取个人文章列表Dto")
public class GetArticleUserPageListDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "文章状态")
    private String state;

    @Schema(description = "页码")
    private Integer pageNum;

    @Schema(description = "每页大小")
    private Integer pageSize;
}
