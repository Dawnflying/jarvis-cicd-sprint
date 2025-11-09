package com.company.pm.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 子任务表实体
 */
@Data
@TableName("work_subtasks")
public class WorkSubtaskEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String subtaskNumber;
    
    private Long workTaskId;
    
    private String title;
    
    private String description;
    
    private String status;
    
    private Long assigneeId;
    
    private LocalDateTime plannedStartTime;
    
    private LocalDateTime plannedEndTime;
    
    private LocalDateTime actualStartTime;
    
    private LocalDateTime actualEndTime;
    
    private Integer estimatedDuration;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}

