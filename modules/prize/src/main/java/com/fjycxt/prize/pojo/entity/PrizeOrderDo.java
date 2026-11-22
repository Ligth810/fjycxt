package com.fjycxt.prize.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("prize_order")
public class PrizeOrderDo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键", name = "id", implementation = Long.class)
    private Long id;

    @Schema(description = "订单号", name = "orderNo", implementation = String.class)
    private String orderNo;

    @Schema(description = "奖品id", name = "prizeId", implementation = Long.class)
    private Long prizeId;

    @Schema(description = "用户id", name = "userId", implementation = Long.class)
    private Long userId;

    @Schema(description = "下单时积分单价快照", name = "points", implementation = Integer.class)
    private Integer points;

    /**
     * 0-已抢购 1-已取消 2-已落实
     */
    @Schema(description = "状态: 0-已抢购, 1-已取消, 2-已落实", name = "status", implementation = Long.class)
    private Long status;

    @Schema(description = "创建时间", name = "createTime", implementation = Date.class)
    private Date createTime;

    @Schema(description = "更新时间", name = "updateTime", implementation = Date.class)
    private Date updateTime;
}
