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
                                .content("你是一个友好、专业的AI助手。请用简洁清晰的语言回答用户问题。")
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