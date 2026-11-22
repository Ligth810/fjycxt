package com.fjycxt.basedata.controller;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.basedata.mapper.PredictCountMapper;
import com.fjycxt.basedata.pojo.vo.baseRegion.MostPopularAreaVO;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.common.file.FileUtils;
import com.fjycxt.common.core.utils.ServletUtils;
import com.fjycxt.common.mybatisplus.page.PageDto;
import com.fjycxt.basedata.mapper.BaseRegionMapper;
import com.fjycxt.basedata.pojo.dto.baseRegion.*;
import com.fjycxt.basedata.pojo.vo.baseRegion.*;
import com.fjycxt.basedata.service.BaseRegionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.List;

@Validated
@RestController
@RequestMapping("/baseRegion")
@Tag(name = "区域接口", description = "区域相关接口")
public class BaseRegionController {

    @Autowired
    private PredictCountMapper predictCountMapper;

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

    @PostMapping("/getRecycleDropdownData")
    @Operation(summary = "获取回收站地区下拉")
    @Parameters({
            @Parameter(name = "province", description = "省"),
            @Parameter(name = "city", description = "市"),
            @Parameter(name = "county", description = "县"),
    })
    public Result<List<String>> getRecycleDropdownData(@RequestParam(required = false) String province,
                                                @RequestParam(required = false) String city,
                                                @RequestParam(required = false) String county) {
        return Result.success(baseRegionService.getRecycleDropdownData(province, city, county));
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

    @PostMapping("/getRegionPageList")
    @Operation(summary = "获取区域列表")
    public Result<Page<GetRegionPageVo>> getRegionPageList(@Valid @RequestBody GetRegionPageDto dto) {
        PageDto pageDto=new PageDto();
        BeanUtils.copyProperties(dto,pageDto);
        return Result.success(baseRegionService.getRegionPageList(pageDto, dto));
    }

    @PostMapping("/getRecycleRegionPageList")
    @Operation(summary = "获取回收站区域列表")
    public Result<Page<GetRecycleRegionPageVo>> getRecycleRegionPageList(@Valid @RequestBody GetRecycleRegionPageDto dto) {
        PageDto pageDto=new PageDto();
        BeanUtils.copyProperties(dto,pageDto);
        return Result.success(baseRegionMapper.getRecycleRegionPageList(new Page<>(pageDto.getPageNum(), pageDto.getPageSize()), dto));
    }

    @PostMapping("/exportRegionList")
    @Operation(summary = "导出区域列表")
    public void exportRegionList(@Valid @RequestBody GetRegionPageDto dto) {
        Page<GetRegionPageVo> page = baseRegionService.getRegionPageList(null, dto);
        List<GetRegionPageVo> data = page.getRecords();
        try {
            final HttpServletResponse response = ServletUtils.getResponse();
            FileUtils.setAttachmentResponseHeader(response, dto.getProvince() + "-" + dto.getCity() + "-" + dto.getCounty() + "-" + dto.getTown() + "区域列表" + DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN) + ".csv");
            EasyExcel.write(response.getOutputStream(), GetRegionPageVo.class)
                    .excelType(ExcelTypeEnum.CSV)
                    //一定要设置true，否则写入结束时不会自动关闭文件流
                    .autoCloseStream(true)
                    .sheet("Sheet1")
                    .doWrite(data);
        }catch (Exception e){
            e.printStackTrace();
            Result.error("导出失败",e.getMessage());
        }
    }

    @PostMapping("/addRegion")
    @Operation(summary = "添加区域")
    public Result<String> addRegion(@Valid @RequestBody AddRegionDto dto) {
        return baseRegionService.addRegion(dto);
    }

    @PostMapping("/getRegionById")
    @Operation(summary = "根据id获取区域详情")
    @Parameters({
            @Parameter(name = "id", description = "id",required = true),
    })
    public Result<GetRegionByIdVo> getRegionById(@Valid @NotBlank(message = "id不能为空") String id) {
        GetRegionByIdVo vo = new GetRegionByIdVo();
        BeanUtils.copyProperties(baseRegionMapper.selectById(id), vo);
        return Result.success(vo);
    }

    @PostMapping("/updateRegionById")
    @Operation(summary = "根据id修改区域")
    public Result<String> updateRegionById(@Valid @RequestBody UpdateRegionByIdDto dto) {
        return baseRegionService.updateRegionById(dto);
    }

    @PostMapping("/deleteRegionById")
    @Operation(summary = "根据id删除区域")
    @Parameters({
            @Parameter(name = "id", description = "id",required = true),
    })
    public Result<String> deleteRegionById(@Valid @NotBlank(message = "id不能为空") String id) {
        return baseRegionService.deleteRegionById(id);
    }

    @PostMapping("/recoverRegionById")
    @Operation(summary = "根据id恢复区域")
    @Parameters({
            @Parameter(name = "id", description = "id",required = true),
    })
    public Result<String> recoverRegionById(@Valid @NotBlank(message = "id不能为空") String id) {
        return baseRegionService.recoverRegionById(id);
    }

    @PostMapping("/cddeleteRegionById")
    @Operation(summary = "根据id永久删除区域")
    @Parameters({
            @Parameter(name = "id", description = "id",required = true),
    })
    public Result<String> cddeleteRegionById(@Valid @NotBlank(message = "id不能为空") String id) {
        return baseRegionService.cddeleteRegionById(id);
    }

    @PostMapping("/deleteRegionByIds")
    @Operation(summary = "根据id批量删除区域")
    public Result<String> deleteRegionByIds(@RequestBody @NotEmpty(message = "区域id不能为空") List<String> ids) {
        return baseRegionService.deleteRegionByIds(ids);
    }

    @PostMapping("/recoverRegionByIds")
    @Operation(summary = "根据id批量恢复区域")
    public Result<String> recoverRegionByIds(@RequestBody @NotEmpty(message = "区域id不能为空") List<String> ids) {
        return baseRegionService.recoverRegionByIds(ids);
    }

    @PostMapping("/cddeleteRegionByIds")
    @Operation(summary = "根据id批量永久删除区域")
    public Result<String> cddeleteRegionByIds(@RequestBody @NotEmpty(message = "区域id不能为空") List<String> ids) {
        return baseRegionService.cddeleteRegionByIds(ids);
    }

    @GetMapping("/tree")
    @Operation(summary = "获取区域树")
    public Result<List<RegionTreeVo>> tree() {
        return baseRegionService.buildRegionTree();
    }

    @PostMapping("/getRegionInfo")
    @Operation(summary = "获取区域数据信息")
    public Result<GetRegionInfoVo> getRegionInfo(@Valid @RequestBody GetRegionInfoDto dto) {
        return baseRegionService.getRegionInfo(dto);
    }

    @PostMapping("/getMostPopularArea")
    @Operation(summary = "获取最受欢迎的地区")
    public Result<List<MostPopularAreaVO>> getMostPopularArea() {
        List<MostPopularAreaVO> list = predictCountMapper.getMostPopularArea();
        return Result.success(list);
    }

    @PostMapping("/getPredictCount")
    @Operation(summary = "获取预测次数")
    public Result<Integer> getPredictCount() {
        Integer count = predictCountMapper.getPredictCount();
        return Result.success(count);
    }
}
