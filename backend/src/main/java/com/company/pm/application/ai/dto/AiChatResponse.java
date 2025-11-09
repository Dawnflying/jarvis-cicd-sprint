package com.company.pm.application.ai.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI聊天响应
 */
@Data
@Builder
public class AiChatResponse {

    /**
     * AI的回答
     */
    private String answer;

    /**
     * 响应时间
     */
    private LocalDateTime timestamp;

    /**
     * 相关建议（引导用户继续提问）
     */
    private List<String> suggestions;
}
