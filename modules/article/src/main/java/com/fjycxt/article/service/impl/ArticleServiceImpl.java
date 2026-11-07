package com.fjycxt.article.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.api.pojo.Do.ArticleDo;
import com.fjycxt.api.pojo.Do.ArticleLikeDo;
import com.fjycxt.api.pojo.Do.CommentDo;
import com.fjycxt.api.pojo.Do.SearchDo;
import com.fjycxt.common.core.enums.LogRateEnum;
import com.fjycxt.common.core.enums.SearchEnum;
import com.fjycxt.common.core.utils.AliOssUtil;
import com.fjycxt.common.core.utils.DateUtils;
import com.fjycxt.api.pojo.Dto.article.AddArticleDto;
import com.fjycxt.api.pojo.Dto.article.GetArticleTotalPageListDto;
import com.fjycxt.api.pojo.Dto.article.GetArticleUserPageListDto;
import com.fjycxt.api.pojo.Dto.article.UpdateArticleDto;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.api.pojo.Vo.ArticleLike.ArticleLikeToXQVo;
import com.fjycxt.api.pojo.Vo.article.GetArticleAndCommentVo;
import com.fjycxt.api.pojo.Vo.article.GetArticleTotalPageListVO;
import com.fjycxt.api.pojo.Vo.article.GetArticleUserPageListVO;
import com.fjycxt.api.pojo.Vo.article.GetArticleVo;
import com.fjycxt.api.pojo.Vo.comment.GetCommentListByArticleIdVo;
import com.fjycxt.article.service.ArticleService;
import com.fjycxt.api.utils.LogUtils;
import com.fjycxt.common.core.utils.ThreadLocalUtil;
import com.fjycxt.api.mapper.ArticleLikeMapper;
import com.fjycxt.api.mapper.ArticleMapper;
import com.fjycxt.api.mapper.CommentMapper;
import com.fjycxt.api.mapper.SearchMapper;
import com.fjycxt.user.mapper.UserMapper;
import com.fjycxt.user.mapper.UserTypeMapper;
import com.fjycxt.user.pojo.Do.UserDo;
import com.fjycxt.user.pojo.Do.UserTypeDo;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.net.URI;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class ArticleServiceImpl implements ArticleService {

    @Resource
    private CommentMapper commentMapper;

    @Resource
    private LogUtils logUtils;

    @Resource
    private UserMapper userMapper;

    @Resource
    private SearchMapper searchMapper;

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private UserTypeMapper userTypeMapper;

    @Resource
    private ArticleLikeMapper articleLikeMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Override
    public Result<String> addArticle(AddArticleDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String id= (String) claims.get("id");
        String username= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType= userTypeMapper.selectById(typeDm);
        String title=dto.getTitle();
        Integer count=articleMapper.selectArticleIsExist(title,username);
        if (count>0) {
            return Result.error("文章已存在");
        }
        ArticleDo article = new ArticleDo();
        Date now = new Date();
        BeanUtils.copyProperties(dto, article);
        article.setUserId(id);
        article.setState("草稿");
        article.setUsername(username);
        article.setCreateTime(now);
        article.setUpdateTime(now);
        String logStr = "[" + DateUtils.formatDateTime(now) + "]" + username  + "添加文章"+ "["+article.getTitle()+"]";
        logUtils.insertLog(id,username,logStr,userType.getTypeDm(),userType.getTypeName(),"system", LogRateEnum.INFO.getRate());
        articleMapper.insert(article);
        return Result.success("添加成功");
    }

    @Override
    public Result<String> deleteArticle(Long id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String nowId= (String) claims.get("id");
        String username= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType= userTypeMapper.selectById(typeDm);
        ArticleDo article = articleMapper.selectById(id);
        String userId = article.getUserId();
        if (!userId.equals(nowId)) {
            return Result.error("您没有删除权限");
        }
        if (article.getState().equals("已发布")) {
            return Result.error("不能删除已发布文章");
        }
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + username  + "删除文章"+ "["+article.getTitle()+"]";
        logUtils.insertLog(nowId,username,logStr,userType.getTypeDm(),userType.getTypeName(),"system", LogRateEnum.WARN.getRate());
        article.setDeleted(1L);
        articleMapper.updateById(article);
        return Result.success("删除成功");
    }

    @Override
    public Result<String> deleteArticleByIds(List<Long> ids) {
        // 获取当前登录用户信息
        Map<String, Object> claims = ThreadLocalUtil.get();
        String nowId = (String) claims.get("id");
        String username = (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType = userTypeMapper.selectById(typeDm);
        // 批量查询文章
        List<ArticleDo> articles = articleMapper.selectBatchIds(ids);
        // 权限校验：只能删除自己的文章
        List<ArticleDo> noPermissionList = articles.stream()
                .filter(a -> !nowId.equals(a.getUserId()))
                .collect(Collectors.toList());
        if (!noPermissionList.isEmpty()) {
            String noPermissionTitles = noPermissionList.stream()
                    .map(ArticleDo::getTitle)
                    .collect(Collectors.joining("、"));
            return Result.error("您没有删除权限，文章：[" + noPermissionTitles + "] 不属于您");
        }
        // 状态校验：不能删除已发布文章
        List<ArticleDo> publishedList = articles.stream()
                .filter(a -> "已发布".equals(a.getState()))
                .collect(Collectors.toList());
        if (!publishedList.isEmpty()) {
            String publishedTitles = publishedList.stream()
                    .map(ArticleDo::getTitle)
                    .collect(Collectors.joining("、"));
            return Result.error("不能删除已发布文章：[" + publishedTitles + "]");
        }
        // 记录日志
        String titles = articles.stream()
                .map(ArticleDo::getTitle)
                .collect(Collectors.joining("、"));
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + username + "删除文章" + "[" + titles + "]";
        logUtils.insertLog(nowId, username, logStr, userType.getTypeDm(), userType.getTypeName(), "system", LogRateEnum.WARN.getRate());

        // 批量逻辑删除（deleted = 1）
        List<ArticleDo> updateList = articles.stream()
                .peek(a -> a.setDeleted(1L))
                .collect(Collectors.toList());
        // 方式一：逐条 updateById
        // updateList.forEach(articleMapper::updateById);
        // 方式二（推荐）：批量更新，一次 SQL
        articleMapper.update(new LambdaUpdateWrapper<ArticleDo>().in(ArticleDo::getId, ids).set(ArticleDo::getDeleted, 1L));
        return Result.success("删除成功，共删除 " + articles.size() + " 篇文章");
    }

    @Override
    public Result<String> recoverArticle(Long id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String nowId= (String) claims.get("id");
        String username= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType= userTypeMapper.selectById(typeDm);
        ArticleDo article = articleMapper.selectById(id);
        String userId = article.getUserId();
        if (!userId.equals(nowId)) {
            return Result.error("您没有删除权限");
        }
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + username  + "恢复文章"+ "["+article.getTitle()+"]";
        logUtils.insertLog(nowId,username,logStr,userType.getTypeDm(),userType.getTypeName(),"system", LogRateEnum.WARN.getRate());
        article.setDeleted(0L);
        articleMapper.updateById(article);
        return Result.success("恢复成功");
    }

    @Override
    public Result<String> recoverArticleByIds(List<Long> ids) {
        // 获取当前登录用户信息
        Map<String, Object> claims = ThreadLocalUtil.get();
        String nowId = (String) claims.get("id");
        String username = (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType = userTypeMapper.selectById(typeDm);
        // 批量查询文章
        List<ArticleDo> articles = articleMapper.selectBatchIds(ids);
        // 权限校验：只能恢复自己的文章
        List<ArticleDo> noPermissionList = articles.stream()
                .filter(a -> !nowId.equals(a.getUserId()))
                .collect(Collectors.toList());
        if (!noPermissionList.isEmpty()) {
            String noPermissionTitles = noPermissionList.stream()
                    .map(ArticleDo::getTitle)
                    .collect(Collectors.joining("、"));
            return Result.error("您没有恢复权限，文章：[" + noPermissionTitles + "] 不属于您");
        }
        // 记录日志
        String titles = articles.stream()
                .map(ArticleDo::getTitle)
                .collect(Collectors.joining("、"));
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + username + "恢复文章" + "[" + titles + "]";
        logUtils.insertLog(nowId, username, logStr, userType.getTypeDm(), userType.getTypeName(), "system", LogRateEnum.WARN.getRate());

        // 批量恢复（deleted = 0）
        // 方式一：逐条 updateById
//         articles.forEach(a -> {
//             a.setDeleted(0L);
//             articleMapper.updateById(a);
//         });

        // 方式二（推荐）：一条 SQL 批量更新
        articleMapper.update(null, new LambdaUpdateWrapper<ArticleDo>().in(ArticleDo::getId, ids).set(ArticleDo::getDeleted, 0L));
        return Result.success("恢复成功，共恢复 " + articles.size() + " 篇文章");
    }

    @Override
    public Result<String> cdDeleteArticle(Long id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String nowId= (String) claims.get("id");
        String username= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType= userTypeMapper.selectById(typeDm);
        ArticleDo article = articleMapper.selectById(id);
        String userId = article.getUserId();
        if (!userId.equals(nowId)) {
            return Result.error("您没有删除权限");
        }
        articleMapper.deleteById(id);
        threadPoolTaskExecutor.execute(() -> {
            try {
                String coverImg = article.getCoverImg();
                if (coverImg != null && !coverImg.isEmpty()) {
                    String objectName = new URI(coverImg).getPath().substring(1);
                    AliOssUtil.delete(objectName);
                }
            } catch (Exception e) {
                // 单张图片删除失败不影响其他图片
                log.error("删除文章封面失败, articleId={}, coverImg={}", article.getId(), article.getCoverImg(), e);
            }
            String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + username  + "彻底删除文章"+ "["+article.getTitle()+"]";
            logUtils.insertLog(nowId,username,logStr,userType.getTypeDm(),userType.getTypeName(),"system", LogRateEnum.WARN.getRate());
            commentMapper.delete(new LambdaQueryWrapper<CommentDo>().eq(CommentDo::getArticleId,id));
        });
        return Result.success("删除成功");
    }

    @Override
    public Result<String> cdDeleteArticleByIds(List<Long> ids) {
        // 获取当前登录用户信息
        Map<String, Object> claims = ThreadLocalUtil.get();
        String nowId = (String) claims.get("id");
        String username = (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType = userTypeMapper.selectById(typeDm);
        // 批量查询文章（selectBatchIds 兼容旧版本）
        List<ArticleDo> articles = articleMapper.selectBatchIds(ids);
        // 权限校验：只能删除自己的文章
        List<ArticleDo> noPermissionList = articles.stream()
                .filter(a -> !nowId.equals(a.getUserId()))
                .collect(Collectors.toList());
        if (!noPermissionList.isEmpty()) {
            String noPermissionTitles = noPermissionList.stream()
                    .map(ArticleDo::getTitle)
                    .collect(Collectors.joining("、"));
            return Result.error("您没有删除权限，文章：[" + noPermissionTitles + "] 不属于您");
        }
        // 批量删除文章
        articleMapper.deleteBatchIds(ids);
        // 异步删除 OSS 上的封面图片
        threadPoolTaskExecutor.execute(() -> {
            for (ArticleDo article : articles) {
                try {
                    String coverImg = article.getCoverImg();
                    if (coverImg != null && !coverImg.isEmpty()) {
                        String objectName = new URI(coverImg).getPath().substring(1);
                        AliOssUtil.delete(objectName);
                    }
                } catch (Exception e) {
                    // 单张图片删除失败不影响其他图片
                    log.error("删除文章封面失败, articleId={}, coverImg={}", article.getId(), article.getCoverImg(), e);
                }
            }
            // 批量删除关联评论
            commentMapper.delete(new LambdaQueryWrapper<CommentDo>().in(CommentDo::getArticleId, ids));
            // 记录日志
            String titles = articles.stream()
                    .map(ArticleDo::getTitle)
                    .collect(Collectors.joining("、"));
            String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + username + "彻底删除文章" + "[" + titles + "]";
            logUtils.insertLog(nowId, username, logStr, userType.getTypeDm(), userType.getTypeName(), "system", LogRateEnum.WARN.getRate());
        });
        return Result.success("删除成功，共删除 " + articles.size() + " 篇文章");
    }
    @Override
    public Result<String> updateArticle(UpdateArticleDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String nowId= (String) claims.get("id");
        String username= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType= userTypeMapper.selectById(typeDm);
        ArticleDo article = articleMapper.selectById(dto.getId());
        String userId = article.getUserId();
        if (!userId.equals(nowId)) {
            return Result.error("您没有修改权限");
        }
        BeanUtils.copyProperties(dto, article);
        Date now = new Date();
        article.setUpdateTime(now);
        String logStr = "[" + DateUtils.formatDateTime(now) + "]" + username  + "修改文章"+ "["+article.getTitle()+"]";
        logUtils.insertLog(nowId,username,logStr,userType.getTypeDm(),userType.getTypeName(),"system", LogRateEnum.INFO.getRate());
        articleMapper.updateById(article);
        return Result.success("修改成功");
    }

    @Override
    public Page<GetArticleTotalPageListVO> getArticleTotalPageList(GetArticleTotalPageListDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String userId= (String) claims.get("id");
        String keyword = dto.getKeyword();
        if (keyword != null && !keyword.isEmpty()) {
            List<String> keywords = searchMapper.getMySearchKeywords(userId, SearchEnum.CHAT.getMsg());
            if (!keywords.contains(keyword)) {
                SearchDo searchDo = new SearchDo();
                searchDo.setUserId(userId);
                searchDo.setKeyword(keyword);
                searchDo.setMenu(SearchEnum.CHAT.getMsg());
                searchMapper.insert(searchDo);
            }
        }
        Page<GetArticleTotalPageListVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        return articleMapper.getArticleTotalPageList(page,dto);
    }

    @Override
    public Page<GetArticleUserPageListVO> getArticleUserPageList(GetArticleUserPageListDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String username= (String) claims.get("username");
        String userId= (String) claims.get("id");
        String keyword = dto.getTitle();
        if (keyword != null && !keyword.isEmpty()) {
            List<String> keywords = searchMapper.getMySearchKeywords(userId, SearchEnum.ARTICLE.getMsg());
            if (!keywords.contains(keyword)) {
                SearchDo searchDo = new SearchDo();
                searchDo.setUserId(userId);
                searchDo.setKeyword(keyword);
                searchDo.setMenu(SearchEnum.ARTICLE.getMsg());
                searchMapper.insert(searchDo);
            }
        }
        Page<GetArticleUserPageListVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        return articleMapper.getArticleUserPageList(page,dto,username);
    }

    @Override
    public Page<GetArticleUserPageListVO> getRecycleArticleUserPageList(GetArticleUserPageListDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String username= (String) claims.get("username");
        Page<GetArticleUserPageListVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        return articleMapper.getRecycleArticleUserPageList(page,dto,username);
    }

    @Override
    public GetArticleVo getArticleById(Long id) {
        ArticleDo article= articleMapper.selectById(id);
        GetArticleVo vo = new GetArticleVo();
        BeanUtils.copyProperties(article,vo);
        // 查询用户
        UserDo user = userMapper.selectById(article.getUserId());
        if (user.getName()!=null) {
            vo.setName(user.getName());
        }else {
            vo.setName("未知");
        }
        if (article.getUploadTime() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            vo.setUploadTime(sdf.format(article.getUploadTime()));
        }
        return vo;
    }

    @Override
    public Result<String> uploadArticle(Long id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String nowId= (String) claims.get("id");
        String username= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType= userTypeMapper.selectById(typeDm);
        ArticleDo article = articleMapper.selectById(id);
        article.setState("已发布");
        Date now = new Date();
        article.setUploadTime(now);
        String logStr = "[" + DateUtils.formatDateTime(now) + "]" + username  + "发布文章"+ "["+article.getTitle()+"]";
        logUtils.insertLog(nowId,username,logStr,userType.getTypeDm(),userType.getTypeName(),"system", LogRateEnum.INFO.getRate());
        articleMapper.updateById(article);
        return Result.success("发布成功");
    }

    @Override
    public Result<String> cancelUploadArticle(Long id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String nowId= (String) claims.get("id");
        String username= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType= userTypeMapper.selectById(typeDm);
        ArticleDo article = articleMapper.selectById(id);
        article.setState("草稿");
        String logStr = "[" + DateUtils.formatDateTime(new Date()) + "]" + username  + "取消发布文章"+ "["+article.getTitle()+"]";
        logUtils.insertLog(nowId,username,logStr,userType.getTypeDm(),userType.getTypeName(),"system", LogRateEnum.INFO.getRate());
        articleMapper.updateById(article);
        return Result.success("取消发布成功");
    }

    @Override
    public GetArticleAndCommentVo getArticleAndComment(Long articleId) {
        ArticleDo article = articleMapper.selectById(articleId);
        UserDo articleUser = userMapper.selectById(article.getUserId());
        GetArticleVo articleVo = new GetArticleVo();
        BeanUtils.copyProperties(article,articleVo);
        String upvoteCount = stringRedisTemplate.opsForValue().get("upvote:"+articleId);
        if (upvoteCount==null) {
            synchronized (this) {
                upvoteCount = stringRedisTemplate.opsForValue().get("upvote:"+articleId);
                if (upvoteCount !=null){
                    articleVo.setUpvoteCount(Long.parseLong(upvoteCount));
                }
                stringRedisTemplate.opsForValue().set("upvote:"+articleId, String.valueOf(article.getUpvoteCount()),60, TimeUnit.SECONDS);
                articleVo.setUpvoteCount(article.getUpvoteCount());
            }
        } else {
            articleVo.setUpvoteCount(Long.parseLong(upvoteCount));
        }
        String collectCount = stringRedisTemplate.opsForValue().get("collect:"+articleId);
        if (collectCount==null) {
            synchronized (this) {
                collectCount = stringRedisTemplate.opsForValue().get("collect:"+articleId);
                if (collectCount !=null){
                    articleVo.setCollectCount(Long.parseLong(collectCount));
                }
                stringRedisTemplate.opsForValue().set("collect:"+articleId, String.valueOf(article.getCollectCount()),60, TimeUnit.SECONDS);
                articleVo.setCollectCount(article.getCollectCount());
            }
        } else {
            articleVo.setCollectCount(Long.parseLong(collectCount));
        }
        String commentCount = stringRedisTemplate.opsForValue().get("comment:"+articleId);
        if (commentCount==null) {
            synchronized (this) {
                commentCount = stringRedisTemplate.opsForValue().get("comment:"+articleId);
                if (commentCount !=null){
                    articleVo.setCommentCount(Long.parseLong(commentCount));
                }
                stringRedisTemplate.opsForValue().set("comment:"+articleId, String.valueOf(article.getCommentCount()),60, TimeUnit.SECONDS);
                articleVo.setCommentCount(article.getCommentCount());
            }
        } else {
            articleVo.setCommentCount(Long.parseLong(commentCount));
        }
        if (articleUser.getName()!=null) {
            articleVo.setName(articleUser.getName());
        }else {
            articleVo.setName("未知");
        }
        if (article.getUploadTime() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            articleVo.setUploadTime(sdf.format(article.getUploadTime()));
        }

        List<GetCommentListByArticleIdVo> commentList = commentMapper.selectCommentListByArticleId(articleId);

        Map<String, Object> claims = ThreadLocalUtil.get();
        String currentUserId = (String) claims.get("id");
        ArticleLikeDo articleLikeDo = articleLikeMapper.selectOne(new LambdaQueryWrapper<ArticleLikeDo>()
                .eq(ArticleLikeDo::getArticleId, articleId)
                .eq(ArticleLikeDo::getUserId, currentUserId));
        ArticleLikeToXQVo articleLikeToXQVo = new ArticleLikeToXQVo();
        if (articleLikeDo!=null) {
            articleLikeToXQVo.setIsUpvote(articleLikeDo.getUpvote());
            articleLikeToXQVo.setIsCollect(articleLikeDo.getCollect());
        } else {
            articleLikeToXQVo.setIsUpvote(0L);
            articleLikeToXQVo.setIsCollect(0L);
        }

        return new GetArticleAndCommentVo(articleVo,commentList,articleLikeToXQVo);
    }
}
