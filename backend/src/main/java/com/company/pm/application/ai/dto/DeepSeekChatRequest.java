package com.company.pm.application.ai.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * DeepSeek API请求
 */
@Data
public class DeepSeekChatRequest {
    private String model;
    private List<Message> messages;
    private Double temperature;
    private Integer max_tokens;
    private Boolean stream;
    private List<Tool> tools;
    
    @Data
    public static class Message {
        private String role; // system, user, assistant, tool
        private String content;
        private String name; // tool调用时的工具名称
        private List<ToolCall> tool_calls; // assistant消息中的工具调用
        
        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
    
    @Data
    public static class Tool {
        private String type = "function";
        private Function function;
        
        @Data
        public static class Function {
            private String name;
            private String description;
            private Map<String, Object> parameters; // JSON Schema格式
        }
    }
    
    @Data
    public static class ToolCall {
        private String id;
        private String type = "function";
        private FunctionCall function;
        
        @Data
        public static class FunctionCall {
            private String name;
            private String arguments; // JSON字符串
        }
    }
}

