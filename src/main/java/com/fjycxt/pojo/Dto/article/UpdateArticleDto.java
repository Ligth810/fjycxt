package com.fjycxt.pojo.Dto.article;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "更新文章dto")
public class UpdateArticleDto implements Serializable {

    @Schema(description = "文章id")
    @NotBlank(message = "文章id不能为空")
    private String id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "封面")
    private String coverImg;
}
