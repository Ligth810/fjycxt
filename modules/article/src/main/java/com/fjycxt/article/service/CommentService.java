package com.fjycxt.article.service;

import com.fjycxt.api.pojo.Dto.comment.AddCommentDto;
import com.fjycxt.common.core.domain.Result;

public interface CommentService {

    /**
     * @description 添加评论
     * @author 黄家力
     * @date 2026/4/24 下午10:12
     * @param dto
     * @return Result<String>
     */
    Result<String> addComment(AddCommentDto dto);

    /**
     * @description 删除评论
     * @author 黄家力
     * @date 2026/4/24 下午10:15
     * @param id
     * @return Result<String>
     */
    Result<String> deleteComment(Long id);
}
