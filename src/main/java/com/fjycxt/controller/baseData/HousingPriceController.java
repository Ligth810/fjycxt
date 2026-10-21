package com.fjycxt.controller.baseData;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.common.file.FileUtils;
import com.fjycxt.common.file.ServletUtils;
import com.fjycxt.common.mybatisplus.page.PageDto;
import com.fjycxt.common.utils.StringUtils;
import com.fjycxt.mapper.HousingPriceMapper;
import com.fjycxt.pojo.Dto.housingPrice.*;
import com.fjycxt.common.domain.Result;
import com.fjycxt.pojo.Vo.housingPrice.*;
import com.fjycxt.service.HousingPriceService;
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
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Validated
@RestController
@RequestMapping("/fj")
@Tag(name = "房价管理")
public class HousingPriceController {

    @Autowired
    private HousingPriceMapper housingPriceMapper;

    @Autowired
    private HousingPriceService housingPriceService;

    @PostMapping("/addFj")
    @Operation(summary = "添加房价数据")
    public Result<String> addFj(@Valid @RequestBody AddFjDto dto) {
        return housingPriceService.addFj(dto);
    }

    @PostMapping("/deleteFj")
    @Operation(summary = "删除房价数据")
    @Parameters({
            @Parameter(name = "id", description = "房价数据id"),
    })
    public Result<String> deleteFj(@Valid @NotBlank(message = "id不能为空") String id) {
        return housingPriceService.deleteFj(id);
    }

    @PostMapping("/cdDeleteFj")
    @Operation(summary = "彻底删除房价数据")
    @Parameters({
            @Parameter(name = "id", description = "房价数据id"),
    })
    public Result<String> cdDeleteFj(@Valid @NotBlank(message = "id不能为空") String id) {
        return housingPriceService.cdDeleteFj(id);
    }

    @PostMapping("/recoverFj")
    @Operation(summary = "恢复房价数据")
    @Parameters({
            @Parameter(name = "id", description = "房价数据id"),
    })
    public Result<String> recoverFj(@Valid @NotBlank(message = "id不能为空") String id) {
        return housingPriceService.recoverFj(id);
    }

    @PostMapping("/deleteFjByIds")
    @Operation(summary = "批量删除房价数据")
    public Result<String> deleteFjByIds(@RequestBody @NotEmpty(message = "房价数据id不能为空") List<String> ids) {
        return housingPriceService.deleteFjByIds(ids);
    }

    @PostMapping("/cdDeleteFjByIds")
    @Operation(summary = "批量彻底删除房价数据")
    public Result<String> cdDeleteFjByIds(@RequestBody @NotEmpty(message = "房价数据id不能为空") List<String> ids) {
        return housingPriceService.cdDeleteFjByIds(ids);
    }

    @PostMapping("/recoverFjByIds")
    @Operation(summary = "批量恢复房价数据")
    public Result<String> recoverFjByIds(@RequestBody @NotEmpty(message = "房价数据id不能为空") List<String> ids) {
        return housingPriceService.recoverFjByIds(ids);
    }

    @PostMapping("/updateFj")
    @Operation(summary = "修改房价数据")
    public Result<String> updateFj(@Valid @RequestBody UpdateFjDto dto) {
        return housingPriceService.updateFj(dto);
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
    public Result<Page<GetFjxqByIdVo>> getFjPageList(@Valid @RequestBody GetFjPageListDto dto) {
        PageDto pageDto=new PageDto();
        BeanUtils.copyProperties(dto,pageDto);
        return Result.success(housingPriceService.getFjPageList(pageDto, dto));
    }

    @PostMapping("/getFjRecyclePageList")
    @Operation(summary = "获取回收站房价数据列表")
    public Result<Page<GetFjxqByIdVo>> getFjRecyclePageList(@Valid @RequestBody GetFjPageListDto dto) {
        PageDto pageDto=new PageDto();
        BeanUtils.copyProperties(dto,pageDto);
        return Result.success(housingPriceService.getFjRecyclePageList(pageDto, dto));
    }

    @GetMapping("/getFj")
    @Operation(summary = "获取房价数据详情")
    @Parameters({
            @Parameter(name = "id", description = "房价数据id"),
    })
    public Result<GetFjxqByIdVo> getFj(@RequestParam @NotBlank(message = "id不能为空") String id) {
        GetFjxqByIdVo getFjxqByIdVo = housingPriceMapper.getFjxqById(id);
        return Result.success(getFjxqByIdVo);
    }

    @GetMapping("/getDataTotal")
    @Operation(summary = "获取房价数据总数(首页)")
    public Result<Integer> getDataTotal() {
        return Result.success(housingPriceMapper.getDataTotal());
    }

    @PostMapping("/getMostHeightFjArea")
    @Operation(summary = "获取房价最高的地区")
    @Parameters({
            @Parameter(name = "year", description = "年",required = true),
            @Parameter(name = "month", description = "月",required = true),
    })
    public Result<List<GetMostHeightFjAreaVo>> getMostHeightFjArea(String year, String month) {
        List<GetMostHeightFjAreaVo> list = housingPriceService.getMostHeightFjArea(year, month);
        return Result.success(list);
    }

    @PostMapping("/getMostChangeRateArea")
    @Operation(summary = "获取涨幅最高的地区")
    @Parameters({
            @Parameter(name = "year", description = "年",required = true),
            @Parameter(name = "month", description = "月",required = true),
    })
    public Result<List<GetMostChangeRateAreaVo>> getMostChangeRateFjArea(String year, String month) {
        List<GetMostChangeRateAreaVo> list = housingPriceMapper.getMostChangeRateFjArea(year, month);
        return Result.success(list);
    }

    @PostMapping("/getLowChangeRateTown")
    @Operation(summary = "获取跌幅最高的地区")
    @Parameters({
            @Parameter(name = "year", description = "年",required = true),
            @Parameter(name = "month", description = "月",required = true),
    })
    public Result<List<GetLowChangeRateAreaVo>> getLowChangeRateTown(String year, String month) {
        List<GetLowChangeRateAreaVo> list = housingPriceMapper.getLowChangeRateFjArea(year, month);
        return Result.success(list);
    }

    @PostMapping("/getAllYears")
    @Operation(summary = "获取所有年份")
    public Result<List<Integer>> getAllYears() {
        return Result.success(housingPriceMapper.getAllYears());
    }

    @PostMapping("/getAllMonths")
    @Operation(summary = "获取所有月份")
    public Result<List<Integer>> getAllMonths() {
        return Result.success(housingPriceMapper.getAllMonths());
    }

    @PostMapping("/getYearSpan")
    @Operation(summary = "获取年份跨度")
    public Result<GetYearSpanVo> getYearSpan() {
        GetYearSpanVo vo = housingPriceMapper.getYearSpan();
        return Result.success(vo);
    }

    @PostMapping("/batchSaveCrawlerData")
    @Operation(summary = "批量保存", description = "批量保存房价数据")
    public Result<String> batchSaveCrawlerData(@Valid @RequestBody List<CrawlerDataDto> dtoList) {
        return housingPriceService.batchSaveCrawlerData(dtoList);
    }

    @PostMapping("/getJgqjzb")
    @Operation(summary = "获取价格区间占比")
    public Result<List<GetJgqjzbVo>> getJgqjzb(@Validated @RequestBody GetJgqjzbDto dto) {
        List<GetJgqjzbVo> list = housingPriceService.getJgqjzb(dto);
        return Result.success(list);
    }

    @PostMapping("/getFjdb")
    @Operation(summary = "获取某一月房价Vo")
    public Result<GetFjdbVo> getFjdb(@Validated @RequestBody GetFjdbDto dto) {
        GetFjdbVo vo = housingPriceMapper.getFjdb(dto);
        return Result.success(vo);
    }

    @PostMapping("/exportFjList")
    @Operation(summary = "导出房价数据")
    public void exportFjList(@Valid @RequestBody GetFjPageListDto dto) {
        Page<GetFjxqByIdVo> page = housingPriceService.getFjPageList(null, dto);
        List<GetFjxqByIdVo> data = page.getRecords();
        try {
            final HttpServletResponse response = ServletUtils.getResponse();
            // 过滤掉为“全部”的行政区划，拼接文件名前缀
            String areaPrefix = Stream.of(dto.getProvince(), dto.getCity(), dto.getCounty(), dto.getTown())
                    .filter(Objects::nonNull)
                    .filter(s -> !"全部".equals(s))
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.joining("-"));
            String timePart = "";
            if (dto.getStartTime() != null || dto.getEndTime() != null) {
                timePart = StringUtils.defaultString(dto.getStartTime()) + "至" + StringUtils.defaultString(dto.getEndTime());
            }
            String fileName = areaPrefix + timePart + "房价数据" + DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN) + ".csv";
            FileUtils.setAttachmentResponseHeader(response, fileName);
            EasyExcel.write(response.getOutputStream(), GetFjxqByIdVo.class)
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
        return housingPriceService.getLocation();
    }

    @GetMapping("/getLastYearMonth")
    @Operation(summary = "获取最新年月")
    public Result<GetLatestYearMonthVo> getLastYearMonth() {
        return Result.success(housingPriceMapper.getLastYearMonth());
    }
}