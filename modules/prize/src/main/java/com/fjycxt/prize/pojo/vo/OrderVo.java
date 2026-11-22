package com.fjycxt.prize.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@Schema(description = "抢购订单VO")
public class OrderVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单id")
    private Long id;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "奖品id")
    private Long prizeId;

    @Schema(description = "奖品名称")
    private String prizeName;

    @Schema(description = "奖品封面")
    private String coverImg;

    @Schema(description = "消耗积分")
    private Integer points;

    @Schema(description = "状态: 0-已抢购, 1-已取消, 2-已落实")
    private Long status;

    @Schema(description = "状态描述")
    private String statusDesc;

    @Schema(description = "抢购时间")
    private Date createTime;
}
