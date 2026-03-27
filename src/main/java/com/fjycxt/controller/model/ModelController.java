package com.fjycxt.controller.model;

import com.fjycxt.pojo.Dto.model.PredictDto;
import com.fjycxt.common.domain.Result;
import com.fjycxt.pojo.Vo.model.PredictVo;
import com.fjycxt.service.ModelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Validated
@RestController
@RequestMapping("/predict")
@Tag(name = "房价预测", description = "房价预测接口")
public class ModelController {

    @Autowired
    private ModelService pythonPredictService;

    @PostMapping("/predict")
    @Operation(summary = "房价预测", description = "根据地区信息预测未来房价")
    public Result<List<PredictVo>> predictHousePrice(@Valid @RequestBody PredictDto predictDto) {
        List<PredictVo> result = pythonPredictService.predict(predictDto);
        return Result.success(result);
    }
}