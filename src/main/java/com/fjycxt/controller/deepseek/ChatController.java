package com.fjycxt.controller.deepseek;

import com.fjycxt.pojo.Vo.deepseek.DeepSeekResponse;
import com.fjycxt.service.AIService;
import io.github.pigmesh.ai.deepseek.core.DeepSeekClient;
import io.github.pigmesh.ai.deepseek.core.chat.ChatCompletionModel;
import io.github.pigmesh.ai.deepseek.core.chat.ChatCompletionRequest;
import io.github.pigmesh.ai.deepseek.core.chat.ChatCompletionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/deepseek")
@Tag(name = "deepseek对话接口")
public class ChatController {

    @Autowired
    private DeepSeekClient deepSeekClient;

    @Autowired
    private AIService aiService;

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

    //必须使用官方API
    @PostMapping(value = "/chatStream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "生成流式对话")
    public Flux<ChatCompletionResponse> chatAdvanced(String prompt) {
        ChatCompletionRequest request = ChatCompletionRequest.builder()
                // 模型选择，支持 DEEPSEEK_CHAT、DEEPSEEK_REASONER 等
                .model(ChatCompletionModel.DEEPSEEK_REASONER)
                .addAssistantMessage("你是一个友好、专业的AI助手。请用简洁清晰的语言回答用户问题。")
                .addUserMessage(prompt)
                .maxTokens(1000)
                .build();
        return deepSeekClient.chatFluxCompletion(request);
    }
//    public Flux<ChatCompletionResponse> chat(String prompt) {
//        return deepSeekClient.chatFluxCompletion(prompt);
//    }
}