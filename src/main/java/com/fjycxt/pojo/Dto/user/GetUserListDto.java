package com.fjycxt.pojo.Dto.user;

import com.fjycxt.common.mybatisplus.page.PageDto;
import com.fjycxt.common.mybatisplus.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;

@Data
@Schema(description = "获取用户列表dto")
public class GetUserListDto extends PageParam implements Serializable {

    private static final long serialVersionUID = -1L;

    @Schema(description = "性别")
    private Long sex;

    @Schema(description = "关键字")
    private String keyword;
}
