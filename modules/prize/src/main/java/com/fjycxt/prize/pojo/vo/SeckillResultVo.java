package com.fjycxt.prize.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "抢购结果VO")
public class SeckillResultVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单id")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "消耗积分")
    private Integer points;

    @Schema(description = "状态: 0-已抢购")
    private Long status;
}
