package com.fjycxt.common.mybatisplus.page;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description="分页查询参数类")
public class PageDto implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "当前页码",required = true,type = "integer")
    private int pageNum;

    @Schema(description = "每页显示记录数",required = true,type = "integer")
    private int pageSize;
}
