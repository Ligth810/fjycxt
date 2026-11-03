package com.fjycxt.api.pojo.Vo.article;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取个人文章列表Vo")
public class GetArticleUserPageListVO implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "id")
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "文章状态")
    private String state;

    @Schema(description = "更新时间")
    private String updateTime;

    @Schema(description = "发布时间")
    private String uploadTime;
}
