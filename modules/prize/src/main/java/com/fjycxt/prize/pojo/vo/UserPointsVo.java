package com.fjycxt.prize.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "查询用户积分Vo")
public class UserPointsVo implements Serializable {

    private static final long serialVersionUID = 992141674717829615L;

    @Schema(description = "当天已获得积分")
    private Integer todayPoints;

    @Schema(description = "积分余额")
    private Integer balancePoints;

    @Schema(description = "使用积分总和")
    private Integer usedPoints;

    @Schema(description = "总积分")
    private Integer totalPoints;
}
