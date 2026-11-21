package com.fjycxt.prize.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

@Data
@Schema(description = "添加商品DTO")
public class AddPrizeDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "商品描述")
    private String description;

    @Schema(description = "封面图")
    private String coverImg;

    @Schema(description = "商品价格")
    private Double price;

    @Schema(description = "每人限购数量")
    private Integer personLimit;

    @Schema(description = "商品库存")
    private Integer stock;

    @Schema(description = "发布类型(1:立即发布,2:计划发布)")
    private Long publishType;

    @Schema(description = "计划发布时间(立即发布=创建时间)")
    private Date publishTime;

    @Schema(description = "抢购结束时间")
    private Date endTime;
}
