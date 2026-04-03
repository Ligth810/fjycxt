package com.fjycxt.controller.user;

import com.fjycxt.common.domain.Result;
import com.fjycxt.mapper.UrlMapper;
import com.fjycxt.pojo.Dto.url.GetUrlDto;
import com.fjycxt.pojo.Vo.url.GetUrlVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/url")
@Tag(name = "url接口", description = "url相关接口")
public class UrlController {

    @Autowired
    private UrlMapper urlMapper;

    @PostMapping("/getUrl")
    @Operation(summary = "获取url")
    public Result<GetUrlVo> getUrl(@Valid @RequestBody GetUrlDto dto) {
        return Result.success(urlMapper.getUrl(dto));
    }
}
