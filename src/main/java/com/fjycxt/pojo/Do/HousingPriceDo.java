package com.fjycxt.pojo.Do;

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
    private String id;
    @Schema(description = "省")
    private String province;
    @Schema(description = "市")
    private String city;
    @Schema(description = "县")
    private String county;
    @Schema(description = "乡")
    private String town;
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
