package com.company.pm.domain.ai.model;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI消息领域模型
 */
@Data
public class AiMessage {
    
    private Long id;
    
    private Long userId;
    
    private String messageType;
    
    private String title;
    
    private String content;
    
    private String relatedType;
    
    private Long relatedId;
    
    private String linkUrl;
    
    private Boolean isRead;
    
    private LocalDateTime readAt;
    
    private LocalDateTime createdAt;
}

