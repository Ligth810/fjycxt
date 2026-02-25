package com.fjycxt.pojo.Dto.log;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取日志数据dto")
public class GetLogPageListDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "类型")
    private String type;

    @Schema(description = "关键字")
    private String keyword;

    @Schema(description = "页码")
    private Integer pageNum;

    @Schema(description = "每页大小")
    private Integer pageSize;
}
