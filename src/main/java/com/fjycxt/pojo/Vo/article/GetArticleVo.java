package com.fjycxt.pojo.Vo.article;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "获取文章详情vo")
public class GetArticleVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "文章内容")
    private String content;

    @Schema(description = "文章状态")
    private String state;

    @Schema(description = "封面")
    private String coverImg;

    @Schema(description = "作者")
    private String username;

    @Schema(description = "发布时间")
    private LocalDateTime uploadTime;
}
