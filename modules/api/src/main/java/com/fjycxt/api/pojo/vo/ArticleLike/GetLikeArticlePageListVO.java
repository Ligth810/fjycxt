package com.fjycxt.api.pojo.vo.ArticleLike;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取喜欢文章列表Vo")
public class GetLikeArticlePageListVO implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "id")
    private Long id;

    @Schema(description = "标题")
    private String title;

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

    @Schema(description = "是否点赞，0：未点赞，1：已点赞")
    private Long isUpvote;

    @Schema(description = "是否收藏，0：未收藏，1：已收藏")
    private Long isCollect;
}
