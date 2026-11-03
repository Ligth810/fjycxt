package com.fjycxt.api.pojo.Vo.article;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取文章列表Vo")
public class GetArticleTotalPageListVO implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "id")
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "用户名")
    private String username;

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
