package com.fjycxt.comapi.controller;

import com.fjycxt.common.deepseek.DeepSeekConfig;
import com.fjycxt.comapi.pojo.vo.deepseek.DeepSeekResponse;
import com.fjycxt.comapi.service.AIService;
import io.github.pigmesh.ai.deepseek.core.DeepSeekClient;
import io.github.pigmesh.ai.deepseek.core.chat.ChatCompletionRequest;
import io.github.pigmesh.ai.deepseek.core.chat.ChatCompletionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;
import java.time.Duration;

@RestController
@RequestMapping("/deepseek")
@Tag(name = "deepseek对话接口")
public class ChatController {

    @Autowired
    private DeepSeekClient deepSeekClient;

    @Autowired
    private AIService aiService;

    @Autowired
    private DeepSeekConfig config;

    @PostMapping("/chatJson")
    @Operation(summary = "生成Json格式文本")
    public DeepSeekResponse generateJson(String request) {
        return aiService.generateJson(request);
    }

    @PostMapping("/ChatMD")
    @Operation(summary = "生成Markdown格式文本")
    public String generateMarkdown(String request) {
        return aiService.generateMarkdown(request);
    }

    @GetMapping(value = "/ChatStream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "流式生成对话响应")
    @Parameters({
            @Parameter(name = "prompt", description = "对话内容", required = true)
    })
    public Flux<ServerSentEvent<String>> generateStream(@Valid @NotBlank(message = "内容不能为空") String prompt) {
        return aiService.generateStream(prompt)
                .map(content -> ServerSentEvent.<String>builder()
                        .data(content)
                        .event("message")
                        .build())
                .concatWith(Flux.just(ServerSentEvent.<String>builder()
                        .event("complete")
                        .data("[DONE]")
                        .build()));
    }

    @PostMapping(value = "/chatStream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "生成流式对话")
    public Flux<ChatCompletionResponse> chatAdvanced(String prompt) {
        ChatCompletionRequest request = ChatCompletionRequest.builder()
                .model(config.getModel())
                .addSystemMessage("你是一位专业的房地产市场分析师。请基于用户提供的历史房价数据和预测数据，结合当前中国房地产政策、市场规律和经济形势，对预测结果进行分析评估。" +
                        "【分析要求】\n" +
                        "1. 请结合当前（2026年）中国房地产政策和经济形势\n" +
                        "2. 参考历史价格波动规律，评估预测趋势是否合理\n" +
                        "3. 判断预测涨幅是否符合市场预期\n" +
                        "4. 给出风险提示和投资建议\n" +
                        "5. 请根据分析结果，给出本次房价预测的准确率（单位：%）\n" +
                        "6. 请用自然语言，分点清晰地阐述你的分析观点")
                .addUserMessage(prompt.trim())
                .maxTokens(config.getMaxTokens())
                .temperature(config.getTemperature())
//                .reasoningEffort("none")  //("none/low/high/max")(none 表示关闭思考模式)
                .stream(true)
                .build();
        return deepSeekClient.chatFluxCompletion(request)
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(Duration.ofMinutes(10));
    }
}