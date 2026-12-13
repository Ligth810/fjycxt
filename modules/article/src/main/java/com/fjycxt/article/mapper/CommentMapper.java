package com.fjycxt.article.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fjycxt.article.entity.CommentDo;
import com.fjycxt.article.vo.comment.GetCommentListByArticleIdVo;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<CommentDo> {

    /**
     * @description 查找文章评论列表
     * @author 黄家力
     * @date 2026/4/24 下午11:13
     * @param articleId 文章id
     * @return vo
     */
    List<GetCommentListByArticleIdVo> selectCommentListByArticleId(Long articleId);
}
