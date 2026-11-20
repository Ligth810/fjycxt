package com.fjycxt.article.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.api.pojo.dto.ArticleLike.GetLikeArticlePageListDto;
import com.fjycxt.api.pojo.vo.ArticleLike.GetLikeArticlePageListVO;
import com.fjycxt.article.service.ArticleLikeService;
import com.fjycxt.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/articleLike")
@Tag(name = "文章点赞管理")
public class ArticleLikeController {

    @Autowired
    private ArticleLikeService articleLikeService;

    @PostMapping("/upvoteArticle")
    @Operation(summary = "点赞文章")
    @Parameters({
            @Parameter(name = "articleId", description = "文章ID", required = true)
    })
    public Result<String> upvoteArticle(@Valid @NotNull(message = "文章ID不能为空") Long articleId) {
        return articleLikeService.upvoteArticle(articleId);
    }

    @PostMapping("/cancelUpvoteArticle")
    @Operation(summary = "取消点赞文章")
    @Parameters({
            @Parameter(name = "articleId", description = "文章ID", required = true)
    })
    public Result<String> cancelUpvoteArticle(@Valid @NotNull(message = "文章ID不能为空") Long articleId) {
        return articleLikeService.cancelUpvoteArticle(articleId);
    }

    @PostMapping("/collectArticle")
    @Operation(summary = "收藏文章")
    @Parameters({
            @Parameter(name = "articleId", description = "文章ID", required = true)
    })
    public Result<String> collectArticle(@Valid @NotNull(message = "文章ID不能为空") Long articleId) {
        return articleLikeService.collectArticle(articleId);
    }

    @PostMapping("/cancelCollectArticle")
    @Operation(summary = "取消收藏文章")
    @Parameters({
            @Parameter(name = "articleId", description = "文章ID", required = true)
    })
    public Result<String> cancelCollectArticle(@Valid @NotNull(message = "文章ID不能为空") Long articleId) {
        return articleLikeService.cancelCollectArticle(articleId);
    }

    @PostMapping("/getLikeArticlePageList")
    @Operation(summary = "获取个人喜欢的文章")
    public Result<Page<GetLikeArticlePageListVO>> getLikeArticlePageList(@Valid @RequestBody GetLikeArticlePageListDto dto) {
        return Result.success(articleLikeService.getLikeArticlePageList(dto));
    }
}
