package com.fjycxt.prize.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "抢购DTO")
public class SeckillDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "奖品id不能为空")
    @Schema(description = "奖品id")
    private Long prizeId;

    @Schema(description = "请求幂等标识(可选,防重复提交)")
    private String requestId;
}
