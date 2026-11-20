package com.fjycxt.article.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.api.pojo.dto.ArticleLike.GetLikeArticlePageListDto;
import com.fjycxt.api.pojo.vo.ArticleLike.GetLikeArticlePageListVO;

public interface ArticleLikeService {

    /**
     * @description 点赞文章
     * @author 黄家力
     * @date 2026/10/31 21:44
     * @param articleId 文章id
     * @return Result<String>
     */
    Result<String> upvoteArticle(Long articleId);

    /**
     * @description 取消点赞文章
     * @author 黄家力
     * @date 2026/10/31 21:44
     * @param articleId 文章id
     * @return Result<String>
     */
    Result<String> cancelUpvoteArticle(Long articleId);

    /**
     * @description 收藏文章
     * @author 黄家力
     * @date 2026/10/31 21:44
     * @param articleId 文章id
     * @return Result<String>
     */
    Result<String> collectArticle(Long articleId);

    /**
     * @description 取消收藏文章
     * @author 黄家力
     * @date 2026/10/31 21:44
     * @param articleId 文章id
     * @return Result<String>
     */
    Result<String> cancelCollectArticle(Long articleId);


    /**
     * @description 获取个人喜欢的文章
     * @author 黄家力
     * @date 2026/11/3 21:44
     * @param dto
     * @return Page<GetLikeArticlePageListVO>
     */
    Page<GetLikeArticlePageListVO> getLikeArticlePageList(GetLikeArticlePageListDto dto);
}
