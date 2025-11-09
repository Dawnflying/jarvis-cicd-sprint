package com.company.pm.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI消息通知表实体
 */
@Data
@TableName("ai_messages")
public class AiMessageEntity {
    
    @TableId(type = IdType.AUTO)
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

