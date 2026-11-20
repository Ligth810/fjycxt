package com.fjycxt.api.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@TableName("comment")
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "评论表")
public class CommentDo {

    @Schema(description = "id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "文章id")
    private Long articleId;

    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "用户id")
    private Long userId;

    @Schema(description = "发布时间")
    private Date uploadTime;
}
