package com.fjycxt.service;

import com.fjycxt.common.domain.Result;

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
}
