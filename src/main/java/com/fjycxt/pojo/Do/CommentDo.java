package com.fjycxt.pojo.Do;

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
    private String id;

    @Schema(description = "文章id")
    private String articleId;

    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "用户id")
    private String userId;

    @Schema(description = "发布时间")
    private Date uploadTime;
}
