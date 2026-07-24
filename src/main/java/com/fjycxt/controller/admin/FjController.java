package com.fjycxt.controller.admin;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.common.file.FileUtils;
import com.fjycxt.common.file.ServletUtils;
import com.fjycxt.common.mybatisplus.page.PageDto;
import com.fjycxt.common.mybatisplus.page.PageParam;
import com.fjycxt.common.utils.BeanCopyUtils;
import com.fjycxt.mapper.FjMapper;
import com.fjycxt.pojo.Do.FjDo;
import com.fjycxt.pojo.Dto.fj.*;
import com.fjycxt.common.domain.Result;
import com.fjycxt.pojo.Vo.fj.*;
import com.fjycxt.service.FjService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.List;

@Validated
@RestController
@RequestMapping("/fj")
@Tag(name = "房价管理")
public class FjController {

    @Autowired
    private FjMapper fjMapper;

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

    @PostMapping("/CdDeleteFj")
    @Operation(summary = "彻底删除房价数据")
    @Parameters({
            @Parameter(name = "id", description = "房价数据id"),
    })
    public Result<String> CdDeleteFj(@Valid @NotBlank(message = "id不能为空") String id) {
        return fjService.CdDeleteFj(id);
    }

    @PostMapping("/recoverFj")
    @Operation(summary = "恢复房价数据")
    @Parameters({
            @Parameter(name = "id", description = "房价数据id"),
    })
    public Result<String> recoverFj(@Valid @NotBlank(message = "id不能为空") String id) {
        return fjService.recoverFj(id);
    }

    @PostMapping("/updateFj")
    @Operation(summary = "修改房价数据")
    public Result<String> updateFj(@Valid @RequestBody UpdateFjDto dto) {
        return fjService.updateFj(dto);
    }

//    @PostMapping("/getFjPageList")
//    @Operation(summary = "获取房价数据列表")
//    public Result<Page<FjDo>> getFjPageList(@Valid @RequestBody GetFjPageListDto dto) {
//        PageParam pageParam = BeanCopyUtils.copy(dto, new PageParam());
//        Page<FjDo> page = fjService.getFjPageList(pageParam, dto);
//        return Result.success(page);
//    }

    @PostMapping("/getFjPageList")
    @Operation(summary = "获取房价数据列表")
    public Result<Page<FjDo>> getFjPageList(@Valid @RequestBody GetFjPageListDto dto) {
        PageDto pageDto=new PageDto();
        BeanUtils.copyProperties(dto,pageDto);
        return Result.success(fjService.getFjPageList(pageDto, dto));
    }

    @PostMapping("/getFjRecyclePageList")
    @Operation(summary = "获取回收站房价数据列表")
    public Result<Page<FjDo>> getFjRecyclePageList(@Valid @RequestBody GetFjPageListDto dto) {
        return Result.success(fjMapper.getFjRecyclePageList(new Page<>(dto.getPageNum(), dto.getPageSize()), dto));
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
        return Result.success(fjService.getDropdownData(province, city, county));
    }

    @GetMapping("/getFj")
    @Operation(summary = "获取房价数据详情")
    @Parameters({
            @Parameter(name = "id", description = "房价数据id"),
    })
    public Result<FjDo> getFj(@RequestParam @NotBlank(message = "id不能为空") String id) {
        FjDo fjDo = fjMapper.selectById(id);
        return Result.success(fjDo);
    }

    @GetMapping("/getDataTotal")
    @Operation(summary = "获取房价数据总数(首页)")
    public Result<Integer> getDataTotal() {
        return Result.success(fjMapper.getDataTotal());
    }

    @GetMapping("/getProvinceTotal")
    @Operation(summary = "获取省数量(首页)")
    public Result<Object[]> getProvinceTotal() {
        Integer total = fjMapper.getProvinceTotal();
        Object[] result = {total, "provinces"};
        return Result.success(result);
    }

    @GetMapping("/getCityTotal")
    @Operation(summary = "获取市数量(首页)")
    @Parameters({
            @Parameter(name = "province", description = "省",required = false),
    })
    public Result<Object[]> getCityTotal(String province) {
        Integer total = fjMapper.getCityTotal(province);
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
        Integer total = fjMapper.getCountyTotal(province, city);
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
        Integer total = fjMapper.getTownTotal(province, city, county);
        Object[] result = {total, "towns"};
        return Result.success(result);
    }

    @GetMapping("/getAllProvinces")
    @Operation(summary = "获取所有省(首页)")
    public Result<List<String>> getAllProvinces() {
        return Result.success(fjMapper.getAllProvinces());
    }

    @GetMapping("/getAllCities")
    @Operation(summary = "获取所有市(首页)")
    @Parameters({
            @Parameter(name = "province", description = "省",required = false),
    })
    public Result<List<String>> getAllCities(String province) {
        return Result.success(fjMapper.getAllCities(province));
    }

    @GetMapping("/getAllCounties")
    @Operation(summary = "获取所有县(首页)")
    @Parameters({
            @Parameter(name = "province", description = "省",required = false),
            @Parameter(name = "city", description = "市",required = false),
    })
    public Result<List<String>> getAllCounties(String province, String city) {
        return Result.success(fjMapper.getAllCounties(province, city));
    }

    @GetMapping("/getAllTowns")
    @Operation(summary = "获取所有镇(首页)")
    @Parameters({
            @Parameter(name = "province", description = "省",required = false),
            @Parameter(name = "city", description = "市",required = false),
            @Parameter(name = "county", description = "县",required = false),
    })
    public Result<List<String>> getAllTowns(String province, String city, String county) {
        return Result.success(fjMapper.getAllTowns(province, city, county));
    }

    @PostMapping("/getMostHeightFjArea")
    @Operation(summary = "获取房价最高的地区")
    @Parameters({
            @Parameter(name = "year", description = "年",required = true),
            @Parameter(name = "month", description = "月",required = true),
    })
    public Result<List<GetMostHeightFjAreaVo>> getMostHeightFjArea(String year, String month) {
        List<GetMostHeightFjAreaVo> list = fjService.getMostHeightFjArea(year, month);
        return Result.success(list);
    }

    @PostMapping("/getMostChangeRateArea")
    @Operation(summary = "获取涨幅最高的地区")
    @Parameters({
            @Parameter(name = "year", description = "年",required = true),
            @Parameter(name = "month", description = "月",required = true),
    })
    public Result<List<GetMostChangeRateAreaVo>> getMostChangeRateFjArea(String year, String month) {
        List<GetMostChangeRateAreaVo> list = fjMapper.getMostChangeRateFjArea(year, month);
        return Result.success(list);
    }

    @PostMapping("/getLowChangeRateTown")
    @Operation(summary = "获取跌幅最高的地区")
    @Parameters({
            @Parameter(name = "year", description = "年",required = true),
            @Parameter(name = "month", description = "月",required = true),
    })
    public Result<List<GetLowChangeRateAreaVo>> getLowChangeRateTown(String year, String month) {
        List<GetLowChangeRateAreaVo> list = fjMapper.getLowChangeRateFjArea(year, month);
        return Result.success(list);
    }

    @PostMapping("/getAllYears")
    @Operation(summary = "获取所有年份")
    public Result<List<Integer>> getAllYears() {
        return Result.success(fjMapper.getAllYears());
    }

    @PostMapping("/getAllMonths")
    @Operation(summary = "获取所有月份")
    public Result<List<Integer>> getAllMonths() {
        return Result.success(fjMapper.getAllMonths());
    }

    @PostMapping("/getYearSpan")
    @Operation(summary = "获取年份跨度")
    public Result<GetYearSpanVo> getYearSpan() {
        GetYearSpanVo vo = fjMapper.getYearSpan();
        return Result.success(vo);
    }

    @PostMapping("/batchSaveCrawlerData")
    @Operation(summary = "批量保存", description = "批量保存房价数据")
    public Result<String> batchSaveCrawlerData(@Valid @RequestBody List<CrawlerDataDto> dtoList) {
        return fjService.batchSaveCrawlerData(dtoList);
    }

    @PostMapping("/getJgqjzb")
    @Operation(summary = "获取价格区间占比")
    public Result<List<GetJgqjzbVo>> getJgqjzb(@Validated @RequestBody GetJgqjzbDto dto) {
        List<GetJgqjzbVo> list = fjService.getJgqjzb(dto);
        return Result.success(list);
    }

    @PostMapping("/getFjdb")
    @Operation(summary = "获取某一月房价Vo")
    public Result<GetFjdbVo> getFjdb(@Validated @RequestBody GetFjdbDto dto) {
        GetFjdbVo vo = fjMapper.getFjdb(dto);
        return Result.success(vo);
    }

    @PostMapping("/exportFjList")
    @Operation(summary = "导出房价数据")
    public void exportFjList(@Valid @RequestBody GetFjPageListDto dto) {
        Page<FjDo> page = fjService.getFjPageList(null, dto);
        List<FjDo> data = page.getRecords();
        try {
            final HttpServletResponse response = ServletUtils.getResponse();
            if(dto.getStartTime()!=null||dto.getEndTime()!=null) {
                FileUtils.setAttachmentResponseHeader(response, dto.getProvince() + "-" + dto.getCity() + "-" + dto.getCounty() + "-" + dto.getTown() + dto.getStartTime() + "至" + dto.getEndTime() + "房价数据" + DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN) + ".csv");
            }else{
                FileUtils.setAttachmentResponseHeader(response, dto.getProvince() + "-" + dto.getCity() + "-" + dto.getCounty() + "-" + dto.getTown() + "房价数据" + DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN) + ".csv");
            }
            EasyExcel.write(response.getOutputStream(),FjDo.class)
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

    @GetMapping("/ipdw")
    @Operation(summary = "获取用户IP地址(统一格式)")
    public Result<TencentDWFWVo> getIpLocationFW() {
        return fjService.getLocation();
    }
}