package com.fjycxt.prize.pojo.dto;

import com.fjycxt.common.mybatisplus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "管理端兑换订单分页查询DTO")
public class GetAdminOrderPageDto extends PageParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单状态: 0-待发放, 1-已取消, 2-已发放")
    private Long status;

    @Schema(description = "开始时间")
    private String startTime;

    @Schema(description = "结束时间")
    private String endTime;
}
