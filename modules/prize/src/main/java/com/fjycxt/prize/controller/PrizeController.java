package com.fjycxt.prize.controller;

import com.fjycxt.prize.service.PrizeService;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 商品表(Product)表控制层
 *
 * @author 黄家力
 * @since 2026-11-22 01:24:24
 */
@RestController
@RequestMapping("product")
@Tag(name = "", description = "")
public class PrizeController {

    @Autowired
    private PrizeService prizeService;

    
}
