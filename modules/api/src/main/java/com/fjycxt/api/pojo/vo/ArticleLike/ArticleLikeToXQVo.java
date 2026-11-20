package com.fjycxt.api.pojo.vo.ArticleLike;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "查询文章点赞详情vo")
public class ArticleLikeToXQVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "是否点赞，0：未点赞，1：已点赞")
    private Long isUpvote;

    @Schema(description = "是否收藏，0：未收藏，1：已收藏")
    private Long isCollect;
}
