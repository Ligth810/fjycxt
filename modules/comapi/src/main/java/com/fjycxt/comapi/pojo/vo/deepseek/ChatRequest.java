package com.fjycxt.comapi.pojo.vo.deepseek;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class ChatRequest {

    @Schema(description = "模型名称")
    private String model;

    @Schema(description = "消息列表")
    private List<Message> messages;

    @Schema(description = "温度")
    private Double temperature;

    @Schema(description = "最大令牌数")
    private Integer maxTokens;

    @Schema(description = "是否流式输出")
    private Boolean stream;

    @Data
    @Builder
    public static class Message {

        @Schema(description = "角色")
        private String role;

        @Schema(description = "内容")
        private String content;
    }
}