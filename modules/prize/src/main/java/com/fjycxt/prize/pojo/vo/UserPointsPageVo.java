package com.fjycxt.prize.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;

@Data
@Schema(description = "获取用户积分列表Vo")
public class UserPointsPageVo implements Serializable {

    private static final long serialVersionUID = 992141674717829615L;

    /**
     * 用户昵称
     */
    @Schema(description = "用户昵称")
    private String name;
    /**
     * 当天已获得积分
     */
    @Schema(description = "当天已获得积分")
    private Integer todayPoints;
    /**
     * 总积分
     */
    @Schema(description = "总积分")
    private Integer totalPoints;
    /**
     * 积分余额
     */
    @Schema(description = "积分余额")
    private Integer balancePoints;
    /**
     * 使用积分总和
     */
    @Schema(description = "使用积分总和")
    private Integer usedPoints;
    /**
     * 最后一次领取日期(Asia/Shanghai)
     */
    @Schema(description = "最后一次领取日期(Asia/Shanghai)")
    private LocalDate lastClaimTime;
}
