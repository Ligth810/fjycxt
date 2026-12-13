package com.fjycxt.article.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fjycxt.api.service.CommentApiService;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.common.core.utils.ThreadLocalUtil;
import com.fjycxt.article.mapper.ArticleMapper;
import com.fjycxt.article.mapper.CommentMapper;
import com.fjycxt.article.entity.ArticleDo;
import com.fjycxt.article.entity.CommentDo;
import com.fjycxt.article.dto.comment.AddCommentDto;
import com.fjycxt.article.service.CommentService;
import jakarta.annotation.Resource;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class CommentServiceImpl implements CommentService, CommentApiService {

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private CommentMapper commentMapper;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Override
    public Result<String> addComment(AddCommentDto dto) {
        ArticleDo article = articleMapper.selectById(dto.getArticleId());
        if (article.getState().equals("草稿")) {
            return Result.error("文章状态异常");
        }
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        CommentDo comment = new CommentDo();
        BeanUtils.copyProperties(dto, comment);
        comment.setUserId(userId);
        comment.setUploadTime(new Date());
        commentMapper.insert(comment);
        rocketMQTemplate.convertAndSend("fjycxt-like-topic:comment", JSON.toJSONString(dto.getArticleId()));
        return Result.success("评论成功");
    }

    @Override
    public Result<String> deleteComment(Long id) {
        CommentDo comment = commentMapper.selectById(id);
        ArticleDo article = articleMapper.selectById(comment.getArticleId());
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        if(!comment.getUserId().equals(userId) && !article.getUserId().equals(userId)){
            return Result.error("您没有权限删除该评论");
        }
        commentMapper.deleteById(id);
        rocketMQTemplate.convertAndSend("fjycxt-like-topic:cancelComment", JSON.toJSONString(article.getId()));
        return Result.success("删除成功");
    }

    @Override
    public void deleteUserComment(Long userId) {
        commentMapper.delete(new LambdaQueryWrapper<CommentDo>().eq(CommentDo::getUserId, userId));
    }

    @Override
    public void deleteUsersComment(List<Long> ids) {
        commentMapper.delete(new LambdaQueryWrapper<CommentDo>().in(CommentDo::getUserId, ids));
    }
}
