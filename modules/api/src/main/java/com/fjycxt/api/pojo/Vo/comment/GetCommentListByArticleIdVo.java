package com.fjycxt.api.pojo.Vo.comment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "文章评论列表vo")
public class GetCommentListByArticleIdVo implements Serializable {

    @Schema(description = "评论id")
    private Long id;

    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "评论时间")
    private String uploadTime;

    @Schema(description = "评论人id")
    private String userId;

    @Schema(description = "评论人昵称")
    private String name;

    @Schema(description = "评论人用户名")
    private String username;
}
