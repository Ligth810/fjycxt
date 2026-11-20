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

    @Schema(description = "总积分")
    private Integer totalPoints;
}
