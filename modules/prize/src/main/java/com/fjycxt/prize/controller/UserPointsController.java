package com.fjycxt.prize.controller;

import com.fjycxt.prize.service.UserPointsService;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("userPoints")
@Tag(name = "用户积分", description = "用户积分接口")
public class UserPointsController {

    @Autowired
    private UserPointsService userPointsService;

    
}
