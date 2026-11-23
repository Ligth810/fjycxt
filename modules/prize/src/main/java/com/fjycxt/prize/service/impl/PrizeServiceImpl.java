package com.fjycxt.prize.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fjycxt.common.core.domain.Result;
import com.fjycxt.common.core.enums.RedisEnum;
import com.fjycxt.common.core.utils.ThreadLocalUtil;
import com.fjycxt.prize.mapper.PrizeMapper;
import com.fjycxt.prize.mapper.PrizeUserQuotaMapper;
import com.fjycxt.prize.mapper.UserPointsMapper;
import com.fjycxt.prize.pojo.dto.AddPrizeDto;
import com.fjycxt.prize.pojo.dto.GetAdminPrizePageDto;
import com.fjycxt.prize.pojo.dto.GetPrizePageDto;
import com.fjycxt.prize.pojo.dto.ReschedulePrizeDto;
import com.fjycxt.prize.pojo.entity.PrizeDo;
import com.fjycxt.prize.pojo.entity.PrizeUserQuotaDo;
import com.fjycxt.prize.pojo.entity.UserPointsDo;
import com.fjycxt.prize.pojo.enums.PointRuleEnum;
import com.fjycxt.prize.pojo.enums.PrizeStatusEnum;
import com.fjycxt.prize.pojo.enums.PublishTypeEnum;
import com.fjycxt.prize.pojo.vo.PrizeAdminVo;
import com.fjycxt.prize.pojo.vo.PrizeListVo;
import com.fjycxt.prize.pojo.vo.PrizePageVo;
import com.fjycxt.prize.pojo.vo.pointRuleVo;
import com.fjycxt.prize.service.PrizeService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional
public class PrizeServiceImpl implements PrizeService {

    @Resource
    private PrizeMapper prizeMapper;

    @Resource
    private PrizeUserQuotaMapper quotaMapper;

    @Resource
    private UserPointsMapper userPointsMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result<String> addPrize(AddPrizeDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Integer typeDm = (Integer) claims.get("userTypeDm");
        if (typeDm != 3) {
            return Result.error("没有权限发布奖品");
        }
        Date now = new Date();
        Long status;
        Date publishTime;
        if (PublishTypeEnum.isImmediate(dto.getPublishType())) {
            publishTime = now;
            status = PrizeStatusEnum.ON_SALE.getCode();
        } else if (PublishTypeEnum.isScheduled(dto.getPublishType())) {
            if (dto.getPublishTime() == null) {
                return Result.error("定时发布必须选择开抢时间");
            }
            if (!dto.getPublishTime().after(now)) {
                return Result.error("开抢时间必须晚于当前时间");
            }
            publishTime = dto.getPublishTime();
            status = PrizeStatusEnum.PENDING.getCode();
        } else {
            return Result.error("发布类型不正确");
        }
        if (!dto.getEndTime().after(publishTime)) {
            return Result.error("结束时间必须晚于开抢时间");
        }
        if (dto.getPersonLimit() > dto.getStock()) {
            return Result.error("每人限购数量不能大于库存");
        }
        PrizeDo prize = new PrizeDo();
        BeanUtils.copyProperties(dto, prize);
        prize.setPublishTime(publishTime);
        prize.setStatus(status);
        prize.setSoldCount(0);
        prize.setDeleted(0L);
        prize.setCreateTime(now);
        prize.setUpdateTime(now);
        prizeMapper.insert(prize);
        return Result.success("发布成功");
    }

    @Override
    public Result<pointRuleVo> getPointRule() {
        pointRuleVo vo = new pointRuleVo();
        vo.setEveryPredictPoint(PointRuleEnum.AMOUNT.getNumber());
        vo.setDailyMaxPoint(PointRuleEnum.DAILYLIMIT.getNumber());
        return Result.success(vo);
    }

    @Override
    public Result<PrizePageVo> getPrizePage(GetPrizePageDto dto) {
        Date now = new Date();
        Page<PrizeDo> page = prizeMapper.selectPrizePage(new Page<>(dto.getPageNum(), dto.getPageSize()), dto);
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        Map<Long, Integer> boughtMap = new HashMap<>();
        UserPointsDo pointsDo = userPointsMapper.selectById(userId);
        int userPoints = pointsDo == null || pointsDo.getTotalPoints() == null ? 0 : pointsDo.getTotalPoints();
        List<Long> prizeIds = page.getRecords().stream()
                .map(PrizeDo::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (!prizeIds.isEmpty()) {
            List<PrizeUserQuotaDo> quotas = quotaMapper.selectQuotaList(userId, prizeIds);
            for (PrizeUserQuotaDo quota : quotas) {
                boughtMap.put(quota.getPrizeId(), quota.getQuantity() == null ? 0 : quota.getQuantity());
            }
        }
        List<PrizeListVo> records = page.getRecords().stream()
                .map(prize -> toListVo(prize, now, boughtMap.getOrDefault(prize.getId(), 0), userPoints))
                .collect(Collectors.toList());
        PrizePageVo vo = new PrizePageVo();
        vo.setRecords(records);
        vo.setTotal(page.getTotal());
        vo.setCurrent(page.getCurrent());
        vo.setSize(page.getSize());
        vo.setServerTimeMs(now.getTime());
        return Result.success(vo);
    }

    @Override
    public Result<PrizeListVo> getPrizeDetail(Long id) {
        PrizeDo prize = prizeMapper.selectById(id);
        if (prize == null || !Long.valueOf(0L).equals(prize.getDeleted())) {
            return Result.error("奖品不存在或已下架");
        }
        Date now = new Date();
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        UserPointsDo pointsDo = userPointsMapper.selectById(userId);
        int userPoints = pointsDo == null || pointsDo.getTotalPoints() == null ? 0 : pointsDo.getTotalPoints();
        PrizeUserQuotaDo quota = quotaMapper.selectQuota(id, userId);
        int boughtCount = quota == null || quota.getQuantity() == null ? 0 : quota.getQuantity();
        return Result.success(toListVo(prize, now, boughtCount, userPoints));
    }

    @Override
    public Result<PrizeListVo> getNextStartPrize() {
        Date now = new Date();
        PrizeDo prize = prizeMapper.selectNextStartPrize(now);
        if (prize == null) {
            return Result.error("暂无待开抢的奖品");
        }
        Map<String, Object> claims = ThreadLocalUtil.get();
        Long userId = (Long) claims.get("id");
        UserPointsDo pointsDo = userPointsMapper.selectById(userId);
        int userPoints = pointsDo == null || pointsDo.getTotalPoints() == null ? 0 : pointsDo.getTotalPoints();
        PrizeUserQuotaDo quota = quotaMapper.selectQuota(prize.getId(), userId);
        int boughtCount = quota == null || quota.getQuantity() == null ? 0 : quota.getQuantity();
        return Result.success(toListVo(prize, now, boughtCount, userPoints));
    }

    @Override
    public Result<Page<PrizeAdminVo>> getAdminPrizePage(GetAdminPrizePageDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Integer typeDm = (Integer) claims.get("userTypeDm");
        if (typeDm != 3) {
            return Result.error("没有权限访问奖品管理");
        }
        Page<PrizeDo> page = prizeMapper.selectAdminPrizePage(new Page<>(dto.getPageNum(), dto.getPageSize()), dto);
        List<PrizeAdminVo> records = new ArrayList<>();
        Date now = new Date();
        for (PrizeDo prize : page.getRecords()) {
            PrizeAdminVo vo = new PrizeAdminVo();
            BeanUtils.copyProperties(prize, vo);
            PrizeStatusEnum statusEnum = PrizeStatusEnum.compute(prize, now);
            vo.setStatus(statusEnum.getCode());
            vo.setStatusDesc(statusEnum.getDesc());
            records.add(vo);
        }
        Page<PrizeAdminVo> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(records);
        return Result.success(voPage);
    }

    @Override
    public Result<String> cancelPublish(Long id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Integer typeDm = (Integer) claims.get("userTypeDm");
        if (typeDm != 3) {
            return Result.error("没有权限取消待发布奖品");
        }
        Date now = new Date();
        prizeMapper.update(new LambdaUpdateWrapper<PrizeDo>()
                .set(PrizeDo::getDeleted, 1L)
                .set(PrizeDo::getUpdateTime, now)
                .eq(PrizeDo::getId, id)
                .eq(PrizeDo::getDeleted, 0L)
                .eq(PrizeDo::getStatus, PrizeStatusEnum.PENDING.getCode()));
        stringRedisTemplate.delete(RedisEnum.SECKILL_STOCK.getKey() + id);
        return Result.success("取消成功");
    }

    @Override
    public Result<String> reschedulePublish(ReschedulePrizeDto dto) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Integer typeDm = (Integer) claims.get("userTypeDm");
        if (typeDm != 3) {
            return Result.error("没有权限待发布奖品改期");
        }
        Date now = new Date();
        if (!dto.getPublishTime().after(now)) {
            return Result.error("开抢时间必须晚于当前时间");
        }
        if (!dto.getEndTime().after(dto.getPublishTime())) {
            return Result.error("结束时间必须晚于开抢时间");
        }
        prizeMapper.update(new LambdaUpdateWrapper<PrizeDo>()
                .set(PrizeDo::getPublishTime, dto.getPublishTime())
                .set(PrizeDo::getEndTime, dto.getEndTime())
                .set(PrizeDo::getUpdateTime, now)
                .eq(PrizeDo::getId, dto.getId())
                .eq(PrizeDo::getDeleted, 0L)
                .eq(PrizeDo::getStatus, PrizeStatusEnum.PENDING.getCode()));
        stringRedisTemplate.delete(RedisEnum.SECKILL_STOCK.getKey() + dto.getId());
        return Result.success("改期成功");
    }

    @Override
    public Result<String> startNow(Long id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Integer typeDm = (Integer) claims.get("userTypeDm");
        if (typeDm != 3) {
            return Result.error("没有权限立即抢购");
        }
        Date now = new Date();
        prizeMapper.update(new LambdaUpdateWrapper<PrizeDo>()
                .set(PrizeDo::getStatus, PrizeStatusEnum.ON_SALE.getCode())
                .set(PrizeDo::getPublishTime, now)
                .set(PrizeDo::getUpdateTime, now)
                .eq(PrizeDo::getId, id)
                .eq(PrizeDo::getDeleted, 0L)
                .eq(PrizeDo::getStatus, PrizeStatusEnum.PENDING.getCode())
                .gt(PrizeDo::getEndTime, now));
        stringRedisTemplate.delete(RedisEnum.SECKILL_STOCK.getKey() + id);
        return Result.success("已开始抢购");
    }

    @Override
    public Result<String> endNow(Long id) {
        Map<String, Object> claims = ThreadLocalUtil.get();
        Integer typeDm = (Integer) claims.get("userTypeDm");
        if (typeDm != 3) {
            return Result.error(403, "没有权限结束抢购", null);
        }
        Date now = new Date();
        prizeMapper.update(new LambdaUpdateWrapper<PrizeDo>()
                .set(PrizeDo::getStatus, PrizeStatusEnum.ENDED.getCode())
                .set(PrizeDo::getUpdateTime, now)
                .eq(PrizeDo::getId, id)
                .eq(PrizeDo::getDeleted, 0L)
                .eq(PrizeDo::getStatus, PrizeStatusEnum.ON_SALE.getCode()));
        stringRedisTemplate.delete(RedisEnum.SECKILL_STOCK.getKey() + id);
        return Result.success("已结束抢购");
    }

    private PrizeListVo toListVo(PrizeDo prize, Date now, int boughtCount, int userPoints) {
        PrizeListVo vo = new PrizeListVo();
        BeanUtils.copyProperties(prize, vo);
        PrizeStatusEnum statusEnum = PrizeStatusEnum.compute(prize, now);
        vo.setStatus(statusEnum.getCode());
        vo.setStatusDesc(statusEnum.getDesc());

        long publishMs = prize.getPublishTime() == null ? 0L : prize.getPublishTime().getTime();
        long endMs = prize.getEndTime() == null ? 0L : prize.getEndTime().getTime();
        long nowMs = now.getTime();
        vo.setPublishTimeMs(publishMs);
        vo.setEndTimeMs(endMs);
        vo.setServerTimeMs(nowMs);
        vo.setRemainMs(Math.max(0L, publishMs - nowMs));
        vo.setRemainEndMs(Math.max(0L, endMs - nowMs));
        vo.setBoughtCount(boughtCount);

        // 待发布不返回具体库存，避免提前泄露
        if (PrizeStatusEnum.PENDING.equals(statusEnum)) {
            vo.setStock(null);
            vo.setSoldCount(null);
        }

        int limit = prize.getPersonLimit() == null ? 1 : prize.getPersonLimit();
        boolean canBuy = PrizeStatusEnum.ON_SALE.equals(statusEnum)
                && prize.getStock() != null && prize.getStock() > 0
                && boughtCount < limit
                && prize.getPrice() != null && userPoints >= prize.getPrice();
        vo.setCanBuy(canBuy);
        return vo;
    }
}
