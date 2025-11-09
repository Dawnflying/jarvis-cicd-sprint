package com.company.pm.domain.release.repository;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.release.model.ReleasePlan;

import java.util.Optional;

/**
 * 发布计划仓储接口
 */
public interface ReleasePlanRepository {
    
    /**
     * 分页查询发布计划
     */
    Page<ReleasePlan> findReleasePlans(int page, int size, Long iterationId, String releaseType, String status);
    
    /**
     * 根据ID查询发布计划
     */
    Optional<ReleasePlan> findById(Long id);

    /**
     * 保存发布计划
     */
    ReleasePlan save(ReleasePlan releasePlan);
}

