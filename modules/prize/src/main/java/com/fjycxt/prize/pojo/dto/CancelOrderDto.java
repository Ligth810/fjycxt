package com.fjycxt.prize.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "取消订单DTO")
public class CancelOrderDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "订单id不能为空")
    @Schema(description = "订单id")
    private Long orderId;
}
