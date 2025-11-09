package com.company.pm.domain.worktask.repository;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.worktask.model.WorkTask;

import java.util.List;
import java.util.Optional;

/**
 * 工作任务仓储接口
 */
public interface WorkTaskRepository {
    
    /**
     * 分页查询工作任务
     */
    Page<WorkTask> findTasks(int page, int size, Long iterationId, String taskType, String status, Long assigneeId);
    
    /**
     * 根据ID查询工作任务
     */
    Optional<WorkTask> findById(Long id);
    
    /**
     * 根据迭代ID查询所有工作任务
     */
    List<WorkTask> findByIterationId(Long iterationId);
    
    /**
     * 保存工作任务
     */
    WorkTask save(WorkTask task);
    
    /**
     * 批量保存工作任务
     */
    List<WorkTask> saveAll(List<WorkTask> tasks);
    
    /**
     * 删除工作任务
     */
    void deleteById(Long id);
}

