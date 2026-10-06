package com.fjycxt.pojo.Vo.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "模型预测明细")
public class ModelDetailsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "日期")
    private String date;

    @Schema(description = "实际值")
    private Double realPrice;

    @Schema(description = "预测值")
    private Double predictPrice;

    @Schema(description = "误差")
    private Double error;

    @Schema(description = "误差百分比")
    private Double errorPercent;
}
