package com.fjycxt.article.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.api.pojo.dto.article.GetArticleTotalPageListDto;
import com.fjycxt.api.pojo.dto.article.UpdateArticleDto;
import com.fjycxt.api.pojo.vo.article.GetArticleTotalPageListVO;
import com.fjycxt.api.mapper.ArticleMapper;
import com.fjycxt.api.pojo.dto.article.AddArticleDto;
import com.fjycxt.api.pojo.dto.article.GetArticleUserPageListDto;
import com.fjycxt.api.pojo.vo.article.GetArticleAndCommentVo;
import com.fjycxt.api.pojo.vo.article.GetArticleUserPageListVO;
import com.fjycxt.api.pojo.vo.article.GetArticleVo;
import com.fjycxt.article.service.ArticleService;
import com.fjycxt.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@Validated
@RestController
@RequestMapping("/article")
@Tag(name = "文章管理")
public class ArticleController {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private ArticleService articleService;

    @PostMapping("/addArticle")
    @Operation(summary = "添加文章")
    public Result<String> addArticle(@Valid @RequestBody AddArticleDto dto) {
        return articleService.addArticle(dto);
    }

    @PostMapping("/deleteArticle")
    @Operation(summary = "删除文章")
    @Parameters({
            @Parameter(name = "id", description = "文章id", required = true)
    })
    public Result<String> deleteArticle(@Valid @NotNull(message = "文章id不能为空") Long id) {
        return articleService.deleteArticle(id);
    }

    @PostMapping("/deleteArticleByIds")
    @Operation(summary = "删除文章（批量）")
    public Result<String> deleteArticleByIds(@RequestBody @NotEmpty(message = "文章id不能为空") List<Long> ids) {
        return articleService.deleteArticleByIds(ids);
    }

    @PostMapping("/recoverArticle")
    @Operation(summary = "恢复文章")
    @Parameters({
            @Parameter(name = "id", description = "文章id", required = true)
    })
    public Result<String> recoverArticle(@Valid @NotNull(message = "文章id不能为空") Long id) {
        return articleService.recoverArticle(id);
    }

    @PostMapping("/recoverArticleByIds")
    @Operation(summary = "恢复文章（批量）")
    public Result<String> recoverArticleByIds(@RequestBody @NotEmpty(message = "文章id不能为空") List<Long> ids) {
        return articleService.recoverArticleByIds(ids);
    }

    @PostMapping("/cdDeleteArticle")
    @Operation(summary = "彻底删除文章")
    @Parameters({
            @Parameter(name = "id", description = "文章id", required = true)
    })
    public Result<String> cdDeleteArticle(@Valid @NotNull(message = "文章id不能为空") Long id) {
        return articleService.cdDeleteArticle(id);
    }

    @PostMapping("/cdDeleteArticleByIds")
    @Operation(summary = "彻底删除文章（批量）")
    public Result<String> cdDeleteArticleByIds(@RequestBody @NotEmpty(message = "文章id不能为空") List<Long> ids) {
        return articleService.cdDeleteArticleByIds(ids);
    }

    @PostMapping("/updateArticle")
    @Operation(summary = "修改文章")
    public Result<String> updateArticle(@Valid @RequestBody UpdateArticleDto dto) {
        return articleService.updateArticle(dto);
    }

    @PostMapping("/getArticleTotalPageList")
    @Operation(summary = "获取文章列表")
    public Result<Page<GetArticleTotalPageListVO>> getArticleTotalPageList(@Valid @RequestBody GetArticleTotalPageListDto dto) {
        return Result.success(articleService.getArticleTotalPageList(dto));
    }

    @PostMapping("/getArticleUserPageList")
    @Operation(summary = "获取个人文章列表")
    public Result<Page<GetArticleUserPageListVO>> getArticleUserPageList(@Valid @RequestBody GetArticleUserPageListDto dto) {
        Page<GetArticleUserPageListVO> page = articleService.getArticleUserPageList(dto);
        return Result.success(page);
    }

    @PostMapping("/getRecycleArticleUserPageList")
    @Operation(summary = "获取回收站个人文章列表")
    public Result<IPage<GetArticleUserPageListVO>> getRecycleArticleUserPageList(@Valid @RequestBody GetArticleUserPageListDto dto) {
        IPage<GetArticleUserPageListVO> page = articleService.getRecycleArticleUserPageList(dto);
        return Result.success(page);
    }

    @PostMapping("/getArticleById")
    @Operation(summary = "获取文章详情")
    @Parameters({
            @Parameter(name = "id", description = "文章id", required = true)
    })
    public Result<GetArticleVo> getArticleById(@Valid @NotNull(message = "文章id不能为空") Long id) {
        GetArticleVo article = articleService.getArticleById(id);
        return Result.success(article);
    }

    @PostMapping("/uploadArticle")
    @Operation(summary = "发布文章")
    @Parameters({
            @Parameter(name = "id", description = "文章id", required = true)
    })
    public Result<String> uploadArticle(@Valid @NotNull(message = "文章id不能为空") Long id) {
        return articleService.uploadArticle(id);
    }

    @PostMapping("/cancelUploadArticle")
    @Operation(summary = "取消发布文章")
    @Parameters({
            @Parameter(name = "id", description = "文章id", required = true)
    })
    public Result<String> cancelUploadArticle(@Valid @NotNull(message = "文章id不能为空") Long id) {
        return articleService.cancelUploadArticle(id);
    }

    @PostMapping("/getArticleTotal")
    @Operation(summary = "获取文章总数")
    public Integer getArticleTotal() {
        return articleMapper.getArticleTotal();
    }

    @PostMapping("/getArticleAndComment")
    @Operation(summary = "获取文章详情及评论列表")
    @Parameters({
            @Parameter(name = "id", description = "文章id", required = true)
    })
    public Result<GetArticleAndCommentVo> getArticleAndComment(@Valid @NotNull(message = "文章id不能为空") Long id) {
        GetArticleAndCommentVo vo = articleService.getArticleAndComment(id);
        return Result.success(vo);
    }
}
