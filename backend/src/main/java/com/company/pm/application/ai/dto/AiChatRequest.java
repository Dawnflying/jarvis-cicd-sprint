package com.company.pm.application.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * AI聊天请求
 */
@Data
public class AiChatRequest {

    /**
     * 用户提出的问题
     */
    @NotBlank(message = "问题不能为空")
    private String question;

    /**
     * 会话ID（可选，用于上下文关联）
     */
    private String sessionId;
}
