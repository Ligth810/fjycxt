package com.fjycxt.service.impl;

import com.fjycxt.common.domain.Result;
import com.fjycxt.common.utils.ThreadLocalUtil;
import com.fjycxt.mapper.ArticleMapper;
import com.fjycxt.mapper.CommentMapper;
import com.fjycxt.pojo.Do.ArticleDo;
import com.fjycxt.pojo.Do.CommentDo;
import com.fjycxt.pojo.Dto.comment.AddCommentDto;
import com.fjycxt.service.CommentService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class CommentServiceImpl implements CommentService {

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private CommentMapper commentMapper;

    @Override
    public Result<String> addComment(AddCommentDto dto) {
        ArticleDo article = articleMapper.selectById(dto.getArticleId());
        if (article.getState().equals("草稿")) {
            return Result.error("文章状态异常");
        }
        Map<String, Object> claims = ThreadLocalUtil.get();
        String userId = (String) claims.get("id");
        CommentDo comment = new CommentDo();
        BeanUtils.copyProperties(dto, comment);
        comment.setId(UUID.randomUUID().toString());
        comment.setUserId(userId);
        comment.setUploadTime(new Date());
        commentMapper.insert(comment);
        return Result.success("评论成功");
    }

    @Override
    public Result<String> deleteComment(String id) {
        CommentDo comment = commentMapper.selectById(id);
        ArticleDo article = articleMapper.selectById(comment.getArticleId());
        Map<String, Object> claims = ThreadLocalUtil.get();
        String userId = (String) claims.get("id");
        if(!comment.getUserId().equals(userId) || !article.getUserId().equals(userId)){
            return Result.error("您没有权限删除该评论");
        }
        commentMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
