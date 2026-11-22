package com.fjycxt.prize.mq.consumer;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson2.JSON;
import com.fjycxt.prize.mapper.PrizeOrderMapper;
import com.fjycxt.prize.mq.message.AddPrizeOrderMessage;
import com.fjycxt.prize.pojo.entity.PrizeOrderDo;
import com.fjycxt.prize.pojo.enums.OrderStatusEnum;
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
        selectorExpression = "AddPrizeOrder",
        consumerGroup = "fjycxt-AddPrizeOrder-consumer"
)
public class AddPrizeOrderConsumer implements RocketMQListener<String> {

    @Resource
    private PrizeOrderMapper prizeOrderMapper;

    @Override
    public void onMessage(String message) {
        AddPrizeOrderMessage msg = JSON.parseObject(message, AddPrizeOrderMessage.class);
        PrizeOrderDo order = new PrizeOrderDo();
        order.setOrderNo("PO" + IdUtil.fastSimpleUUID());
        order.setPrizeId(msg.getPrizeId());
        order.setUserId(msg.getUserId());
        order.setPoints(msg.getPrice());
        order.setStatus(OrderStatusEnum.PURCHASED.getCode());
        order.setCreateTime(new Date());
        order.setUpdateTime(new Date());
        prizeOrderMapper.insert(order);
    }
}
