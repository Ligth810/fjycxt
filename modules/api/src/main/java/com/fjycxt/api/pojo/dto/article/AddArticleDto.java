package com.fjycxt.api.pojo.dto.article;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "添加文章dto")
public class AddArticleDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "封面")
    private String coverImg;
}
