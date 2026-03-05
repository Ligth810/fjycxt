package com.fjycxt.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fjycxt.pojo.Do.FjDo;
import com.fjycxt.pojo.Dto.fj.AddFjDto;
import com.fjycxt.pojo.Dto.fj.GetFjPageListDto;
import com.fjycxt.pojo.Dto.fj.UpdateFjDto;
import com.fjycxt.pojo.Result;
import com.fjycxt.pojo.Vo.fj.getMostHeightFjAreaVo;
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

    @GetMapping("/getDataTotal")
    @Operation(summary = "获取房价数据总数(首页)")
    public Integer getDataTotal() {
        return fjService.getDataTotal();
    }

    @GetMapping("/getProvinceTotal")
    @Operation(summary = "获取省数量(首页)")
    public Integer getProvinceTotal() {
        return fjService.getProvinceTotal();
    }

    @GetMapping("/getCityTotal")
    @Operation(summary = "获取市数量(首页)")
    @Parameters({
            @Parameter(name = "province", description = "省",required = false),
    })
    public Integer getCityTotal(String province) {
        return fjService.getCityTotal(province);
    }

    @GetMapping("/getCountyTotal")
    @Operation(summary = "获取县数量(首页)")
    @Parameters({
            @Parameter(name = "province", description = "省",required = false),
            @Parameter(name = "city", description = "市",required = false),
    })
    public Integer getCountyTotal(String province, String city) {
        return fjService.getCountyTotal(province, city);
    }

    @GetMapping("/getTownTotal")
    @Operation(summary = "获取镇数量(首页)")
    @Parameters({
            @Parameter(name = "province", description = "省",required = false),
            @Parameter(name = "city", description = "市",required = false),
            @Parameter(name = "county", description = "县",required = false),
    })
    public Integer getTownTotal(String province, String city, String county) {
        return fjService.getTownTotal(province, city, county);
    }

    @GetMapping("/getAllProvinces")
    @Operation(summary = "获取所有省(首页)")
    public List<String> getAllProvinces() {
        return fjService.getAllProvinces();
    }

    @GetMapping("/getAllCities")
    @Operation(summary = "获取所有市(首页)")
    @Parameters({
            @Parameter(name = "province", description = "省",required = false),
    })
    public List<String> getAllCities(String province) {
        return fjService.getAllCities(province);
    }

    @GetMapping("/getAllCounties")
    @Operation(summary = "获取所有县(首页)")
    @Parameters({
            @Parameter(name = "province", description = "省",required = false),
            @Parameter(name = "city", description = "市",required = false),
    })
    public List<String> getAllCounties(String province, String city) {
        return fjService.getAllCounties(province, city);
    }

    @GetMapping("/getAllTowns")
    @Operation(summary = "获取所有镇(首页)")
    @Parameters({
            @Parameter(name = "province", description = "省",required = false),
            @Parameter(name = "city", description = "市",required = false),
            @Parameter(name = "county", description = "县",required = false),
    })
    public List<String> getAllTowns(String province, String city, String county) {
        return fjService.getAllTowns(province, city, county);
    }

    @PostMapping("/getMostHeightFjArea")
    @Operation(summary = "获取房价最高的地区")
    @Parameters({
            @Parameter(name = "year", description = "年",required = true),
            @Parameter(name = "month", description = "月",required = true),
    })
    public List<getMostHeightFjAreaVo> getMostHeightFjArea(String year, String month) {
        return fjService.getMostHeightFjArea(year, month);
    }

    @PostMapping("/getAllYears")
    @Operation(summary = "获取所有年份")
    public List<Integer> getAllYears() {
        return fjService.getAllYears();
    }

    @PostMapping("/getAllMonths")
    @Operation(summary = "获取所有月份")
    public List<Integer> getAllMonths() {
        return fjService.getAllMonths();
    }
}
