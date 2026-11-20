package com.fjycxt.model.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "预测结果")
public class PredictVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "年")
    private Integer year;

    @Schema(description = "月")
    private Integer month;

    @Schema(description = "房价")
    private Double price;

    @Schema(description = "环比变化")
    private Double changeRate;

    @Schema(description = "累计变化")
    private Double totalChange;

    @Schema(description = "预测类型")
    private String type;
}
