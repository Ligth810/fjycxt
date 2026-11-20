package com.fjycxt.api.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@TableName("event_log")
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "系统日志表")
public class LogDo {

    @Schema(description = "日志id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "操作用户id")
    private Long userId;

    @Schema(description = "操作用户名")
    private String username;

    @Schema(description = "操作用户类型代码")
    private Long userTypeDm;

    @Schema(description = "操作用户类型名称")
    private String userTypeName;

    @Schema(description = "操作时间")
    private Date time;

    @Schema(description = "操作内容")
    private String event;

    @Schema(description = "日志类型")
    private String type;

    @Schema(description = "级别")
    private String rate;
}
