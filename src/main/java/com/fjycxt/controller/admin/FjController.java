package com.fjycxt.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fjycxt.pojo.Do.FjDo;
import com.fjycxt.pojo.Dto.fj.AddFjDto;
import com.fjycxt.pojo.Dto.fj.GetFjPageListDto;
import com.fjycxt.pojo.Dto.fj.UpdateFjDto;
import com.fjycxt.pojo.Result;
import com.fjycxt.service.FjService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Validated
@RestController
@RequestMapping("/fj")
@Tag(name = "房价管理")
public class FjController {

    @Autowired
    private FjService fjService;

    @PostMapping("/addFj")
    @Operation(summary = "添加房价数据")
    public Result<String> addFj(@Valid @RequestBody AddFjDto dto) {
        return fjService.addFj(dto);
    }

    @PostMapping("/deleteFj")
    @Operation(summary = "删除房价数据")
    @Parameters({
            @Parameter(name = "id", description = "房价数据id"),
    })
    public Result<String> deleteFj(@Valid @NotBlank(message = "id不能为空") String id) {
        return fjService.deleteFj(id);
    }

    @PostMapping("/updateFj")
    @Operation(summary = "修改房价数据")
    public Result<String> updateFj(@Valid @RequestBody UpdateFjDto dto) {
        return fjService.updateFj(dto);
    }

    @PostMapping("/getFjPageList")
    @Operation(summary = "获取房价数据列表")
    public IPage<FjDo> getFjPageList(@Valid @RequestBody GetFjPageListDto dto) {
        IPage<FjDo> page =fjService.getFjPageList(dto);
        return page;
    }

    @PostMapping("/getDropdownData")
    @Operation(summary = "获取地区下拉")
    @Parameters({
            @Parameter(name = "province", description = "省"),
            @Parameter(name = "city", description = "市"),
            @Parameter(name = "county", description = "县"),
    })
    public List<String> getDropdownData(@RequestParam(required = false) String province,
                                        @RequestParam(required = false) String city,
                                        @RequestParam(required = false) String county) {
        return fjService.getDropdownData(province, city, county);
    }

    @GetMapping("/getFj")
    @Operation(summary = "获取房价数据详情")
    @Parameters({
            @Parameter(name = "id", description = "房价数据id"),
    })
    public FjDo getFj(@RequestParam @NotBlank(message = "id不能为空") String id) {
        return fjService.getFjDetail(id);
    }
}
