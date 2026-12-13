package com.fjycxt.api.pojo.dto.ArticleLike;

import com.fjycxt.common.mybatisplus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取喜欢文章列表dto")
public class GetLikeArticlePageListDto extends PageParam implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "关键字")
    private String keyword;
}
