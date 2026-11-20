package com.fjycxt.api.pojo.vo.log;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取日志列表vo")
public class GetLogPageListVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "时间")
    private String time;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "用户类型名称")
    private String userTypeName;

    @Schema(description = "事件")
    private String event;
}
