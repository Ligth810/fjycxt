package com.fjycxt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fjycxt.common.domain.Result;
import com.fjycxt.common.utils.ThreadLocalUtil;
import com.fjycxt.mapper.ArticleLikeMapper;
import com.fjycxt.mapper.ArticleMapper;
import com.fjycxt.pojo.Do.ArticleDo;
import com.fjycxt.pojo.Do.ArticleLikeDo;
import com.fjycxt.service.ArticleLikeService;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class ArticleLikeServiceImpl implements ArticleLikeService {

    @Resource
    private ArticleLikeMapper articleLikeMapper;

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result<String> upvoteArticle(Long articleId) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String userId = (String) claims.get("id");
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
        } else {
            myLikeDo.setUpvote(1L);
            articleLikeMapper.updateById(myLikeDo);
        }
        String upvoteCount = stringRedisTemplate.opsForValue().get("upvote:"+articleId);
        if (upvoteCount == null){
            synchronized (this) {
                upvoteCount = stringRedisTemplate.opsForValue().get("upvote:"+articleId);
                if (upvoteCount != null){

                }
                ArticleDo article = articleMapper.selectById(articleId);
                stringRedisTemplate.opsForValue().set("upvote:"+articleId, String.valueOf(article.getUpvoteCount()),60, TimeUnit.SECONDS);
            }
        }
        return Result.success("点赞成功");
    }

    @Override
    public Result<String> cancelUpvoteArticle(Long articleId) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String userId = (String) claims.get("id");
        ArticleLikeDo myLikeDo = articleLikeMapper.selectOne(new LambdaQueryWrapper<ArticleLikeDo>()
                .eq(ArticleLikeDo::getUserId, userId)
                .eq(ArticleLikeDo::getArticleId, articleId));
        if (myLikeDo != null && myLikeDo.getCollect() == 1L){
            myLikeDo.setUpvote(0L);
            articleLikeMapper.updateById(myLikeDo);
        } else if (myLikeDo != null && myLikeDo.getCollect() == 0L){
            articleLikeMapper.deleteById(myLikeDo.getId());
        }
        return Result.success("取消点赞成功");
    }

    @Override
    public Result<String> collectArticle(Long articleId) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String userId = (String) claims.get("id");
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
        } else {
            myLikeDo.setCollect(1L);
            articleLikeMapper.updateById(myLikeDo);
        }
        return Result.success("收藏成功");
    }

    @Override
    public Result<String> cancelCollectArticle(Long articleId) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String userId = (String) claims.get("id");
        ArticleLikeDo myLikeDo = articleLikeMapper.selectOne(new LambdaQueryWrapper<ArticleLikeDo>()
                .eq(ArticleLikeDo::getUserId, userId)
                .eq(ArticleLikeDo::getArticleId, articleId));
        if (myLikeDo != null && myLikeDo.getUpvote() == 1L){
            myLikeDo.setCollect(0L);
            articleLikeMapper.updateById(myLikeDo);
        } else if (myLikeDo != null && myLikeDo.getUpvote() == 0L){
            articleLikeMapper.deleteById(myLikeDo.getId());
        }
        return Result.success("取消收藏成功");
    }
}
