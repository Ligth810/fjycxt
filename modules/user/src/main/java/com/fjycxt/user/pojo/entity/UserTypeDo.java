package com.fjycxt.user.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@TableName("user_type")
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户类型表")
public class UserTypeDo {

    @Schema(description = "用户类型id")
    private Long id;

    @Schema(description = "用户类型")
    private Long typeDm;

    @Schema(description = "用户类型名称")
    private String typeName;
}
