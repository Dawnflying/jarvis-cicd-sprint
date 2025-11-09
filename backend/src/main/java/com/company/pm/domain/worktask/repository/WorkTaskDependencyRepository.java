package com.company.pm.domain.worktask.repository;

import com.company.pm.domain.worktask.model.WorkTaskDependency;

import java.util.List;

/**
 * 任务依赖关系仓储接口
 */
public interface WorkTaskDependencyRepository {
    
    /**
     * 根据任务ID查询依赖关系
     */
    List<WorkTaskDependency> findByTaskId(Long taskId);
    
    /**
     * 根据依赖的任务ID查询依赖关系（反向查询）
     */
    List<WorkTaskDependency> findByDependsOnTaskId(Long dependsOnTaskId);
    
    /**
     * 保存依赖关系
     */
    WorkTaskDependency save(WorkTaskDependency dependency);
    
    /**
     * 批量保存依赖关系
     */
    List<WorkTaskDependency> saveAll(List<WorkTaskDependency> dependencies);
    
    /**
     * 删除依赖关系
     */
    void deleteById(Long id);
    
    /**
     * 根据任务ID删除所有依赖关系
     */
    void deleteByTaskId(Long taskId);
}

