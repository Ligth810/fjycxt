package com.fjycxt.model.pojo.Vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "模型指标")
public class ModelMetricsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "RMSE")
    private Double rmse;

    @Schema(description = "MSE")
    private Double mse;

    @Schema(description = "MAE")
    private Double mae;

    @Schema(description = "MAPE")
    private Double mape;

    @Schema(description = "R2")
    private Double r2;

    @Schema(description = "模型类型")
    private String modelType;
}
