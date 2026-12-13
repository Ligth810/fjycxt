package com.fjycxt.api.pojo.dto.article;

import com.fjycxt.common.mybatisplus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取个人文章列表Dto")
public class GetArticleUserPageListDto extends PageParam implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "文章状态")
    private String state;
}
