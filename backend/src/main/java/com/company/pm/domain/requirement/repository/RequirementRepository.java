package com.company.pm.domain.requirement.repository;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.requirement.model.Requirement;

import java.util.Optional;

public interface RequirementRepository {

    Page<Requirement> findRequirements(int page, int size, String status, String type, String priority, String workflowType, Long iterationId);

    Optional<Requirement> findById(Long id);

    /**
     * 保存需求
     */
    Requirement save(Requirement requirement);
}
