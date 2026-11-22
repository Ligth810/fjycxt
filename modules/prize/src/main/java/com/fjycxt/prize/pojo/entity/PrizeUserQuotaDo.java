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
@TableName("prize_user_quota")
@Schema(description = "奖品每人限购计数表")
public class PrizeUserQuotaDo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键", name = "id", implementation = Long.class)
    private Long id;

    @Schema(description = "奖品id", name = "prizeId", implementation = Long.class)
    private Long prizeId;

    @Schema(description = "用户id", name = "userId", implementation = Long.class)
    private Long userId;

    @Schema(description = "已抢购数量", name = "quantity", implementation = Integer.class)
    private Integer quantity;

    @Schema(description = "更新时间", name = "updateTime", implementation = Date.class)
    private Date updateTime;
}
