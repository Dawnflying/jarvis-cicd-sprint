package com.company.pm.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工作任务表实体
 */
@Data
@TableName("work_tasks")
public class WorkTaskEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String taskNumber;
    
    private Long iterationId;
    
    private String taskType;
    
    private String title;
    
    private String description;
    
    private String status;
    
    private Long assigneeId;
    
    private LocalDateTime plannedStartTime;
    
    private LocalDateTime plannedEndTime;
    
    private LocalDateTime actualStartTime;
    
    private LocalDateTime actualEndTime;
    
    private Integer estimatedDuration;
    
    private String priority;
    
    private Long relatedRequirementId;
    
    private Long relatedReviewId;
    
    private Boolean notificationSent;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}

