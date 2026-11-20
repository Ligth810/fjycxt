package com.fjycxt.basedata.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@TableName("housing_price")
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "房价表")
public class HousingPriceDo {

    @Schema(description = "id")
    @TableId(type = IdType.AUTO)
    private Long id;
    @Schema(description = "区域ID")
    private Long regionId;
    @Schema(description = "年份")
    private Integer year;
    @Schema(description = "月份")
    private Integer month;
    @Schema(description = "价格")
    private Integer price;
    @Schema(description = "涨幅")
    private Double changeRate ;
    @Schema(description = "是否删除")
    private Long deleted;
}
