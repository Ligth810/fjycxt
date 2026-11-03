package com.fjycxt.basedata.pojo.Vo.housingPrice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取某一月房价Vo")
public class GetFjdbVo implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "房价")
    private Integer price;
}
