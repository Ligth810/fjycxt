package com.fjycxt.basedata.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@TableName("base_region")
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "区域表")
public class BaseRegionDo {

    @Schema(description = "主键id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "省")
    private String province;

    @Schema(description = "市")
    private String city;

    @Schema(description = "县")
    private String county;

    @Schema(description = "乡")
    private String town;

    @Schema(description = "url")
    private String url;

    @Schema(description = "是否删除")
    private Long deleted;
}
