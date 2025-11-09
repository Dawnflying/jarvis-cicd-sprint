package com.company.pm.domain.worktask.repository;

import com.company.pm.infrastructure.persistence.entity.WorkTaskNotificationEntity;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务通知记录仓储接口
 */
public interface WorkTaskNotificationRepository {
    
    /**
     * 根据工作任务ID查询通知记录
     */
    List<WorkTaskNotificationEntity> findByWorkTaskId(Long workTaskId);
    
    /**
     * 查询待发送的通知（未发送且通知时间已到）
     */
    List<WorkTaskNotificationEntity> findPendingNotifications(LocalDateTime beforeTime);
    
    /**
     * 根据接收人ID查询通知记录
     */
    List<WorkTaskNotificationEntity> findByRecipientId(Long recipientId, Boolean sent);
    
    /**
     * 保存通知记录
     */
    WorkTaskNotificationEntity save(WorkTaskNotificationEntity notification);
    
    /**
     * 批量保存通知记录
     */
    List<WorkTaskNotificationEntity> saveAll(List<WorkTaskNotificationEntity> notifications);
    
    /**
     * 更新通知记录
     */
    WorkTaskNotificationEntity update(WorkTaskNotificationEntity notification);
}

