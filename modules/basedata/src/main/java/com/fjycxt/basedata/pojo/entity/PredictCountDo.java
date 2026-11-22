package com.fjycxt.basedata.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "predict_count" )
@Schema(description = "预测次数统计表")
public class PredictCountDo implements Serializable {

    private static final long serialVersionUID = 469881721240283059L;
    
    /**
     * 主键id
     */
    @Schema(description = "主键id",name="id",implementation = Long.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 地区名称
     */
    @Schema(description = "地区名称",name="regionStr",implementation = String.class)
    private String regionStr;
    /**
     * 预测次数
     */
    @Schema(description = "预测次数",name="count",implementation = Integer.class)
    private Integer count;
}
