package com.fjycxt.pojo.Vo.article;

import java.io.Serializable;
import java.util.List;
import com.fjycxt.pojo.Vo.comment.GetCommentListByArticleIdVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "获取文章详情和评论列表Vo")
public class GetArticleAndCommentVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "文章详情")
    private GetArticleVo article;

    @Schema(description = "评论列表")
    private List<GetCommentListByArticleIdVo> commentList;

    public GetArticleAndCommentVo(GetArticleVo article, List<GetCommentListByArticleIdVo> commentList) {
        this.article = article;
        this.commentList = commentList;
    }
}
