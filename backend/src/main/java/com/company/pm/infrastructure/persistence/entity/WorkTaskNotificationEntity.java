package com.company.pm.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 任务通知记录表实体
 */
@Data
@TableName("work_task_notifications")
public class WorkTaskNotificationEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long workTaskId;
    
    private String notificationType;
    
    private LocalDateTime notificationTime;
    
    private Long recipientId;
    
    private Boolean sent;
    
    private LocalDateTime sentAt;
    
    private String message;
    
    private LocalDateTime createdAt;
}

