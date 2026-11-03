package com.fjycxt.basedata.pojo.Vo.housingPrice;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "腾讯定位返回参数(统一格式)")
public class TencentDWFWVo {

    @Schema(description = "IP地址")
    private String ip;

    @Schema(description = "纬度")
    private Double lat;

    @Schema(description = "经度")
    private Double lng;

    @Schema(description = "国家")
    private String nation;

    @Schema(description = "国家代码")
    @JsonProperty("nation_code")
    private Integer nationCode;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区县")
    private String district;

    @Schema(description = "邮编")
    private Integer  adcode;
}