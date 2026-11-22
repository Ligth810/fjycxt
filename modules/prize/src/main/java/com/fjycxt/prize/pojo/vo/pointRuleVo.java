package com.fjycxt.prize.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "积分规则VO")
public class pointRuleVo implements Serializable {

    @Schema(description = "每次预测获得积分规则")
    private Integer everyPredictPoint;

    @Schema(description = "每天预最多获得积分规则")
    private Integer dailyMaxPoint;
}
