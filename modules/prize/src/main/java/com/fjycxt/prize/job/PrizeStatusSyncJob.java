package com.fjycxt.prize.job;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fjycxt.prize.mapper.PrizeMapper;
import com.fjycxt.prize.pojo.entity.PrizeDo;
import com.fjycxt.prize.pojo.enums.PrizeStatusEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.Date;

/**
 * 商品状态同步：把时间驱动的状态变更落到数据库。
 * 读接口仍会按时间惰性计算状态，因此这里延迟 1 秒也不影响用户看到的结果。
 */
@Slf4j
@Component
public class PrizeStatusSyncJob {

    @Resource
    private PrizeMapper prizeMapper;

    @Scheduled(fixedDelay = 10000)
    public void syncStatus() {
        Date now = new Date();
        try {
            // 待发布 -> 抢购中
            prizeMapper.update(new LambdaUpdateWrapper<PrizeDo>()
                    .set(PrizeDo::getStatus, PrizeStatusEnum.ON_SALE.getCode())
                    .set(PrizeDo::getUpdateTime, now)
                    .eq(PrizeDo::getDeleted, 0L)
                    .eq(PrizeDo::getStatus, PrizeStatusEnum.PENDING.getCode())
                    .le(PrizeDo::getPublishTime, now)
                    .gt(PrizeDo::getEndTime, now)
                    .gt(PrizeDo::getStock, 0));
            // 库存耗尽 -> 已售罄
            prizeMapper.update(new LambdaUpdateWrapper<PrizeDo>()
                    .set(PrizeDo::getStatus, PrizeStatusEnum.SOLD_OUT.getCode())
                    .set(PrizeDo::getUpdateTime, now)
                    .eq(PrizeDo::getDeleted, 0L)
                    .in(PrizeDo::getStatus, PrizeStatusEnum.PENDING.getCode(), PrizeStatusEnum.ON_SALE.getCode())
                    .le(PrizeDo::getStock, 0));
            // 到达结束时间 -> 已结束
            prizeMapper.update(new LambdaUpdateWrapper<PrizeDo>()
                    .set(PrizeDo::getStatus, PrizeStatusEnum.ENDED.getCode())
                    .set(PrizeDo::getUpdateTime, now)
                    .eq(PrizeDo::getDeleted, 0L)
                    .in(PrizeDo::getStatus, PrizeStatusEnum.PENDING.getCode(), PrizeStatusEnum.ON_SALE.getCode())
                    .le(PrizeDo::getEndTime, now));
        } catch (Exception e) {
            log.error("商品状态同步失败", e);
        }
    }
}
