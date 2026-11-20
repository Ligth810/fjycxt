package com.fjycxt.article.service.impl;

import com.alibaba.fastjson.JSON;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.common.core.utils.ThreadLocalUtil;
import com.fjycxt.api.mapper.ArticleMapper;
import com.fjycxt.api.mapper.CommentMapper;
import com.fjycxt.article.mq.message.ArticleLikeMessage;
import com.fjycxt.api.pojo.entity.ArticleDo;
import com.fjycxt.api.pojo.entity.CommentDo;
import com.fjycxt.api.pojo.dto.comment.AddCommentDto;
import com.fjycxt.article.service.CommentService;
import jakarta.annotation.Resource;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Transactional
public class CommentServiceImpl implements CommentService {

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private CommentMapper commentMapper;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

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
        String commentCount = stringRedisTemplate.opsForValue().get("comment:"+dto.getArticleId());
        if (commentCount == null){
            synchronized (this) {
                stringRedisTemplate.opsForValue().set("comment:"+dto.getArticleId(), String.valueOf(article.getCommentCount()),60, TimeUnit.SECONDS);
            }
        }
        Long newCount = stringRedisTemplate.opsForValue().increment("comment:"+dto.getArticleId());
        ArticleLikeMessage msg = new ArticleLikeMessage(dto.getArticleId(), userId, newCount);
        rocketMQTemplate.convertAndSend("fjycxt-like-topic:comment", JSON.toJSONString(msg));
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
        String commentCount = stringRedisTemplate.opsForValue().get("comment:"+article.getId());
        if (commentCount == null){
            synchronized (this) {
                stringRedisTemplate.opsForValue().set("comment:"+article.getId(), String.valueOf(article.getCommentCount()),60, TimeUnit.SECONDS);
            }
        }
        Long newCount = stringRedisTemplate.opsForValue().decrement("comment:"+article.getId());
        ArticleLikeMessage msg = new ArticleLikeMessage(article.getId(), userId, newCount);
        rocketMQTemplate.convertAndSend("fjycxt-like-topic:cancelComment", JSON.toJSONString(msg));
        return Result.success("删除成功");
    }
}
