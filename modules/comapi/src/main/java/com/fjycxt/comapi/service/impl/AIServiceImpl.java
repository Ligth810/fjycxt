package com.fjycxt.comapi.service.impl;

import com.fjycxt.comapi.pojo.vo.deepseek.ChatRequest;
import com.fjycxt.common.deepseek.DeepSeekConfig;
import com.fjycxt.common.core.enums.AiEnum;
import com.fjycxt.comapi.pojo.dto.deepseek.DeepSeekRequest;
import com.fjycxt.comapi.pojo.vo.deepseek.DeepSeekResponse;
import com.fjycxt.comapi.service.AIService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.List;

@Slf4j
@Service
public class AIServiceImpl implements AIService {

    @Resource
    private DeepSeekConfig config;

    @Resource
    @Qualifier("deepseekWebClient")
    private WebClient deepseekWebClient;

    @Override
    public DeepSeekResponse generateJson(String prompt) {
        // 构建请求体
        DeepSeekRequest request = DeepSeekRequest.builder()
                .model(config.getModel())
                .messages(List.of(
                        DeepSeekRequest.Message.builder().role(AiEnum.SYSTEM.getMsg()).content("你是一个友好、专业的AI助手。请用简洁清晰的语言回答用户问题。").build(),
                        DeepSeekRequest.Message.builder().role(AiEnum.USER.getMsg()).content(prompt).build()
                ))
                .maxTokens(config.getMaxTokens())
                .temperature(config.getTemperature())
                .build();
        // 发送请求并返回完整响应
        DeepSeekResponse response = deepseekWebClient.post()
                .uri(config.getChatEndpoint())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + config.getApiKey())
                .bodyValue(request)
                .retrieve()
                .bodyToMono(DeepSeekResponse.class)
                .block();
        return response;
    }

    @Override
    public String generateMarkdown(String prompt) {
        // 构建请求体
        DeepSeekRequest request = DeepSeekRequest.builder()
                .model(config.getModel())
                .messages(List.of(
                        DeepSeekRequest.Message.builder().role(AiEnum.SYSTEM.getMsg()).content("你是一个友好、专业的AI助手。请用简洁清晰的语言回答用户问题。").build(),
                        DeepSeekRequest.Message.builder().role(AiEnum.USER.getMsg()).content(prompt).build()
                ))
                .maxTokens(config.getMaxTokens())
                .temperature(config.getTemperature())
                .build();
        // 发送请求并处理响应
        return deepseekWebClient.post()
                .uri(config.getChatEndpoint())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + config.getApiKey())
                .bodyValue(request)
                .retrieve()
                .bodyToMono(DeepSeekResponse.class)
                .map(res -> res.getChoices().get(0).getMessage().getContent())
                .block();
    }

    @Override
    public Flux<String> generateStream(String prompt) {
        // 构建请求体
        ChatRequest request = ChatRequest.builder()
                .model(config.getModel())
                .messages(List.of(
                        ChatRequest.Message.builder()
                                .role(AiEnum.SYSTEM.getMsg())
                                .content("""
                                    你是一位专业的房地产市场分析师。请基于用户提供的历史房价数据和预测数据，结合当前中国房地产政策、市场规律和经济形势，对预测结果进行分析评估。\
                                    【分析要求】
                                    1. 请结合当前（2026年）中国房地产政策和经济形势
                                    2. 参考历史价格波动规律，评估预测趋势是否合理
                                    3. 判断预测涨幅是否符合市场预期
                                    4. 给出风险提示和投资建议
                                    5. 请根据分析结果，给出本次房价预测的准确率（单位：%）
                                    6. 请用自然语言，分点清晰地阐述你的分析观点"""
                                )
                                .build(),
                        ChatRequest.Message.builder()
                                .role(AiEnum.USER.getMsg())
                                .content(prompt)
                                .build()
                ))
                .maxTokens(config.getMaxTokens())
                .temperature(config.getTemperature())
                .stream(true)  // 启用流式
                .build();

        // 发送流式请求
        return deepseekWebClient.post()
                .uri(config.getChatEndpoint())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + config.getApiKey())
                .bodyValue(request)
                .retrieve()
                .bodyToFlux(String.class)  // 改为 Flux
                .doOnSubscribe(subscription -> log.info("开始流式响应"))
                .doOnError(error -> log.error("流式响应出错", error))
                .doOnComplete(() -> log.info("流式响应完成"));
    }
}