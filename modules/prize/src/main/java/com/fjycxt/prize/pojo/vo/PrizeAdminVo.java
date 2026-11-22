package com.fjycxt.prize.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@Schema(description = "管理端商品VO")
public class PrizeAdminVo implements Serializable {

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

    @Schema(description = "剩余库存")
    private Integer stock;

    @Schema(description = "已售数量")
    private Integer soldCount;

    @Schema(description = "发布类型: 1-立即发布, 2-定时发布")
    private Long publishType;

    @Schema(description = "开抢时间")
    private Date publishTime;

    @Schema(description = "抢购结束时间")
    private Date endTime;

    @Schema(description = "状态: 0-待发布, 1-抢购中, 2-已售罄, 3-已结束")
    private Long status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新时间")
    private Date updateTime;
}
