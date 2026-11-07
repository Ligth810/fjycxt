package com.fjycxt.comapi.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.api.mapper.LogMapper;
import com.fjycxt.api.pojo.Dto.log.GetLogPageListDto;
import com.fjycxt.api.pojo.Vo.log.GetLogPageListVo;
import com.fjycxt.api.pojo.Vo.log.MostPopularAreaVO;
import com.fjycxt.comapi.service.LogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@Validated
@RestController
@RequestMapping("/log")
@Tag(name = "日志管理")
public class LogController {

    @Autowired
    private LogMapper logMapper;

    @Autowired
    private LogService logService;

    @PostMapping("/getLogPageList")
    @Operation(summary = "获取日志列表")
    public Result<IPage<GetLogPageListVo>> getLogPageList(@Validated @RequestBody GetLogPageListDto dto) {
        IPage<GetLogPageListVo> page = logService.getLogPageList(dto);
        return Result.success(page);
    }

    @PostMapping("/getMostPopularArea")
    @Operation(summary = "获取最受欢迎的地区")
    public Result<List<MostPopularAreaVO>> getMostPopularArea() {
        List<MostPopularAreaVO> list = logMapper.getMostPopularArea();
        return Result.success(list);
    }

    @PostMapping("/getPredictCount")
    @Operation(summary = "获取预测次数")
    public Result<Integer> getPredictCount() {
        Integer count = logMapper.getPredictCount();
        return Result.success(count);
    }
}
