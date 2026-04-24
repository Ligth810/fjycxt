package com.fjycxt.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.mapper.ArticleMapper;
import com.fjycxt.mapper.CommentMapper;
import com.fjycxt.mapper.UserMapper;
import com.fjycxt.mapper.UserTypeMapper;
import com.fjycxt.pojo.Do.ArticleDo;
import com.fjycxt.pojo.Do.UserDo;
import com.fjycxt.pojo.Do.UserTypeDo;
import com.fjycxt.pojo.Dto.article.AddArticleDto;
import com.fjycxt.pojo.Dto.article.GetArticleTotalPageListDto;
import com.fjycxt.pojo.Dto.article.GetArticleUserPageListDto;
import com.fjycxt.pojo.Dto.article.UpdateArticleDto;
import com.fjycxt.common.domain.Result;
import com.fjycxt.pojo.Vo.article.GetArticleAndCommentVo;
import com.fjycxt.pojo.Vo.article.GetArticleTotalPageListVO;
import com.fjycxt.pojo.Vo.article.GetArticleUserPageListVO;
import com.fjycxt.pojo.Vo.article.GetArticleVo;
import com.fjycxt.pojo.Vo.comment.GetCommentListByArticleIdVo;
import com.fjycxt.service.ArticleService;
import com.fjycxt.common.utils.LogUtils;
import com.fjycxt.common.utils.ThreadLocalUtil;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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
    private ArticleMapper articleMapper;

    @Resource
    private UserTypeMapper userTypeMapper;

    @Override
    public Result<String> addArticle(AddArticleDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String id= (String) claims.get("id");
        String username= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType= userTypeMapper.selectById(Long.valueOf(typeDm));
        String title=dto.getTitle();
        Integer count=articleMapper.selectArticleIsExist(title,username);
        if (count>0) {
            return Result.error("文章已存在");
        }
        ArticleDo article = new ArticleDo();
        BeanUtils.copyProperties(dto, article);
        article.setUserId(id);
        article.setState("草稿");
        article.setUsername(username);
        article.setCreateTime(new Date());
        article.setUpdateTime(new Date());
        article.setId(UUID.randomUUID().toString());

        Date now = new Date();
        // 创建日期格式化器，精确到毫秒
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        String logStr = "[" + formattedTime + "]" + username  + "添加文章"+ "["+article.getTitle()+"]";
        logUtils.insertLog(id,username,logStr,userType.getTypeDm(),userType.getTypeName(),"system");
        articleMapper.insert(article);
        return Result.success("添加成功");
    }

    @Override
    public Result<String> deleteArticle(String id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String nowId= (String) claims.get("id");
        String username= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType= userTypeMapper.selectById(Long.valueOf(typeDm));
        ArticleDo article = articleMapper.selectById(id);
        String userId = article.getUserId();
        if (!userId.equals(nowId)) {
            return Result.error("您没有删除权限");
        }
        if (article.getState().equals("已发布")) {
            return Result.error("不能删除已发布文章");
        }
        Date now = new Date();
        // 创建日期格式化器，精确到毫秒
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        String logStr = "[" + formattedTime + "]" + username  + "删除文章"+ "["+article.getTitle()+"]";
        logUtils.insertLog(nowId,username,logStr,userType.getTypeDm(),userType.getTypeName(),"system");
        article.setDeleted(1L);
        articleMapper.updateById(article);
        return Result.success("删除成功");
    }

    @Override
    public Result<String> recoverArticle(String id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String nowId= (String) claims.get("id");
        String username= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType= userTypeMapper.selectById(Long.valueOf(typeDm));
        ArticleDo article = articleMapper.selectById(id);
        String userId = article.getUserId();
        if (!userId.equals(nowId)) {
            return Result.error("您没有删除权限");
        }
        Date now = new Date();
        // 创建日期格式化器，精确到毫秒
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        String logStr = "[" + formattedTime + "]" + username  + "恢复文章"+ "["+article.getTitle()+"]";
        logUtils.insertLog(nowId,username,logStr,userType.getTypeDm(),userType.getTypeName(),"system");
        article.setDeleted(0L);
        articleMapper.updateById(article);
        return Result.success("恢复成功");
    }

    @Override
    public Result<String> cdDeleteArticle(String id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String nowId= (String) claims.get("id");
        String username= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType= userTypeMapper.selectById(Long.valueOf(typeDm));
        ArticleDo article = articleMapper.selectById(id);
        String userId = article.getUserId();
        if (!userId.equals(nowId)) {
            return Result.error("您没有删除权限");
        }
        Date now = new Date();
        // 创建日期格式化器，精确到毫秒
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        String logStr = "[" + formattedTime + "]" + username  + "彻底删除文章"+ "["+article.getTitle()+"]";
        logUtils.insertLog(nowId,username,logStr,userType.getTypeDm(),userType.getTypeName(),"system");
        articleMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @Override
    public Result<String> updateArticle(UpdateArticleDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String nowId= (String) claims.get("id");
        String username= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType= userTypeMapper.selectById(Long.valueOf(typeDm));
        ArticleDo article = articleMapper.selectById(dto.getId());
        String userId = article.getUserId();
        if (!userId.equals(nowId)) {
            return Result.error("您没有修改权限");
        }
        BeanUtils.copyProperties(dto, article);
        article.setUpdateTime(new Date());
        Date now = new Date();
        // 创建日期格式化器，精确到毫秒
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        String logStr = "[" + formattedTime + "]" + username  + "修改文章"+ "["+article.getTitle()+"]";
        logUtils.insertLog(nowId,username,logStr,userType.getTypeDm(),userType.getTypeName(),"system");
        articleMapper.updateById(article);
        return Result.success("修改成功");
    }

    @Override
    public IPage<GetArticleTotalPageListVO> getArticleTotalPageList(GetArticleTotalPageListDto dto) {
        IPage<GetArticleTotalPageListVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        return articleMapper.getArticleTotalPageList(page,dto);
    }

    @Override
    public IPage<GetArticleUserPageListVO> getArticleUserPageList(GetArticleUserPageListDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String username= (String) claims.get("username");
        IPage<GetArticleUserPageListVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        return articleMapper.getArticleUserPageList(page,dto,username);
    }

    @Override
    public IPage<GetArticleUserPageListVO> getRecycleArticleUserPageList(GetArticleUserPageListDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String username= (String) claims.get("username");
        IPage<GetArticleUserPageListVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        return articleMapper.getRecycleArticleUserPageList(page,dto,username);
    }

    @Override
    public GetArticleVo getArticleById(String id) {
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
    public Result<String> uploadArticle(String id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String nowId= (String) claims.get("id");
        String username= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType= userTypeMapper.selectById(Long.valueOf(typeDm));
        ArticleDo article = articleMapper.selectById(id);
        article.setState("已发布");
        article.setUploadTime(new Date());
        Date now = new Date();
        // 创建日期格式化器，精确到毫秒
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        String logStr = "[" + formattedTime + "]" + username  + "发布文章"+ "["+article.getTitle()+"]";
        logUtils.insertLog(nowId,username,logStr,userType.getTypeDm(),userType.getTypeName(),"system");
        articleMapper.updateById(article);
        return Result.success("发布成功");
    }

    @Override
    public Result<String> cancelUploadArticle(String id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        String nowId= (String) claims.get("id");
        String username= (String) claims.get("username");
        Integer typeDm = (Integer) claims.get("userTypeDm");
        UserTypeDo userType= userTypeMapper.selectById(Long.valueOf(typeDm));
        ArticleDo article = articleMapper.selectById(id);
        article.setState("草稿");
        Date now = new Date();
        // 创建日期格式化器，精确到毫秒
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = sdf.format(now);
        String logStr = "[" + formattedTime + "]" + username  + "取消发布文章"+ "["+article.getTitle()+"]";
        logUtils.insertLog(nowId,username,logStr,userType.getTypeDm(),userType.getTypeName(),"system");
        articleMapper.updateById(article);
        return Result.success("取消发布成功");
    }

    @Override
    public Integer getArticleTotal() {
        return articleMapper.getArticleTotal();
    }

    @Override
    public GetArticleAndCommentVo getArticleAndComment(String articleId) {
//        GetArticleAndCommentVo vo = new GetArticleAndCommentVo();
//        ArticleDo article = articleMapper.selectById(articleId);
//        // 查询用户
//        UserDo user = userMapper.selectById(article.getUserId());
//        GetArticleVo articleVo = new GetArticleVo();
//        BeanUtils.copyProperties(article,articleVo);
//        if (user.getName()!=null) {
//            articleVo.setName(user.getName());
//        }else {
//            articleVo.setName("未知");
//        }
//        if (article.getUploadTime() != null) {
//            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//            articleVo.setUploadTime(sdf.format(article.getUploadTime()));
//        }
//        List<GetCommentListByArticleIdVo> commentList = commentMapper.selectCommentListByArticleId(articleId);
//        vo.setArticle(articleVo);
//        vo.setCommentList(commentList);
//        return vo;
        ArticleDo article = articleMapper.selectById(articleId);
        UserDo user = userMapper.selectById(article.getUserId());
        GetArticleVo articleVo = new GetArticleVo();
        BeanUtils.copyProperties(article,articleVo);
        if (user.getName()!=null) {
            articleVo.setName(user.getName());
        }else {
            articleVo.setName("未知");
        }
        if (article.getUploadTime() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            articleVo.setUploadTime(sdf.format(article.getUploadTime()));
        }
        List<GetCommentListByArticleIdVo> commentList = commentMapper.selectCommentListByArticleId(articleId);
        return new GetArticleAndCommentVo(articleVo,commentList);
    }
}
