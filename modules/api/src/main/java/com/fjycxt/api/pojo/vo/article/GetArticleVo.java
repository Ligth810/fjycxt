package com.fjycxt.api.pojo.vo.article;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取文章详情vo")
public class GetArticleVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "文章id")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "文章内容")
    private String content;

    @Schema(description = "封面")
    private String coverImg;

    @Schema(description = "作者id")
    private String userId;

    @Schema(description = "作者")
    private String name;

    @Schema(description = "发布时间")
    private String uploadTime;

    @Schema(description = "点赞数")
    private Long upvoteCount;

    @Schema(description = "收藏数")
    private Long collectCount;

    @Schema(description = "评论数")
    private Long commentCount;
}
