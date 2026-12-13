package com.fjycxt.prize.pojo.dto;

import com.fjycxt.common.mybatisplus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "查询用户积分分页Dto")
public class GetUserPointsPageDto extends PageParam implements Serializable {

    @Schema(description = "查询关键词")
    private String keyword;
}
