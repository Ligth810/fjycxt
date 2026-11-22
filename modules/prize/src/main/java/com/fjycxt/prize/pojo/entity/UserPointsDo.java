package com.fjycxt.prize.pojo.entity;

import java.time.LocalDate;
import lombok.Data;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "user_points" )
@Schema(description = "用户积分")
public class UserPointsDo implements Serializable {

    private static final long serialVersionUID = 992141674717829615L;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID",name="userId",implementation = Long.class)
    @TableId
    private Long userId;
    /**
     * 当天已获得积分
     */
    @Schema(description = "当天已获得积分",name="todayPoints",implementation = Integer.class)
    private Integer todayPoints;
    /**
     * 总积分
     */
    @Schema(description = "总积分",name="totalPoints",implementation = Integer.class)
    private Integer totalPoints;
    /**
     * 积分余额
     */
    @Schema(description = "积分余额",name="balancePoints",implementation = Integer.class)
    private Integer balancePoints;
    /**
     * 使用积分总和
     */
    @Schema(description = "使用积分总和",name="usedPoints",implementation = Integer.class)
    private Integer usedPoints;
    /**
     * 最后一次领取日期(Asia/Shanghai)
     */
    @Schema(description = "最后一次领取日期(Asia/Shanghai)",name="lastClaimTime",implementation = LocalDate.class)
    private LocalDate lastClaimTime;
}
