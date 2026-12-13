package com.fjycxt.prize.pojo.dto;

import com.fjycxt.common.mybatisplus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "管理端商品分页查询DTO")
public class GetAdminPrizePageDto extends PageParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品名称关键字")
    private String keyword;

    @Schema(description = "状态: 0-待发布, 1-抢购中, 2-已售罄, 3-已结束")
    private Long status;
}
