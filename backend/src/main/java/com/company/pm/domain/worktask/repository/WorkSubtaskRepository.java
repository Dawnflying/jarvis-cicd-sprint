package com.company.pm.domain.worktask.repository;

import com.company.pm.domain.worktask.model.WorkSubtask;

import java.util.List;
import java.util.Optional;

/**
 * 子任务仓储接口
 */
public interface WorkSubtaskRepository {
    
    /**
     * 根据工作任务ID查询子任务列表
     */
    List<WorkSubtask> findByWorkTaskId(Long workTaskId);
    
    /**
     * 根据ID查询子任务
     */
    Optional<WorkSubtask> findById(Long id);
    
    /**
     * 保存子任务
     */
    WorkSubtask save(WorkSubtask subtask);
    
    /**
     * 删除子任务
     */
    void deleteById(Long id);
    
    /**
     * 根据工作任务ID删除所有子任务
     */
    void deleteByWorkTaskId(Long workTaskId);
}

