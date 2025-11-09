package com.company.pm.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.pm.domain.ai.model.AiMessage;
import com.company.pm.domain.ai.repository.AiMessageRepository;
import com.company.pm.infrastructure.persistence.entity.AiMessageEntity;
import com.company.pm.infrastructure.persistence.mapper.AiMessageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * AI消息仓储实现
 */
@Repository
@RequiredArgsConstructor
public class MybatisAiMessageRepository implements AiMessageRepository {
    
    private final AiMessageMapper aiMessageMapper;
    
    @Override
    public AiMessage save(AiMessage message) {
        AiMessageEntity entity = toEntity(message);
        if (entity.getId() == null) {
            aiMessageMapper.insert(entity);
        } else {
            aiMessageMapper.updateById(entity);
        }
        return toDomain(entity);
    }
    
    @Override
    public Optional<AiMessage> findById(Long id) {
        return Optional.ofNullable(aiMessageMapper.selectById(id))
            .map(this::toDomain);
    }
    
    @Override
    public List<AiMessage> findUnreadByUserId(Long userId) {
        LambdaQueryWrapper<AiMessageEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiMessageEntity::getUserId, userId)
            .eq(AiMessageEntity::getIsRead, false)
            .orderByDesc(AiMessageEntity::getCreatedAt);
        return aiMessageMapper.selectList(wrapper).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<AiMessage> findByUserId(Long userId, int limit) {
        LambdaQueryWrapper<AiMessageEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiMessageEntity::getUserId, userId)
            .orderByDesc(AiMessageEntity::getCreatedAt)
            .last("LIMIT " + limit);
        return aiMessageMapper.selectList(wrapper).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }
    
    @Override
    public void markAsRead(Long id) {
        AiMessageEntity entity = aiMessageMapper.selectById(id);
        if (entity != null) {
            entity.setIsRead(true);
            entity.setReadAt(java.time.LocalDateTime.now());
            aiMessageMapper.updateById(entity);
        }
    }
    
    @Override
    public void markAllAsRead(Long userId) {
        LambdaQueryWrapper<AiMessageEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiMessageEntity::getUserId, userId)
            .eq(AiMessageEntity::getIsRead, false);
        List<AiMessageEntity> entities = aiMessageMapper.selectList(wrapper);
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        for (AiMessageEntity entity : entities) {
            entity.setIsRead(true);
            entity.setReadAt(now);
            aiMessageMapper.updateById(entity);
        }
    }
    
    private AiMessage toDomain(AiMessageEntity entity) {
        AiMessage message = new AiMessage();
        message.setId(entity.getId());
        message.setUserId(entity.getUserId());
        message.setMessageType(entity.getMessageType());
        message.setTitle(entity.getTitle());
        message.setContent(entity.getContent());
        message.setRelatedType(entity.getRelatedType());
        message.setRelatedId(entity.getRelatedId());
        message.setLinkUrl(entity.getLinkUrl());
        message.setIsRead(entity.getIsRead());
        message.setReadAt(entity.getReadAt());
        message.setCreatedAt(entity.getCreatedAt());
        return message;
    }
    
    private AiMessageEntity toEntity(AiMessage message) {
        AiMessageEntity entity = new AiMessageEntity();
        entity.setId(message.getId());
        entity.setUserId(message.getUserId());
        entity.setMessageType(message.getMessageType());
        entity.setTitle(message.getTitle());
        entity.setContent(message.getContent());
        entity.setRelatedType(message.getRelatedType());
        entity.setRelatedId(message.getRelatedId());
        entity.setLinkUrl(message.getLinkUrl());
        entity.setIsRead(message.getIsRead());
        entity.setReadAt(message.getReadAt());
        entity.setCreatedAt(message.getCreatedAt());
        return entity;
    }
}

