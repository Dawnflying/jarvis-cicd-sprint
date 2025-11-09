package com.company.pm.application.worktask.config;

import com.company.pm.domain.worktask.model.TaskType;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 工作任务流DAG配置
 */
@Component
@Data
public class WorkTaskDAGConfig {
    
    /**
     * 获取标准任务流顺序
     */
    public TaskType[] getStandardWorkflow() {
        return TaskType.getStandardWorkflow();
    }
    
    /**
     * 获取任务依赖关系配置
     * key: 任务类型代码, value: 依赖的任务类型代码列表
     */
    public Map<String, List<String>> getDependencyConfig() {
        Map<String, List<String>> config = new HashMap<>();
        
        TaskType[] workflow = getStandardWorkflow();
        for (int i = 1; i < workflow.length; i++) {
            String currentTaskType = workflow[i].getCode();
            String previousTaskType = workflow[i - 1].getCode();
            config.put(currentTaskType, Collections.singletonList(previousTaskType));
        }
        
        return config;
    }
    
    /**
     * 获取任务类型的默认时长（小时）
     */
    public int getDefaultDuration(String taskTypeCode) {
        try {
            TaskType taskType = TaskType.fromCode(taskTypeCode);
            return taskType.getDefaultDurationHours();
        } catch (IllegalArgumentException e) {
            return 2; // 默认2小时
        }
    }
    
    /**
     * 获取任务类型的默认角色
     */
    public String getDefaultRole(String taskTypeCode) {
        try {
            TaskType taskType = TaskType.fromCode(taskTypeCode);
            return taskType.getDefaultRole();
        } catch (IllegalArgumentException e) {
            return "developer"; // 默认开发者
        }
    }
}

