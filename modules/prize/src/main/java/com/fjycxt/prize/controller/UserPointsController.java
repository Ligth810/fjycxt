package com.fjycxt.prize.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.common.mybatisplus.page.PageDto;
import com.fjycxt.prize.mapper.UserPointsMapper;
import com.fjycxt.prize.pojo.dto.GetUserPointsPageDto;
import com.fjycxt.prize.pojo.entity.UserPointsDo;
import com.fjycxt.prize.pojo.vo.UserPointsVo;
import com.fjycxt.prize.service.UserPointsService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("userPoints")
@Tag(name = "用户积分", description = "用户积分接口")
public class UserPointsController {

    @Autowired
    private UserPointsMapper userPointsMapper;

    @Autowired
    private UserPointsService userPointsService;

    @PostMapping("getUserPoints")
    @Operation(summary = "用户积分查询")
    public UserPointsVo getUserPoints() {
        return userPointsService.getUserPoints();
    }

    @PostMapping("getUserPointsPage")
    @Operation(summary = "查询用户积分列表")
    public Page<UserPointsDo> getUserPointsPage(@RequestBody GetUserPointsPageDto dto) {
        PageDto pageDto=new PageDto();
        BeanUtils.copyProperties(dto,pageDto);
        return userPointsMapper.getUserPointsPage(new Page<>(pageDto.getPageNum(), pageDto.getPageSize()),dto);
    }
}
