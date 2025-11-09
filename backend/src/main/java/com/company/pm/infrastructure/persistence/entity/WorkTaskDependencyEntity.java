package com.company.pm.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 任务依赖关系表实体
 */
@Data
@TableName("work_task_dependencies")
public class WorkTaskDependencyEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long taskId;
    
    private Long dependsOnTaskId;
    
    private String dependencyType;
    
    private LocalDateTime createdAt;
}

