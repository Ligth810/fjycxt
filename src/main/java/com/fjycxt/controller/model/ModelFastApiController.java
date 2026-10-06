package com.fjycxt.controller.model;

import com.fjycxt.pojo.Dto.model.CrawlerDto;
import com.fjycxt.pojo.Dto.model.PredictDto;
import com.fjycxt.common.domain.Result;
import com.fjycxt.pojo.Dto.model.RealAndPredictDto;
import com.fjycxt.pojo.Vo.housingPrice.GetMonthsXlVo;
import com.fjycxt.pojo.Vo.model.CrawlerVo;
import com.fjycxt.pojo.Vo.model.ModelDetailsVo;
import com.fjycxt.pojo.Vo.model.ModelMetricsVo;
import com.fjycxt.pojo.Vo.model.PredictVo;
import com.fjycxt.service.ModelFastApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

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
