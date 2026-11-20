package com.fjycxt.api.pojo.dto.comment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "添加评论DTO")
public class AddCommentDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "文章ID")
    private Long articleId;
}
