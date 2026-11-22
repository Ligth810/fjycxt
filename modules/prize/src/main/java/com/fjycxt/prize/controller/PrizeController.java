package com.fjycxt.prize.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.prize.pojo.dto.AddPrizeDto;
import com.fjycxt.prize.pojo.dto.CancelOrderDto;
import com.fjycxt.prize.pojo.dto.GetAdminOrderPageDto;
import com.fjycxt.prize.pojo.dto.GetAdminPrizePageDto;
import com.fjycxt.prize.pojo.dto.GetPrizePageDto;
import com.fjycxt.prize.pojo.dto.ReschedulePrizeDto;
import com.fjycxt.prize.pojo.dto.SeckillDto;
import com.fjycxt.prize.pojo.vo.*;
import com.fjycxt.prize.service.PrizeOrderService;
import com.fjycxt.prize.service.PrizeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("prize")
@Validated
@Tag(name = "奖品", description = "奖品发布、抢购与订单")
public class PrizeController {

    @Autowired
    private PrizeService prizeService;

    @Autowired
    private PrizeOrderService prizeOrderService;

    @PostMapping("addPrize")
    @Operation(summary = "发布奖品")
    public Result<String> addPrize(@Valid @RequestBody AddPrizeDto dto) {
        return prizeService.addPrize(dto);
    }

    @PostMapping("getPointRule")
    @Operation(summary = "查询积分规则")
    public Result<pointRuleVo> getPointRule() {
        return prizeService.getPointRule();
    }

    @PostMapping("getPrizePage")
    @Operation(summary = "C端奖品列表")
    public Result<PrizePageVo> getPrizePage(@RequestBody GetPrizePageDto dto) {
        return prizeService.getPrizePage(dto);
    }

    @PostMapping("getPrizeDetail")
    @Operation(summary = "奖品详情")
    public Result<PrizeListVo> getPrizeDetail(@NotNull(message = "奖品id不能为空") @RequestParam Long id) {
        return prizeService.getPrizeDetail(id);
    }

    @PostMapping("getNextStartPrize")
    @Operation(summary = "最近一个待开抢奖品")
    public Result<PrizeListVo> getNextStartPrize() {
        return prizeService.getNextStartPrize();
    }

    @PostMapping("getAdminPrizePage")
    @Operation(summary = "管理端奖品列表")
    public Result<Page<PrizeAdminVo>> getAdminPrizePage(@RequestBody GetAdminPrizePageDto dto) {
        return prizeService.getAdminPrizePage(dto);
    }

    @PostMapping("cancelPublish")
    @Operation(summary = "取消待发布奖品")
    public Result<String> cancelPublish(@NotNull(message = "奖品id不能为空") @RequestParam Long id) {
        return prizeService.cancelPublish(id);
    }

    @PostMapping("reschedulePublish")
    @Operation(summary = "待发布奖品改期")
    public Result<String> reschedulePublish(@Valid @RequestBody ReschedulePrizeDto dto) {
        return prizeService.reschedulePublish(dto);
    }

    @PostMapping("startNow")
    @Operation(summary = "立即开抢")
    public Result<String> startNow(@NotNull(message = "奖品id不能为空") @RequestParam Long id) {
        return prizeService.startNow(id);
    }

    @PostMapping("endNow")
    @Operation(summary = "结束抢购")
    public Result<String> endNow(@NotNull(message = "奖品id不能为空") @RequestParam Long id) {
        return prizeService.endNow(id);
    }

    @PostMapping("seckill")
    @Operation(summary = "抢购")
    public Result<SeckillResultVo> seckill(@Valid @RequestBody SeckillDto dto) {
        return prizeOrderService.seckill(dto);
    }

    @PostMapping("cancelOrder")
    @Operation(summary = "取消订单")
    public Result<String> cancelOrder(@Valid @RequestBody CancelOrderDto dto) {
        return prizeOrderService.cancelOrder(dto);
    }

    @PostMapping("getMyOrders")
    @Operation(summary = "我的抢购记录")
    public Result<Page<OrderVo>> getMyOrders(@RequestBody GetPrizePageDto dto) {
        return prizeOrderService.getMyOrders(dto);
    }

    @PostMapping("getAdminOrderPage")
    @Operation(summary = "管理端兑换订单列表")
    public Result<Page<AdminOrderVo>> getAdminOrderPage(@RequestBody GetAdminOrderPageDto dto) {
        return prizeOrderService.getAdminOrderPage(dto);
    }

    @PostMapping("distributeOrder")
    @Operation(summary = "发放奖品")
    public Result<String> distributeOrder(@NotNull(message = "订单id不能为空") @RequestParam Long orderId) {
        return prizeOrderService.distributeOrder(orderId);
    }
}
