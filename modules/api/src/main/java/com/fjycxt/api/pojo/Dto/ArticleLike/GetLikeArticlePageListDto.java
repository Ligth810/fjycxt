package com.fjycxt.api.pojo.Dto.ArticleLike;

import com.fjycxt.common.mybatisplus.page.PageDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取喜欢文章列表dto")
public class GetLikeArticlePageListDto extends PageDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "关键字")
    private String keyword;
}
