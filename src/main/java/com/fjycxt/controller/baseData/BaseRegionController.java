package com.fjycxt.controller.baseData;

import com.fjycxt.common.domain.Result;
import com.fjycxt.mapper.BaseRegionMapper;
import com.fjycxt.pojo.Dto.baseRegion.GetUrlDto;
import com.fjycxt.pojo.Vo.baseRegion.GetUrlVo;
import com.fjycxt.service.BaseRegionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Validated
@RestController
@RequestMapping("/baseRegion")
@Tag(name = "区域接口", description = "区域相关接口")
public class BaseRegionController {

    @Autowired
    private BaseRegionMapper baseRegionMapper;

    @Autowired
    private BaseRegionService baseRegionService;

    @PostMapping("/getUrl")
    @Operation(summary = "获取url")
    public Result<GetUrlVo> getUrl(@Valid @RequestBody GetUrlDto dto) {
        return Result.success(baseRegionMapper.getUrl(dto));
    }

    @PostMapping("/getDropdownData")
    @Operation(summary = "获取地区下拉")
    @Parameters({
            @Parameter(name = "province", description = "省"),
            @Parameter(name = "city", description = "市"),
            @Parameter(name = "county", description = "县"),
    })
    public Result<List<String>> getDropdownData(@RequestParam(required = false) String province,
                                                @RequestParam(required = false) String city,
                                                @RequestParam(required = false) String county) {
        return Result.success(baseRegionService.getDropdownData(province, city, county));
    }

    @GetMapping("/getProvinceTotal")
    @Operation(summary = "获取省数量(首页)")
    public Result<Object[]> getProvinceTotal() {
        Integer total = baseRegionMapper.getProvinceTotal();
        Object[] result = {total, "provinces"};
        return Result.success(result);
    }

    @GetMapping("/getCityTotal")
    @Operation(summary = "获取市数量(首页)")
    @Parameters({
            @Parameter(name = "province", description = "省",required = false),
    })
    public Result<Object[]> getCityTotal(String province) {
        Integer total = baseRegionMapper.getCityTotal(province);
        Object[] result = {total, "cities"};
        return Result.success(result);
    }

    @GetMapping("/getCountyTotal")
    @Operation(summary = "获取县数量(首页)")
    @Parameters({
            @Parameter(name = "province", description = "省",required = false),
            @Parameter(name = "city", description = "市",required = false),
    })
    public Result<Object[]> getCountyTotal(String province, String city) {
        Integer total = baseRegionMapper.getCountyTotal(province, city);
        Object[] result = {total, "counties"};
        return Result.success(result);
    }

    @GetMapping("/getTownTotal")
    @Operation(summary = "获取镇数量(首页)")
    @Parameters({
            @Parameter(name = "province", description = "省",required = false),
            @Parameter(name = "city", description = "市",required = false),
            @Parameter(name = "county", description = "县",required = false),
    })
    public Result<Object[]> getTownTotal(String province, String city, String county) {
        Integer total = baseRegionMapper.getTownTotal(province, city, county);
        Object[] result = {total, "towns"};
        return Result.success(result);
    }

    @GetMapping("/getAllProvinces")
    @Operation(summary = "获取所有省(首页)")
    public Result<List<String>> getAllProvinces() {
        return Result.success(baseRegionMapper.getAllProvinces());
    }

    @GetMapping("/getAllCities")
    @Operation(summary = "获取所有市(首页)")
    @Parameters({
            @Parameter(name = "province", description = "省",required = false),
    })
    public Result<List<String>> getAllCities(String province) {
        return Result.success(baseRegionMapper.getAllCities(province));
    }

    @GetMapping("/getAllCounties")
    @Operation(summary = "获取所有县(首页)")
    @Parameters({
            @Parameter(name = "province", description = "省",required = false),
            @Parameter(name = "city", description = "市",required = false),
    })
    public Result<List<String>> getAllCounties(String province, String city) {
        return Result.success(baseRegionMapper.getAllCounties(province, city));
    }

    @GetMapping("/getAllTowns")
    @Operation(summary = "获取所有镇(首页)")
    @Parameters({
            @Parameter(name = "province", description = "省",required = false),
            @Parameter(name = "city", description = "市",required = false),
            @Parameter(name = "county", description = "县",required = false),
    })
    public Result<List<String>> getAllTowns(String province, String city, String county) {
        return Result.success(baseRegionMapper.getAllTowns(province, city, county));
    }
}
