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
@TableName("article")
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "文章表")
public class ArticleDo {

    @Schema(description = "id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "封面")
    private String coverImg;

    @Schema(description = "文章状态")
    private String state;

    @Schema(description = "用户id")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "修改时间")
    private Date updateTime;

    @Schema(description = "发布时间")
    private Date uploadTime;

    @Schema(description = "删除状态")
    private Long deleted;

    @Schema(description = "点赞数")
    private Long upvoteCount;

    @Schema(description = "收藏数")
    private Long collectCount;

    @Schema(description = "评论数")
    private Long commentCount;
}
