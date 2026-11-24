package com.fjycxt.prize.pojo.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@Schema(description = "积分获取明细Vo")
public class PointsLogVo implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
     * 地区名称
     */
    @Schema(description = "地区名称")
    private String predictRegion;
    /**
     * 获得积分数
     */
    @Schema(description = "获得积分数")
    private Integer points;
    /**
     * 预测时间
     */
    @Schema(description = "预测时间")
    private Date predictTime;
}
