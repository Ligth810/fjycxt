package com.fjycxt.prize.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.prize.pojo.dto.CancelOrderDto;
import com.fjycxt.prize.pojo.dto.GetPrizePageDto;
import com.fjycxt.prize.pojo.dto.GetAdminOrderPageDto;
import com.fjycxt.prize.pojo.dto.SeckillDto;
import com.fjycxt.prize.pojo.vo.AdminOrderVo;
import com.fjycxt.prize.pojo.vo.OrderVo;
import com.fjycxt.prize.pojo.vo.SeckillResultVo;

public interface PrizeOrderService {

    /**
     * @description 抢购（每次一件，消耗积分）
     * @author 黄家力
     * @date 2026/11/22 16:25
     * @param dto
     * @return Result<SeckillResultVo>
     */
    Result<SeckillResultVo> seckill(SeckillDto dto);

    /**
     * @description 取消订单，退积分、退库存、退限购额度
     * @author 黄家力
     * @date 2026/11/22 16:25
     * @param dto
     * @return Result<String>
     */
    Result<String> cancelOrder(CancelOrderDto dto);

    /**
     * @description 我的抢购记录
     * @author 黄家力
     * @date 2026/11/22 16:25
     * @param dto
     * @return Result<Page<OrderVo>>
     */
    Result<Page<OrderVo>> getMyOrders(GetPrizePageDto dto);

    /**
     * @description 管理端兑换订单分页（仅超级管理员）
     * @author 黄家力
     * @date 2026/11/22 16:25
     * @param dto
     * @return Result<Page<AdminOrderVo>>
     */
    Result<Page<AdminOrderVo>> getAdminOrderPage(GetAdminOrderPageDto dto);

    /**
     * @description 发放奖品，订单状态由已抢购改为已发放（仅超级管理员）
     * @author 黄家力
     * @date 2026/11/22 16:25
     * @param orderId
     * @return Result<String>
     */
    Result<String> distributeOrder(Long orderId);
}
