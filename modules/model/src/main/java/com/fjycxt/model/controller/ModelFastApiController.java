package com.fjycxt.model.controller;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.fjycxt.basedata.pojo.Vo.housingPrice.GetMonthsXlVo;
import com.fjycxt.common.file.FileUtils;
import com.fjycxt.common.core.utils.ServletUtils;
import com.fjycxt.model.pojo.Dto.CrawlerDto;
import com.fjycxt.model.pojo.Dto.ExportCrawlerDataDto;
import com.fjycxt.model.pojo.Dto.PredictDto;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.model.pojo.Dto.RealAndPredictDto;
import com.fjycxt.model.pojo.Vo.CrawlerVo;
import com.fjycxt.model.pojo.Vo.ModelDetailsVo;
import com.fjycxt.model.pojo.Vo.ModelMetricsVo;
import com.fjycxt.model.pojo.Vo.PredictVo;
import com.fjycxt.model.service.ModelFastApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Validated
@RestController
@RequestMapping("/predictFastApi")
@Tag(name = "房价预测FastApi", description = "房价预测接口FastApi")
public class ModelFastApiController {

    @Autowired
    private ModelFastApiService modelFastApiService;

    @PostMapping("/predictFastApi")
    @Operation(summary = "房价预测FastApi", description = "根据地区信息预测未来房价")
    public Result<List<PredictVo>> predict(@Valid @RequestBody PredictDto predictDto) {
        List<PredictVo> result = modelFastApiService.predict(predictDto);
        return Result.success(result);
    }

    @PostMapping("/getMonthsXl")
    @Operation(summary = "获取预测期限下拉框", description = "获取预测期限下拉框")
    public Result<List<GetMonthsXlVo>> getMonthsXl() {
        List<GetMonthsXlVo> result = modelFastApiService.getMonthsXl();
        return Result.success(result);
    }

    @PostMapping("/crawler")
    @Operation(summary = "爬虫", description = "爬虫")
    public Result<List<CrawlerVo>> crawler(@Valid @RequestBody CrawlerDto dto) {
        List<CrawlerVo> result = modelFastApiService.crawler(dto);
        return Result.success(result);
    }

    @PostMapping("/exportCrawlerData")
    @Operation(summary = "导出爬虫数据")
    public void exportCrawler(@RequestBody List<ExportCrawlerDataDto> data) {
        try {
            final HttpServletResponse response = ServletUtils.getResponse();
            // 如果列表为空，直接返回
            if (data == null || data.isEmpty()) {
                Result.error("导出失败", "没有可导出的数据");
                return;
            }
            // 用第一条数据的地区 + 年份月份拼文件名，也可按需调整
            ExportCrawlerDataDto first = data.get(0);
            // 过滤掉为“全部”的行政区划，拼接文件名前缀
            String areaPrefix = Stream.of(first.getProvince(), first.getCity(), first.getCounty(), first.getTown())
                    .filter(Objects::nonNull)
                    .filter(s -> !"全部".equals(s))
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.joining("-"));
            String fileName = areaPrefix
                    + first.getYear() + "-" + first.getMonth()
                    + "至"
                    + data.get(data.size() - 1).getYear() + "-" + data.get(data.size() - 1).getMonth()
                    + "爬虫数据"
                    + DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)
                    + ".csv";
            FileUtils.setAttachmentResponseHeader(response, fileName);
            EasyExcel.write(response.getOutputStream(), ExportCrawlerDataDto.class)
                    .excelType(ExcelTypeEnum.CSV)
                    .autoCloseStream(true)
                    .sheet("Sheet1")
                    .doWrite(data);
        } catch (Exception e) {
            e.printStackTrace();
            Result.error("导出失败", e.getMessage());
        }
    }

    @PostMapping("/getModelMetrics")
    @Operation(summary = "获取模型指标", description = "获取模型指标")
    public Result<ModelMetricsVo> getModelMetrics(@Valid @RequestBody RealAndPredictDto dto) {
        ModelMetricsVo result = modelFastApiService.getModelMetrics(dto);
        return Result.success(result);
    }

    @PostMapping("/getModelDetails")
    @Operation(summary = "获取模型预测明细", description = "获取模型预测明细")
    public Result<List<ModelDetailsVo>> getModelDetails(@Valid @RequestBody RealAndPredictDto dto) {
        List<ModelDetailsVo> result = modelFastApiService.getModelDetails(dto);
        return Result.success(result);
    }
}
