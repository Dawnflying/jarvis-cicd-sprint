package com.company.pm.domain.worktask.model;

import lombok.Data;

/**
 * 任务依赖关系值对象
 */
@Data
public class WorkTaskDependency {
    
    /**
     * 依赖关系ID
     */
    private Long id;
    
    /**
     * 任务ID
     */
    private Long taskId;
    
    /**
     * 依赖的任务ID
     */
    private Long dependsOnTaskId;
    
    /**
     * 依赖类型: finish_to_start-完成到开始, start_to_start-开始到开始
     */
    private String dependencyType;
    
    /**
     * 创建时间
     */
    private java.time.LocalDateTime createdAt;
    
    /**
     * 检查依赖是否满足
     * @param dependsOnTask 依赖的任务
     * @return true-依赖满足，false-依赖不满足
     */
    public boolean isSatisfied(WorkTask dependsOnTask) {
        if (dependsOnTask == null) {
            return false;
        }
        
        if ("finish_to_start".equals(this.dependencyType)) {
            // 完成到开始：依赖任务必须已完成
            return "completed".equals(dependsOnTask.getStatus());
        } else if ("start_to_start".equals(this.dependencyType)) {
            // 开始到开始：依赖任务必须已开始或已完成
            return "in_progress".equals(dependsOnTask.getStatus()) 
                || "completed".equals(dependsOnTask.getStatus());
        }
        
        return false;
    }
}

