package com.fjycxt.prize.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@Schema(description = "商品改期DTO")
public class ReschedulePrizeDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "商品id不能为空")
    @Schema(description = "商品id")
    private Long id;

    @NotNull(message = "开抢时间不能为空")
    @Schema(description = "开抢时间")
    private Date publishTime;

    @NotNull(message = "抢购结束时间不能为空")
    @Schema(description = "抢购结束时间")
    private Date endTime;
}
