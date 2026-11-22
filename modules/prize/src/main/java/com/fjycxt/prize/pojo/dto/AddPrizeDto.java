package com.fjycxt.prize.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

@Data
@Schema(description = "添加商品DTO")
public class AddPrizeDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "商品名称不能为空")
    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "商品描述")
    private String description;

    @NotBlank(message = "封面图不能为空")
    @Schema(description = "封面图")
    private String coverImg;

    @NotNull(message = "商品价格不能为空")
    @Min(value = 0, message = "商品价格不能小于0")
    @Schema(description = "商品价格(积分)")
    private Integer price;

    @NotNull(message = "限购数量不能为空")
    @Min(value = 1, message = "限购数量至少为1")
    @Schema(description = "每人限购数量")
    private Integer personLimit;

    @NotNull(message = "商品库存不能为空")
    @Min(value = 1, message = "商品库存至少为1")
    @Schema(description = "商品库存")
    private Integer stock;

    @NotNull(message = "发布类型不能为空")
    @Schema(description = "发布类型(1:立即发布,2:定时发布)")
    private Long publishType;

    @Schema(description = "开抢时间(立即发布由服务端取当前时间)")
    private Date publishTime;

    @NotNull(message = "抢购结束时间不能为空")
    @Schema(description = "抢购结束时间")
    private Date endTime;
}
