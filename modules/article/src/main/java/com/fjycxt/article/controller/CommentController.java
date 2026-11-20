package com.fjycxt.article.controller;

import com.fjycxt.api.pojo.dto.comment.AddCommentDto;
import com.fjycxt.article.service.CommentService;
import com.fjycxt.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/comment")
@Tag(name = "评论管理")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping("/addComment")
    @Operation(summary = "添加评论")
    public Result addComment(@Valid @RequestBody AddCommentDto dto) {
        return commentService.addComment(dto);
    }

    @PostMapping("/deleteComment")
    @Operation(summary = "删除评论")
    @Parameters({
            @Parameter(name = "id", description = "评论ID", required = true)
    })
    public Result<String> deleteComment(Long id) {
        return commentService.deleteComment(id);
    }
}
