package com.fjycxt.prize.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "points_log" )
@Schema(description = "积分获取明细")
public class PointsLogDo implements Serializable {

    private static final long serialVersionUID = -69093486562679704L;
    
    /**
     * 主键id
     */
    @Schema(description = "主键id",name="id",implementation = Long.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 用户id
     */
    @Schema(description = "用户id",name="userId",implementation = Long.class)
    private Long userId;
    /**
     * 地区名称
     */
    @Schema(description = "地区名称",name="predictRegion",implementation = String.class)
    private String predictRegion;
    /**
     * 获得积分数
     */
    @Schema(description = "获得积分数",name="points",implementation = Integer.class)
    private Integer points;
    /**
     * 预测时间
     */
    @Schema(description = "预测时间",name="predictTime",implementation = Date.class)
    private Date predictTime;
}
