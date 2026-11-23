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
import com.fjycxt.prize.service.PrizeOrderService;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collections;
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

    /**
     * 秒杀库存预扣：缓存不存在返回 -1，已售罄返回 -2，否则返回扣减后的剩余库存
     */
    private static final DefaultRedisScript<Long> RESERVE_STOCK_SCRIPT = new DefaultRedisScript<>(
            "local stock = redis.call('get', KEYS[1]) "
                    + "if not stock then return -1 end "
                    + "if tonumber(stock) <= 0 then return -2 end "
                    + "return redis.call('decr', KEYS[1])",
            Long.class);

    /**
     * 秒杀失败回补库存：缓存已过期时不重建，避免把流量重新放进来
     */
    private static final DefaultRedisScript<Long> RESTORE_STOCK_SCRIPT = new DefaultRedisScript<>(
            "if redis.call('exists', KEYS[1]) == 1 then return redis.call('incr', KEYS[1]) end return 0",
            Long.class);

    @Override
    public Result<String> seckill(SeckillDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        Long prizeId = dto.getPrizeId();

        // 幂等：同一用户同一 requestId 只处理一次，业务失败时释放以便重试
        String requestKey = null;
        if (StrUtil.isNotBlank(dto.getRequestId())) {
            requestKey = RedisEnum.SECKILL_REQUEST.getKey() + userId + ":" + dto.getRequestId();
            Boolean first = stringRedisTemplate.opsForValue().setIfAbsent(requestKey, "1", 3, TimeUnit.SECONDS);
            if (!Boolean.TRUE.equals(first)) {
                return Result.error("请勿重复提交");
            }
        }

        Date now = new Date();
        boolean reserved = false;
        try {
            // 1. 校验奖品状态与时间，避免缓存还有库存但活动已结束/未开始
            PrizeDo prize = prizeMapper.selectById(prizeId);
            if (prize == null || !Long.valueOf(0L).equals(prize.getDeleted())) {
                throw new ServiceException("奖品不存在或已下架");
            }
            PrizeStatusEnum status = PrizeStatusEnum.compute(prize, now);
            if (PrizeStatusEnum.PENDING.equals(status)) {
                throw new ServiceException("抢购尚未开始");
            }
            if (PrizeStatusEnum.ENDED.equals(status)) {
                throw new ServiceException("抢购已结束");
            }
            if (PrizeStatusEnum.SOLD_OUT.equals(status)) {
                throw new ServiceException("奖品已售罄");
            }

            // 2. Redis 原子预扣库存，挡住瞬时流量
            reserveStock(prize, now);
            reserved = true;

            // 3. 限购、积分、库存、订单在同一个本地事务里，要么全部成功要么全部回滚
            deductQuota(prize, userId, now);
            deductPoints(prize, userId);
            deductStock(prize, now);
            createOrder(prize, userId, now);
            return Result.success("抢购成功");
        } catch (RuntimeException e) {
            // 数据库事务回滚后，把 Redis 预扣的库存还回去
            if (reserved) {
                restoreStock(prizeId);
            }
            if (requestKey != null) {
                stringRedisTemplate.delete(requestKey);
            }
            throw e;
        }
    }

    /**
     * 原子预扣 Redis 库存；缓存缺失时按数据库库存回源后再扣
     */
    private void reserveStock(PrizeDo prize, Date now) {
        int stock = prize.getStock() == null ? 0 : prize.getStock();
        if (stock <= 0) {
            throw new ServiceException("奖品已售罄");
        }
        String key = RedisEnum.SECKILL_STOCK.getKey() + prize.getId();
        long ttl = stockCacheTtl(prize, now);
        for (int i = 0; i < 2; i++) {
            Long remain = stringRedisTemplate.execute(RESERVE_STOCK_SCRIPT, Collections.singletonList(key));
            if (remain == null) {
                break;
            }
            if (remain == -2L) {
                throw new ServiceException("奖品已售罄");
            }
            if (remain >= 0L) {
                return;
            }
            // 返回 -1 说明缓存不存在或已过期，回源初始化后由下一轮脚本原子扣减
            stringRedisTemplate.opsForValue()
                    .setIfAbsent(key, String.valueOf(stock), ttl, TimeUnit.SECONDS);
        }
        throw new ServiceException("系统繁忙，请稍后重试");
    }

    private long stockCacheTtl(PrizeDo prize, Date now) {
        if (prize.getEndTime() == null) {
            return TimeUnit.HOURS.toSeconds(1);
        }
        long seconds = (prize.getEndTime().getTime() - now.getTime()) / 1000 + 60;
        return Math.max(seconds, 60);
    }

    private void restoreStock(Long prizeId) {
        stringRedisTemplate.execute(RESTORE_STOCK_SCRIPT,
                Collections.singletonList(RedisEnum.SECKILL_STOCK.getKey() + prizeId));
    }

    /**
     * 限购 +1：计数行不存在时初始化，更新时用 quantity 做条件避免并发覆盖
     */
    private void deductQuota(PrizeDo prize, Long userId, Date now) {
        PrizeUserQuotaDo quota = quotaMapper.selectQuota(prize.getId(), userId);
        if (quota == null) {
            PrizeUserQuotaDo newQuota = new PrizeUserQuotaDo();
            newQuota.setPrizeId(prize.getId());
            newQuota.setUserId(userId);
            newQuota.setQuantity(0);
            newQuota.setUpdateTime(now);
            try {
                quotaMapper.insert(newQuota);
            } catch (DuplicateKeyException ignored) {
                // 并发下其他请求已插入，回查即可
            }
            quota = quotaMapper.selectQuota(prize.getId(), userId);
            if (quota == null) {
                throw new ServiceException("系统繁忙，请稍后重试");
            }
        }
        int quantity = quota.getQuantity() == null ? 0 : quota.getQuantity();
        int personLimit = prize.getPersonLimit() == null ? 1 : prize.getPersonLimit();
        if (quantity >= personLimit) {
            throw new ServiceException("已超过每人限购数量");
        }
        int rows = quotaMapper.update(new LambdaUpdateWrapper<PrizeUserQuotaDo>()
                .set(PrizeUserQuotaDo::getQuantity, quantity + 1)
                .set(PrizeUserQuotaDo::getUpdateTime, now)
                .eq(PrizeUserQuotaDo::getPrizeId, prize.getId())
                .eq(PrizeUserQuotaDo::getUserId, userId)
                .eq(PrizeUserQuotaDo::getQuantity, quantity));
        if (rows == 0) {
            throw new ServiceException("抢购人数过多，请稍后重试");
        }
    }

    /**
     * 扣减积分：余额不足直接失败，更新时用余额做条件避免并发扣成负数
     */
    private void deductPoints(PrizeDo prize, Long userId) {
        int price = prize.getPrice() == null ? 0 : prize.getPrice();
        if (price <= 0) {
            return;
        }
        UserPointsDo points = userPointsMapper.selectById(userId);
        int balance = points == null || points.getBalancePoints() == null ? 0 : points.getBalancePoints();
        if (balance < price) {
            throw new ServiceException("积分不足");
        }
        int used = points.getUsedPoints() == null ? 0 : points.getUsedPoints();
        int rows = userPointsMapper.update(new LambdaUpdateWrapper<UserPointsDo>()
                .set(UserPointsDo::getBalancePoints, balance - price)
                .set(UserPointsDo::getUsedPoints, used + price)
                .eq(UserPointsDo::getUserId, userId)
                .eq(UserPointsDo::getBalancePoints, balance));
        if (rows == 0) {
            throw new ServiceException("积分变动，请稍后重试");
        }
    }

    /**
     * 扣减数据库库存并累加已售数量，库存归零时同步置为已售罄
     */
    private void deductStock(PrizeDo prize, Date now) {
        int stock = prize.getStock() == null ? 0 : prize.getStock();
        if (stock <= 0) {
            throw new ServiceException("奖品已售罄");
        }
        int soldCount = prize.getSoldCount() == null ? 0 : prize.getSoldCount();
        LambdaUpdateWrapper<PrizeDo> wrapper = new LambdaUpdateWrapper<PrizeDo>()
                .set(PrizeDo::getStock, stock - 1)
                .set(PrizeDo::getSoldCount, soldCount + 1)
                .set(PrizeDo::getUpdateTime, now)
                .eq(PrizeDo::getId, prize.getId())
                .eq(PrizeDo::getStock, stock)
                .eq(PrizeDo::getDeleted, 0L);
        if (stock == 1) {
            wrapper.set(PrizeDo::getStatus, PrizeStatusEnum.SOLD_OUT.getCode());
        }
        if (prizeMapper.update(wrapper) == 0) {
            throw new ServiceException("奖品已售罄");
        }
    }

    private void createOrder(PrizeDo prize, Long userId, Date now) {
        PrizeOrderDo order = new PrizeOrderDo();
        order.setOrderNo("PO" + IdUtil.fastSimpleUUID());
        order.setPrizeId(prize.getId());
        order.setUserId(userId);
        order.setPoints(prize.getPrice() == null ? 0 : prize.getPrice());
        order.setStatus(OrderStatusEnum.PURCHASED.getCode());
        order.setCreateTime(now);
        order.setUpdateTime(now);
        prizeOrderMapper.insert(order);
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
        Date now = new Date();
        // 1. 先用 CAS 把订单置为已取消作为闸门，防止并发请求双重退款
        int updated = prizeOrderMapper.update(new LambdaUpdateWrapper<PrizeOrderDo>()
                .eq(PrizeOrderDo::getId, order.getId())
                .eq(PrizeOrderDo::getUserId, userId)
                .eq(PrizeOrderDo::getStatus, OrderStatusEnum.PURCHASED.getCode())
                .set(PrizeOrderDo::getStatus, OrderStatusEnum.CANCELED.getCode())
                .set(PrizeOrderDo::getUpdateTime, now));
        if (updated == 0) {
            return Result.error("订单不存在或已取消");
        }

        // 2. 退还限购名额：先查后改，用当前数量做条件避免并发覆盖
        PrizeUserQuotaDo quota = quotaMapper.selectQuota(order.getPrizeId(), userId);
        if (quota != null && quota.getQuantity() != null && quota.getQuantity() > 0) {
            int quotaRows = quotaMapper.update(new LambdaUpdateWrapper<PrizeUserQuotaDo>()
                    .set(PrizeUserQuotaDo::getQuantity, quota.getQuantity() - 1)
                    .set(PrizeUserQuotaDo::getUpdateTime, now)
                    .eq(PrizeUserQuotaDo::getPrizeId, order.getPrizeId())
                    .eq(PrizeUserQuotaDo::getUserId, userId)
                    .eq(PrizeUserQuotaDo::getQuantity, quota.getQuantity()));
            if (quotaRows == 0) {
                throw new ServiceException("抢购人数过多，请稍后重试");
            }
        }

        // 3. 回补库存；已售罄且未到结束时间则重新上架，否则保持已结束
        PrizeDo prize = prizeMapper.selectById(order.getPrizeId());
        if (prize == null || !Long.valueOf(0L).equals(prize.getDeleted())) {
            throw new ServiceException("奖品状态异常，无法取消订单");
        }
        Long newStatus = prize.getStatus();
        if (PrizeStatusEnum.SOLD_OUT.getCode().equals(prize.getStatus())) {
            boolean beforeEnd = prize.getEndTime() == null || now.before(prize.getEndTime());
            newStatus = beforeEnd ? PrizeStatusEnum.ON_SALE.getCode() : PrizeStatusEnum.ENDED.getCode();
        }
        int soldCount = prize.getSoldCount() == null ? 0 : prize.getSoldCount();
        int stock = prize.getStock() == null ? 0 : prize.getStock();
        int stockRows = prizeMapper.update(new LambdaUpdateWrapper<PrizeDo>()
                .set(PrizeDo::getStatus, newStatus)
                .set(PrizeDo::getSoldCount, Math.max(soldCount - 1, 0))
                .set(PrizeDo::getStock, stock + 1)
                .set(PrizeDo::getUpdateTime, now)
                .eq(PrizeDo::getId, order.getPrizeId())
                .eq(PrizeDo::getDeleted, 0L)
                .in(PrizeDo::getStatus, PrizeStatusEnum.ON_SALE.getCode(), PrizeStatusEnum.SOLD_OUT.getCode(), PrizeStatusEnum.ENDED.getCode()));
        if (stockRows == 0) {
            throw new ServiceException("奖品状态异常，无法取消订单");
        }

        // 4. 退还积分：先查后改，用当前余额做条件避免并发覆盖
        int points = order.getPoints() == null ? 0 : order.getPoints();
        if (points > 0) {
            UserPointsDo pointsDo = userPointsMapper.selectById(userId);
            int balance = pointsDo == null || pointsDo.getBalancePoints() == null ? 0 : pointsDo.getBalancePoints();
            int used = pointsDo == null || pointsDo.getUsedPoints() == null ? 0 : pointsDo.getUsedPoints();
            int pointRows = userPointsMapper.update(new LambdaUpdateWrapper<UserPointsDo>()
                    .set(UserPointsDo::getBalancePoints, balance + points)
                    .set(UserPointsDo::getUsedPoints, Math.max(used - points, 0))
                    .eq(UserPointsDo::getUserId, userId)
                    .eq(UserPointsDo::getBalancePoints, balance));
            if (pointRows == 0) {
                throw new ServiceException("积分变动，请稍后重试");
            }
        }
        // 5. 清理库存缓存，下次抢购按数据库最新库存回源
        stringRedisTemplate.delete(RedisEnum.SECKILL_STOCK.getKey() + order.getPrizeId());
        return Result.success("取消成功");
    }

    @Override
    public Result<Page<OrderVo>> getMyOrders(GetPrizePageDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        Page<OrderVo> page = prizeOrderMapper.selectMyOrderPage(new Page<>(dto.getPageNum(), dto.getPageSize()), userId);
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
        Page<AdminOrderVo> page = prizeOrderMapper.selectAdminOrderPage(new Page<>(dto.getPageNum(), dto.getPageSize()), dto);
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
        prizeOrderMapper.update(new LambdaUpdateWrapper<PrizeOrderDo>()
                .set(PrizeOrderDo::getStatus, OrderStatusEnum.ISSUED.getCode())
                .set(PrizeOrderDo::getUpdateTime, new Date())
                .eq(PrizeOrderDo::getId, orderId)
                .eq(PrizeOrderDo::getStatus, OrderStatusEnum.PURCHASED.getCode()));
        return Result.success("发放成功");
    }
}
