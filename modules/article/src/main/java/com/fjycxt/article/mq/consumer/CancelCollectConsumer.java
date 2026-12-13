package com.fjycxt.article.mq.consumer;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fjycxt.article.mapper.ArticleMapper;
import com.fjycxt.article.entity.ArticleDo;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = "fjycxt-like-topic",
        selectorExpression = "cancelCollect",
        consumerGroup = "fjycxt-cancelCollect-consumer"
)
public class CancelCollectConsumer implements RocketMQListener<String> {

    @Resource
    private ArticleMapper articleMapper;

    @Override
    public void onMessage(String message) {
        log.info("收到取消收藏消息: {}", message);
        try {
            Long articleId = JSON.parseObject(message, Long.class);
            articleMapper.update(new LambdaUpdateWrapper<ArticleDo>()
                    .eq(ArticleDo::getId, articleId)
                    .setSql("collect_count = collect_count - 1"));
            log.info("文章 {} 取消收藏成功", articleId);
        } catch (Exception e) {
            log.error("处理取消收藏消息失败: {}", message, e);
            // 抛出异常让 RocketMQ 重试（默认重试16次）
            throw new RuntimeException("处理取消收藏消息失败", e);
        }
    }
}
