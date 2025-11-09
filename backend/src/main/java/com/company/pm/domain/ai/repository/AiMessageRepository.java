package com.company.pm.domain.ai.repository;

import com.company.pm.domain.ai.model.AiMessage;

import java.util.List;
import java.util.Optional;

/**
 * AI消息仓储接口
 */
public interface AiMessageRepository {
    
    /**
     * 保存AI消息
     */
    AiMessage save(AiMessage message);
    
    /**
     * 根据ID查询
     */
    Optional<AiMessage> findById(Long id);
    
    /**
     * 查询用户未读消息
     */
    List<AiMessage> findUnreadByUserId(Long userId);
    
    /**
     * 查询用户所有消息（按时间倒序）
     */
    List<AiMessage> findByUserId(Long userId, int limit);
    
    /**
     * 标记消息为已读
     */
    void markAsRead(Long id);
    
    /**
     * 标记用户所有消息为已读
     */
    void markAllAsRead(Long userId);
}

