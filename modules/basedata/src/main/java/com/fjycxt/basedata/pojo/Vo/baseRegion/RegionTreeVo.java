package com.fjycxt.basedata.pojo.Vo.baseRegion;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "区域树节点")
public class RegionTreeVo {

    @Schema(description = "显示名称")
    private String name;

    @Schema(description = "值")
    private String value;

    @Schema(description = "子节点")
    private List<RegionTreeVo> children = new ArrayList<>();

    public RegionTreeVo() {
    }

    public RegionTreeVo(String name) {
        this.name = name;
        this.value = name;
    }
}