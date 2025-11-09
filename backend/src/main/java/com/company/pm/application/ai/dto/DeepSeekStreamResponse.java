package com.company.pm.application.ai.dto;

import lombok.Data;
import java.util.List;

/**
 * DeepSeek API响应（流式）
 */
@Data
public class DeepSeekStreamResponse {
    private String id;
    private String object;
    private Long created;
    private String model;
    private List<Choice> choices;
    
    @Data
    public static class Choice {
        private Integer index;
        private Delta delta;
        private String finish_reason;
        
        @Data
        public static class Delta {
            private String role;
            private String content;
            private List<ToolCall> tool_calls;
            
            @Data
            public static class ToolCall {
                private Integer index;
                private String id;
                private String type;
                private FunctionCall function;
                
                @Data
                public static class FunctionCall {
                    private String name;
                    private String arguments;
                }
            }
        }
    }
}

