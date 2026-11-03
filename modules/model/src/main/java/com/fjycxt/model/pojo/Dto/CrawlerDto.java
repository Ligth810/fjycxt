package com.fjycxt.model.pojo.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "爬虫参数")
public class CrawlerDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "省")
    @NotBlank(message = "省不能为空")
    private String province;

    @Schema(description = "市")
    @NotBlank(message = "市不能为空")
    private String city;

    @Schema(description = "县")
    @NotBlank(message = "县不能为空")
    private String county;

    @Schema(description = "区域")
    @NotBlank(message = "区域不能为空")
    private String town;

    @Schema(description = "url")
    @NotBlank(message = "url不能为空")
    private String url;

    @Schema(description = "开始年份")
    @NotNull(message = "开始年份不能为空")
    @Min(value = 2010, message = "结束年份不能小于2010")
    @Max(value = 2026, message = "结束年份不能大于2026")
    private Integer start_year;

    @Schema(description = "开始月份")
    @NotNull(message = "开始月份不能为空")
    @Min(value = 1, message = "开始月份不能小于1")
    @Max(value = 12, message = "开始月份不能大于12")
    private Integer start_month;

    @Schema(description = "结束年份")
    @NotNull(message = "结束年份不能为空")
    @Min(value = 2010, message = "结束年份不能小于2010")
    @Max(value = 2026, message = "结束年份不能大于2026")
    private Integer end_year;

    @Schema(description = "结束月份")
    @NotNull(message = "结束月份不能为空")
    @Min(value = 1, message = "结束月份不能小于1")
    @Max(value = 12, message = "结束月份不能大于12")
    private Integer end_month;
}
