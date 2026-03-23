package com.fjycxt.service.impl;

import com.fjycxt.common.deepseek.DeepSeekConfig;
import com.fjycxt.pojo.Dto.deepseek.DeepSeekRequest;
import com.fjycxt.pojo.Vo.deepseek.DeepSeekResponse;
import com.fjycxt.service.AIService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.List;

@Slf4j
@Service
public class AIServiceImpl implements AIService {

    @Resource
    private DeepSeekConfig config;

    @Resource
    private WebClient webClient;

    @Override
    public DeepSeekResponse generateJson(String prompt) {
        // 构建请求体
        DeepSeekRequest request = DeepSeekRequest.builder()
                .model("deepseek-chat")
                .messages(List.of(
                        DeepSeekRequest.Message.builder().role("system").content("You are a helpful assistant.").build(),
                        DeepSeekRequest.Message.builder().role("user").content(prompt).build()
                ))
                .temperature(0.7)
                .build();

        // 发送请求并返回完整响应
        DeepSeekResponse response = webClient.post()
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
                .model("deepseek-chat")
                .messages(List.of(
                        DeepSeekRequest.Message.builder().role("system").content("You are a helpful assistant.").build(),
                        DeepSeekRequest.Message.builder().role("user").content(prompt).build()
                ))
                .temperature(0.7)
                .build();

        // 发送请求并处理响应
        return webClient.post()
                .uri(config.getChatEndpoint())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + config.getApiKey())
                .bodyValue(request)
                .retrieve()
                .bodyToMono(DeepSeekResponse.class)
                .map(res -> res.getChoices().get(0).getMessage().getContent())
                .block();
    }
}