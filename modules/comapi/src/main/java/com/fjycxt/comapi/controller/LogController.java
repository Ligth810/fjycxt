package com.fjycxt.comapi.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.api.pojo.dto.log.GetLogPageListDto;
import com.fjycxt.api.pojo.vo.log.GetLogPageListVo;
import com.fjycxt.comapi.service.LogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/log")
@Tag(name = "日志管理")
public class LogController {

    @Autowired
    private LogService logService;

    @PostMapping("/getLogPageList")
    @Operation(summary = "获取日志列表")
    public Result<IPage<GetLogPageListVo>> getLogPageList(@Validated @RequestBody GetLogPageListDto dto) {
        return Result.success(logService.getLogPageList(dto));
    }
}
