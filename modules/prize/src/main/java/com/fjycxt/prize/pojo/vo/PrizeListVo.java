package com.fjycxt.prize.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "商品列表VO")
public class PrizeListVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品id")
    private Long id;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "商品描述")
    private String description;

    @Schema(description = "封面图")
    private String coverImg;

    @Schema(description = "商品价格(积分)")
    private Integer price;

    @Schema(description = "每人限购数量")
    private Integer personLimit;

    @Schema(description = "剩余库存(待发布时为空)")
    private Integer stock;

    @Schema(description = "已售数量(待发布时为空)")
    private Integer soldCount;

    @Schema(description = "开抢时间毫秒戳")
    private Long publishTimeMs;

    @Schema(description = "抢购结束时间毫秒戳")
    private Long endTimeMs;

    @Schema(description = "服务端当前时间毫秒戳")
    private Long serverTimeMs;

    @Schema(description = "距开抢剩余毫秒")
    private Long remainMs;

    @Schema(description = "距结束剩余毫秒")
    private Long remainEndMs;

    @Schema(description = "状态: 0-待发布, 1-抢购中, 2-已售罄, 3-已结束")
    private Long status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "当前用户是否可抢购")
    private Boolean canBuy;

    @Schema(description = "当前用户已抢购数量")
    private Integer boughtCount;
}
