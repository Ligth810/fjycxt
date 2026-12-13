package com.fjycxt.prize.pojo.dto;

import com.fjycxt.common.mybatisplus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "商品分页查询DTO")
public class GetPrizePageDto extends PageParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品名称关键字")
    private String keyword;
}
