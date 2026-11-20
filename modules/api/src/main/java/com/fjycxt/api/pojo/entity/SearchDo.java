package com.fjycxt.api.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@TableName("search")
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "搜索词表")
public class SearchDo {

    @Schema(description = "搜索词id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "搜索词用户id")
    private Long userId;

    @Schema(description = "搜索词")
    private String keyword;

    @Schema(description = "搜索菜单")
    private String menu;
}
