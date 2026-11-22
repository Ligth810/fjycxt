package com.fjycxt.prize.mq.consumer;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fjycxt.prize.mapper.PrizeMapper;
import com.fjycxt.prize.pojo.entity.PrizeDo;
import com.fjycxt.prize.pojo.enums.PrizeStatusEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;
import java.util.Date;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = "fjycxt-prize-topic",
        selectorExpression = "prizeReduce",
        consumerGroup = "fjycxt-prizeReduce-consumer"
)
public class PrizeReduceConsumer implements RocketMQListener<String> {

    @Resource
    private PrizeMapper prizeMapper;

    @Override
    public void onMessage(String message) {
        log.info("收到库存减减消息: {}", message);
        try {
            Date now = new Date();
            Long prizeId = JSON.parseObject(message, Long.class);
            // 扣减库存并累加已售数量，库存减到 0 时同步置为已售罄
            prizeMapper.update(new LambdaUpdateWrapper<PrizeDo>()
                    .setSql("status = CASE WHEN stock = 1 THEN 2 ELSE status END")
                    .setSql("sold_count = sold_count + 1")
                    .setSql("stock = stock - 1")
                    .set(PrizeDo::getUpdateTime, now)
                    .eq(PrizeDo::getId, prizeId)
                    .eq(PrizeDo::getDeleted, 0L)
                    .in(PrizeDo::getStatus, PrizeStatusEnum.PENDING.getCode(), PrizeStatusEnum.ON_SALE.getCode())
                    .le(PrizeDo::getPublishTime, now)
                    .gt(PrizeDo::getEndTime, now)
                    .gt(PrizeDo::getStock, 0));
            log.info("库存 {} 扣减成功", prizeId);
        } catch (Exception e) {
            log.error("处理库存减减消息失败: {}", message, e);
            // 抛出异常让 RocketMQ 重试（默认重试16次）
            throw new RuntimeException("处理库存减减消息失败", e);
        }
    }
}
