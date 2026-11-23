package com.fjycxt.article.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.common.core.utils.ThreadLocalUtil;
import com.fjycxt.api.mapper.ArticleLikeMapper;
import com.fjycxt.api.mapper.ArticleMapper;
import com.fjycxt.article.mq.message.ArticleLikeMessage;
import com.fjycxt.api.pojo.entity.ArticleDo;
import com.fjycxt.api.pojo.entity.ArticleLikeDo;
import com.fjycxt.api.pojo.dto.ArticleLike.GetLikeArticlePageListDto;
import com.fjycxt.api.pojo.vo.ArticleLike.GetLikeArticlePageListVO;
import com.fjycxt.article.service.ArticleLikeService;
import jakarta.annotation.Resource;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ArticleLikeServiceImpl implements ArticleLikeService {

    @Resource
    private ArticleLikeMapper articleLikeMapper;

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    private final ReentrantLock upvoteLock = new ReentrantLock();

    private final ReentrantLock collectLock = new ReentrantLock();

    @Override
    public Result<String> upvoteArticle(Long articleId) {
        String upvoteCountStr = stringRedisTemplate.opsForValue().get("upvote:"+articleId);
        if (upvoteCountStr == null){
            upvoteLock.lock();
            try {
                upvoteCountStr = stringRedisTemplate.opsForValue().get("upvote:"+articleId);
                if (upvoteCountStr == null){
                    ArticleDo article = articleMapper.selectById(articleId);
                    stringRedisTemplate.opsForValue().set("upvote:"+articleId, String.valueOf(article.getUpvoteCount()),1, TimeUnit.HOURS);
                }
            } finally {
                upvoteLock.unlock();
            }
        }
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        ArticleLikeDo myLikeDo = articleLikeMapper.selectOne(new LambdaQueryWrapper<ArticleLikeDo>()
                .eq(ArticleLikeDo::getUserId, userId)
                .eq(ArticleLikeDo::getArticleId, articleId));
        if (myLikeDo == null){
            ArticleLikeDo articleLikeDo = new ArticleLikeDo();
            articleLikeDo.setUserId(userId);
            articleLikeDo.setArticleId(articleId);
            articleLikeDo.setUpvote(1L);
            articleLikeDo.setCollect(0L);
            articleLikeMapper.insert(articleLikeDo);
        } else if (myLikeDo.getUpvote() == 0L){
            myLikeDo.setUpvote(1L);
            articleLikeMapper.updateById(myLikeDo);
        } else {
            return Result.error("您已点赞该文章");
        }
        Long newCount = stringRedisTemplate.opsForValue().increment("upvote:"+articleId);
        ArticleLikeMessage msg = new ArticleLikeMessage(articleId, newCount);
        rocketMQTemplate.convertAndSend("fjycxt-like-topic:upvote", JSON.toJSONString(msg));
        return Result.success("点赞成功");
    }

    @Override
    public Result<String> cancelUpvoteArticle(Long articleId) {
        String upvoteCountStr = stringRedisTemplate.opsForValue().get("upvote:"+articleId);
        if (upvoteCountStr == null){
            upvoteLock.lock();
            try {
                upvoteCountStr = stringRedisTemplate.opsForValue().get("upvote:"+articleId);
                if (upvoteCountStr == null){
                    ArticleDo article = articleMapper.selectById(articleId);
                    stringRedisTemplate.opsForValue().set("upvote:"+articleId, String.valueOf(article.getUpvoteCount()),1, TimeUnit.HOURS);
                }
            } finally {
                upvoteLock.unlock();
            }
        }
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        ArticleLikeDo myLikeDo = articleLikeMapper.selectOne(new LambdaQueryWrapper<ArticleLikeDo>()
                .eq(ArticleLikeDo::getUserId, userId)
                .eq(ArticleLikeDo::getArticleId, articleId));
        if (myLikeDo == null || myLikeDo.getUpvote() == 0L){
            return Result.error("您未点赞该文章");
        } else if (myLikeDo.getUpvote() == 1L && myLikeDo.getCollect() == 1L){
            myLikeDo.setUpvote(0L);
            articleLikeMapper.updateById(myLikeDo);
        } else if (myLikeDo.getUpvote() == 1L && myLikeDo.getCollect() == 0L){
            articleLikeMapper.deleteById(myLikeDo.getId());
        }
        Long newCount = stringRedisTemplate.opsForValue().decrement("upvote:"+articleId);
        ArticleLikeMessage msg = new ArticleLikeMessage(articleId, newCount);
        rocketMQTemplate.convertAndSend("fjycxt-like-topic:cancelUpvote", JSON.toJSONString(msg));
        return Result.success("取消点赞成功");
    }

    @Override
    public Result<String> collectArticle(Long articleId) {
        String collectCountStr = stringRedisTemplate.opsForValue().get("collect:"+articleId);
        if (collectCountStr == null){
            collectLock.lock();
            try {
                collectCountStr = stringRedisTemplate.opsForValue().get("collect:"+articleId);
                if (collectCountStr == null){
                    ArticleDo article = articleMapper.selectById(articleId);
                    stringRedisTemplate.opsForValue().set("collect:"+articleId, String.valueOf(article.getCollectCount()),1, TimeUnit.HOURS);
                }
            } finally {
                collectLock.unlock();
            }
        }
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        ArticleLikeDo myLikeDo = articleLikeMapper.selectOne(new LambdaQueryWrapper<ArticleLikeDo>()
                .eq(ArticleLikeDo::getUserId, userId)
                .eq(ArticleLikeDo::getArticleId, articleId));
        if (myLikeDo == null){
            ArticleLikeDo articleLikeDo = new ArticleLikeDo();
            articleLikeDo.setUserId(userId);
            articleLikeDo.setArticleId(articleId);
            articleLikeDo.setUpvote(0L);
            articleLikeDo.setCollect(1L);
            articleLikeMapper.insert(articleLikeDo);
        } else if (myLikeDo.getCollect() == 0L){
            myLikeDo.setCollect(1L);
            articleLikeMapper.updateById(myLikeDo);
        } else {
            return Result.error("您已收藏该文章");
        }
        Long newCount = stringRedisTemplate.opsForValue().increment("collect:"+articleId);
        ArticleLikeMessage msg = new ArticleLikeMessage(articleId, newCount);
        rocketMQTemplate.convertAndSend("fjycxt-like-topic:collect", JSON.toJSONString(msg));
        return Result.success("收藏成功");
    }

    @Override
    public Result<String> cancelCollectArticle(Long articleId) {
        String collectCountStr = stringRedisTemplate.opsForValue().get("collect:"+articleId);
        if (collectCountStr == null){
            collectLock.lock();
            try {
                collectCountStr = stringRedisTemplate.opsForValue().get("collect:"+articleId);
                if (collectCountStr == null){
                    ArticleDo article = articleMapper.selectById(articleId);
                    stringRedisTemplate.opsForValue().set("collect:"+articleId, String.valueOf(article.getCollectCount()),1, TimeUnit.HOURS);
                }
            } finally {
                collectLock.unlock();
            }
        }
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        ArticleLikeDo myLikeDo = articleLikeMapper.selectOne(new LambdaQueryWrapper<ArticleLikeDo>()
                .eq(ArticleLikeDo::getUserId, userId)
                .eq(ArticleLikeDo::getArticleId, articleId));
        if (myLikeDo == null || myLikeDo.getCollect() == 0L){
            return Result.error("您未收藏该文章");
        } else if (myLikeDo.getUpvote() == 1L && myLikeDo.getCollect() == 1L){
            myLikeDo.setCollect(0L);
            articleLikeMapper.updateById(myLikeDo);
        } else if (myLikeDo.getUpvote() == 0L && myLikeDo.getCollect() == 1L){
            articleLikeMapper.deleteById(myLikeDo.getId());
        }
        Long newCount = stringRedisTemplate.opsForValue().decrement("collect:"+articleId);
        ArticleLikeMessage msg = new ArticleLikeMessage(articleId, newCount);
        rocketMQTemplate.convertAndSend("fjycxt-like-topic:cancelCollect", JSON.toJSONString(msg));
        return Result.success("取消收藏成功");
    }

    @Override
    public Page<GetLikeArticlePageListVO> getLikeArticlePageList(GetLikeArticlePageListDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        List<ArticleLikeDo> articleLikeList = articleLikeMapper.selectList(new LambdaQueryWrapper<ArticleLikeDo>()
                .eq(ArticleLikeDo::getUserId, userId));
        List<Long> articleIdList = articleLikeList.stream().map(ArticleLikeDo::getArticleId).toList();
        if (articleIdList.isEmpty()) {
            Page<GetLikeArticlePageListVO> emptyPage = new Page<>(dto.getPageNum(), dto.getPageSize());
            emptyPage.setRecords(Collections.emptyList());
            emptyPage.setTotal(0L);
            return emptyPage;
        }
        // articleId -> 点赞/收藏记录
        Map<Long, ArticleLikeDo> likeMap = articleLikeList.stream()
                .collect(Collectors.toMap(ArticleLikeDo::getArticleId, Function.identity(), (a, b) -> a));
        Page<GetLikeArticlePageListVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        Page<GetLikeArticlePageListVO> result = articleMapper.getLikeArticlePageList(page, dto, articleIdList);

        for (GetLikeArticlePageListVO vo : result.getRecords()) {
            ArticleLikeDo like = likeMap.get(vo.getId());   // 用文章 id 去 Map 里查
            if (like != null) {
                vo.setIsUpvote(like.getUpvote());           // 有记录 → 用记录里的值
                vo.setIsCollect(like.getCollect());
            } else {
                vo.setIsUpvote(0L);                         // 没记录 → 默认 0
                vo.setIsCollect(0L);
            }
        }
        return result;
    }
}