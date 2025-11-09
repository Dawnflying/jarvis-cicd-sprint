package com.company.pm.domain.developmenttask.repository;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.developmenttask.model.DevelopmentTask;

import java.util.Optional;

public interface DevelopmentTaskRepository {

    /**
     * 分页查询研发子任务
     */
    Page<DevelopmentTask> findTasks(int page, int size, Long requirementId, Long architectId, Long assigneeId, String status);

    /**
     * 根据ID查询
     */
    Optional<DevelopmentTask> findById(Long id);

    /**
     * 保存研发子任务
     */
    DevelopmentTask save(DevelopmentTask task);
}

