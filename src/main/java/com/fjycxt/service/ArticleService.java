package com.fjycxt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.pojo.Dto.article.GetArticleTotalPageListDto;
import com.fjycxt.pojo.Dto.article.GetArticleUserPageListDto;
import com.fjycxt.pojo.Vo.article.GetArticleAndCommentVo;
import com.fjycxt.pojo.Dto.article.AddArticleDto;
import com.fjycxt.pojo.Dto.article.UpdateArticleDto;
import com.fjycxt.common.domain.Result;
import com.fjycxt.pojo.Vo.article.GetArticleTotalPageListVO;
import com.fjycxt.pojo.Vo.article.GetArticleUserPageListVO;
import com.fjycxt.pojo.Vo.article.GetArticleVo;
import java.util.List;

public interface ArticleService {

    /**
     * @description 添加文章
     * @author 黄家力
     * @date 2026/1/3 下午1:29
     * @param dto
     * @return Result<String>
     */
    Result<String> addArticle(AddArticleDto dto);

    /**
     * @description 删除文章
     * @author 黄家力
     * @date 2026/1/3 下午1:29
     * @param id
     * @return Result<String>
     */
    Result<String> deleteArticle(String id);

    /**
     * @description 删除文章（批量）
     * @author 黄家力
     * @date 2026/1/3 下午1:29
     * @param ids 文章id集合
     * @return Result<String>
     */
    Result<String> deleteArticleByIds(List<String> ids);

    /**
     * @description 恢复文章
     * @author 黄家力
     * @date 2026/3/31 下午1:40
     * @param id
     * @return Result<String>
     */
    Result<String> recoverArticle(String id);

    /**
     * @description 恢复文章（批量）
     * @author 黄家力
     * @date 2026/3/31 下午1:40
     * @param ids 文章id集合
     * @return Result<String>
     */
    Result<String> recoverArticleByIds(List<String> ids);

    /**
     * @description 彻底删除文章
     * @author 黄家力
     * @date 2026/3/31 下午1:42
     * @param id
     * @return Result<String>
     */
    Result<String> cdDeleteArticle(String id);

    /**
     * @description 彻底删除文章（批量）
     * @author 黄家力
     * @date 2026/3/31 下午1:42
     * @param ids 文章id集合
     * @return Result<String>
     */
    Result<String> cdDeleteArticleByIds(List<String> ids);

    /**
     * @description 修改文章
     * @author 黄家力
     * @date 2026/1/3 下午1:29
     * @param dto
     * @return Result<String>
     */
    Result<String> updateArticle(UpdateArticleDto dto);

    /**
     * @description 获取文章列表
     * @author 黄家力
     * @date 2026/10/26 21:33
     * @param dto
     * @return Page<GetArticleTotalPageListVO>
     */
    Page<GetArticleTotalPageListVO> getArticleTotalPageList(GetArticleTotalPageListDto dto);

    /**
     * @description 获取个人文章列表
     * @author 黄家力
     * @date 2026/1/3 下午2:54
     * @param dto
     * @return vo
     */
    Page<GetArticleUserPageListVO> getRecycleArticleUserPageList(GetArticleUserPageListDto dto);

    /**
     * @description 获取回收站个人文章列表
     * @author 黄家力
     * @date 2026/3/31 下午1:47
     * @param dto
     * @return vo
     */
    Page<GetArticleUserPageListVO> getArticleUserPageList(GetArticleUserPageListDto dto);

    /**
     * @description 获取文章详情
     * @author 黄家力
     * @date 2026/1/3 下午3:08
     * @param id
     * @return  vo
     */
    GetArticleVo getArticleById(String id);

    /**
     * @description 发布文章
     * @author 黄家力
     * @date 2026/1/3 下午3:30
     * @param id
     * @return Result<String>
     */
    Result<String> uploadArticle(String id);

    /**
     * @description 取消发布文章
     * @author 黄家力
     * @date 2026/1/3 下午3:35
     * @param  id
     * @return  Result<String>
     */
    Result<String> cancelUploadArticle(String id);

    /**
     * @description 查找文章详情和评论列表
     * @author 黄家力
     * @date 2026/4/24 下午11:26
     * @param articleId
     * @return vo
     */
    GetArticleAndCommentVo getArticleAndComment(String articleId);
}
