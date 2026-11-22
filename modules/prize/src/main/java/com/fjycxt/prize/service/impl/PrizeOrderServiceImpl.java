package com.fjycxt.prize.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.common.core.domain.ServiceException;
import com.fjycxt.common.core.enums.RedisEnum;
import com.fjycxt.common.core.utils.ThreadLocalUtil;
import com.fjycxt.prize.mapper.PrizeMapper;
import com.fjycxt.prize.mapper.PrizeOrderMapper;
import com.fjycxt.prize.mapper.PrizeUserQuotaMapper;
import com.fjycxt.prize.mapper.UserPointsMapper;
import com.fjycxt.prize.pojo.dto.CancelOrderDto;
import com.fjycxt.prize.pojo.dto.GetAdminOrderPageDto;
import com.fjycxt.prize.pojo.dto.GetPrizePageDto;
import com.fjycxt.prize.pojo.dto.SeckillDto;
import com.fjycxt.prize.pojo.entity.PrizeDo;
import com.fjycxt.prize.pojo.entity.PrizeOrderDo;
import com.fjycxt.prize.pojo.entity.PrizeUserQuotaDo;
import com.fjycxt.prize.pojo.entity.UserPointsDo;
import com.fjycxt.prize.pojo.enums.OrderStatusEnum;
import com.fjycxt.prize.pojo.enums.PrizeStatusEnum;
import com.fjycxt.prize.pojo.vo.AdminOrderVo;
import com.fjycxt.prize.pojo.vo.OrderVo;
import com.fjycxt.prize.pojo.vo.SeckillResultVo;
import com.fjycxt.prize.service.PrizeOrderService;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Transactional(rollbackFor = Exception.class)
public class PrizeOrderServiceImpl implements PrizeOrderService {

    @Resource
    private PrizeMapper prizeMapper;

    @Resource
    private PrizeOrderMapper prizeOrderMapper;

    @Resource
    private PrizeUserQuotaMapper quotaMapper;

    @Resource
    private UserPointsMapper userPointsMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result<SeckillResultVo> seckill(SeckillDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        Date now = new Date();

        // 可选幂等：防止连点产生两笔订单
        if (StrUtil.isNotBlank(dto.getRequestId())) {
            String key = RedisEnum.SECKILL_REQUEST.getKey() + userId + ":" + dto.getRequestId();
            Boolean first = stringRedisTemplate.opsForValue().setIfAbsent(key, "1", 3, TimeUnit.SECONDS);
            if (!Boolean.TRUE.equals(first)) {
                return Result.error("请勿重复提交");
            }
        }

        PrizeDo prize = prizeMapper.selectById(dto.getPrizeId());
        checkBuyable(prize, now);
        int personLimit = prize.getPersonLimit() == null ? 1 : prize.getPersonLimit();
        // 限购计数行不存在时初始化，并发场景下重复插入由唯一索引兜底
        if (quotaMapper.selectQuota(prize.getId(), userId) == null) {
            PrizeUserQuotaDo newQuota = new PrizeUserQuotaDo();
            newQuota.setPrizeId(prize.getId());
            newQuota.setUserId(userId);
            newQuota.setQuantity(0);
            newQuota.setUpdateTime(now);
            quotaMapper.insert(newQuota);
        }
        int quotaRows = quotaMapper.update(null, new LambdaUpdateWrapper<PrizeUserQuotaDo>()
                .setSql("quantity = quantity + 1")
                .set(PrizeUserQuotaDo::getUpdateTime, now)
                .eq(PrizeUserQuotaDo::getPrizeId, prize.getId())
                .eq(PrizeUserQuotaDo::getUserId, userId)
                .le(PrizeUserQuotaDo::getQuantity, personLimit - 1));
        if (quotaRows == 0) {
            return Result.error("已超过每人限购数量");
        }

        // 扣减库存并累加已售数量，库存减到 0 时同步置为已售罄
        int stockRows = prizeMapper.update(null, new LambdaUpdateWrapper<PrizeDo>()
                .setSql("status = CASE WHEN stock = 1 THEN 2 ELSE status END")
                .setSql("sold_count = sold_count + 1")
                .setSql("stock = stock - 1")
                .set(PrizeDo::getUpdateTime, now)
                .eq(PrizeDo::getId, prize.getId())
                .eq(PrizeDo::getDeleted, 0L)
                .in(PrizeDo::getStatus, PrizeStatusEnum.PENDING.getCode(), PrizeStatusEnum.ON_SALE.getCode())
                .le(PrizeDo::getPublishTime, now)
                .gt(PrizeDo::getEndTime, now)
                .gt(PrizeDo::getStock, 0));
        if (stockRows == 0) {
            // 并发生效：以最新状态给出准确错误
            PrizeDo latest = prizeMapper.selectById(prize.getId());
            checkBuyable(latest, now);
            return Result.error("抢购失败，请稍后重试");
        }

        int price = prize.getPrice() == null ? 0 : prize.getPrice();
        if (price > 0) {
            int pointRows = userPointsMapper.update(null, new LambdaUpdateWrapper<UserPointsDo>()
                    .setSql("balance_points = balance_points - {0}", price)
                    .setSql("used_points = used_points + {0}", price)
                    .eq(UserPointsDo::getUserId, userId)
                    .ge(UserPointsDo::getBalancePoints, price));
            if (pointRows == 0) {
                return Result.error("积分不足");
            }
        }

        PrizeOrderDo order = new PrizeOrderDo();
        order.setOrderNo("PO" + IdUtil.fastSimpleUUID());
        order.setPrizeId(prize.getId());
        order.setUserId(userId);
        order.setPoints(price);
        order.setStatus(OrderStatusEnum.PURCHASED.getCode());
        order.setCreateTime(now);
        order.setUpdateTime(now);
        prizeOrderMapper.insert(order);

        SeckillResultVo vo = new SeckillResultVo();
        vo.setOrderId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setPoints(price);
        vo.setStatus(order.getStatus());
        return Result.success("抢购成功", vo);
    }

    @Override
    public Result<String> cancelOrder(CancelOrderDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        PrizeOrderDo order = prizeOrderMapper.selectById(dto.getOrderId());
        if (order == null || !userId.equals(order.getUserId())) {
            return Result.error("订单不存在或已取消");
        }
        if (!OrderStatusEnum.PURCHASED.getCode().equals(order.getStatus())) {
            // 已发放的奖品不允许取消
            if (OrderStatusEnum.ISSUED.getCode().equals(order.getStatus())) {
                return Result.error("奖品已发放，无法取消订单");
            }
            return Result.error("订单不存在或已取消");
        }
        PrizeDo prize = prizeMapper.selectById(order.getPrizeId());
        if (prize == null) {
            return Result.error("奖品不存在或已下架");
        }

        Date now = new Date();
        // 1. 退还限购名额
        quotaMapper.update(null, new LambdaUpdateWrapper<PrizeUserQuotaDo>()
                .setSql("quantity = quantity - 1")
                .set(PrizeUserQuotaDo::getUpdateTime, now)
                .eq(PrizeUserQuotaDo::getPrizeId, order.getPrizeId())
                .eq(PrizeUserQuotaDo::getUserId, userId)
                .gt(PrizeUserQuotaDo::getQuantity, 0));

        // 2. 回补库存；已售罄且未到结束时间则重新上架，否则保持已结束
        int stockRows = prizeMapper.update(null, new LambdaUpdateWrapper<PrizeDo>()
                .setSql("status = CASE WHEN status = 2 AND end_time > {0} THEN 1 WHEN status = 2 THEN 3 ELSE status END", now)
                .setSql("sold_count = CASE WHEN sold_count > 0 THEN sold_count - 1 ELSE 0 END")
                .setSql("stock = stock + 1")
                .set(PrizeDo::getUpdateTime, now)
                .eq(PrizeDo::getId, order.getPrizeId())
                .eq(PrizeDo::getDeleted, 0L)
                .in(PrizeDo::getStatus, PrizeStatusEnum.ON_SALE.getCode(),
                        PrizeStatusEnum.SOLD_OUT.getCode(), PrizeStatusEnum.ENDED.getCode()));
        if (stockRows == 0) {
            return Result.error("奖品状态异常，无法取消订单");
        }

        // 3. 退还积分
        int points = order.getPoints() == null ? 0 : order.getPoints();
        if (points > 0) {
            userPointsMapper.update(null, new LambdaUpdateWrapper<UserPointsDo>()
                    .setSql("balance_points = balance_points + {0}", points)
                    .setSql("used_points = CASE WHEN used_points > {0} THEN used_points - {0} ELSE 0 END", points)
                    .eq(UserPointsDo::getUserId, userId));
        }

        // 4. 订单置为已取消，作为最终闸门
        int updated = prizeOrderMapper.update(null, new LambdaUpdateWrapper<PrizeOrderDo>()
                .eq(PrizeOrderDo::getId, order.getId())
                .eq(PrizeOrderDo::getUserId, userId)
                .eq(PrizeOrderDo::getStatus, OrderStatusEnum.PURCHASED.getCode())
                .set(PrizeOrderDo::getStatus, OrderStatusEnum.CANCELED.getCode())
                .set(PrizeOrderDo::getUpdateTime, now));
        if (updated == 0) {
            return Result.error("订单不存在或已取消");
        }
        return Result.success("取消成功");
    }

    @Override
    public Result<Page<OrderVo>> getMyOrders(GetPrizePageDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        int pageNum = dto.getPageNum() <= 0 ? 1 : dto.getPageNum();
        int pageSize = dto.getPageSize() <= 0 ? 10 : dto.getPageSize();
        Page<OrderVo> page = prizeOrderMapper.selectMyOrderPage(new Page<>(pageNum, pageSize), userId);
        for (OrderVo vo : page.getRecords()) {
            vo.setStatusDesc(OrderStatusEnum.descOf(vo.getStatus()));
        }
        return Result.success(page);
    }

    @Override
    public Result<Page<AdminOrderVo>> getAdminOrderPage(GetAdminOrderPageDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Integer typeDm = (Integer) claims.get("userTypeDm");
        if (typeDm != 3) {
            return Result.error("没有权限访问奖品管理");
        }
        int pageNum = dto.getPageNum() <= 0 ? 1 : dto.getPageNum();
        int pageSize = dto.getPageSize() <= 0 ? 10 : dto.getPageSize();
        Page<AdminOrderVo> page = prizeOrderMapper.selectAdminOrderPage(new Page<>(pageNum, pageSize), dto);
        for (AdminOrderVo vo : page.getRecords()) {
            vo.setStatusDesc(OrderStatusEnum.descOf(vo.getStatus()));
        }
        return Result.success(page);
    }

    @Override
    public Result<String> distributeOrder(Long orderId) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Integer typeDm = (Integer) claims.get("userTypeDm");
        if (typeDm != 3) {
            return Result.error("没有权限访问奖品管理");
        }
        int rows = prizeOrderMapper.update(null, new LambdaUpdateWrapper<PrizeOrderDo>()
                .set(PrizeOrderDo::getStatus, OrderStatusEnum.ISSUED.getCode())
                .set(PrizeOrderDo::getUpdateTime, new Date())
                .eq(PrizeOrderDo::getId, orderId)
                .eq(PrizeOrderDo::getStatus, OrderStatusEnum.PURCHASED.getCode()));
        if (rows == 0) {
            return Result.error("只有已抢购的订单可以发放");
        }
        return Result.success("发放成功");
    }

    /**
     * 抢购准入校验，不通过直接抛业务异常
     *
     * @return
     */
    private Result checkBuyable(PrizeDo prize, Date now) {
        PrizeStatusEnum status = PrizeStatusEnum.compute(prize, now);
        if (PrizeStatusEnum.PENDING.equals(status)) {
            return Result.error("抢购尚未开始");
        }
        if (PrizeStatusEnum.ENDED.equals(status)) {
            return Result.error("抢购已结束");
        }
        if (PrizeStatusEnum.SOLD_OUT.equals(status)) {
            return Result.error("奖品已售罄");
        }
        return null;
    }
}
