package com.company.pm.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.developmenttask.model.DevelopmentTask;
import com.company.pm.domain.developmenttask.repository.DevelopmentTaskRepository;
import com.company.pm.infrastructure.persistence.entity.DevelopmentTaskEntity;
import com.company.pm.infrastructure.persistence.mapper.DevelopmentTaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MybatisDevelopmentTaskRepository implements DevelopmentTaskRepository {

    private final DevelopmentTaskMapper taskMapper;

    @Override
    public Page<DevelopmentTask> findTasks(int page, int size, Long requirementId, Long architectId, Long assigneeId, String status) {
        Page<DevelopmentTaskEntity> entityPage = taskMapper.selectPage(
            new Page<>(page, size),
            buildQuery(requirementId, architectId, assigneeId, status)
        );
        Page<DevelopmentTask> domainPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        domainPage.setRecords(entityPage.getRecords().stream().map(this::toDomain).toList());
        return domainPage;
    }

    @Override
    public Optional<DevelopmentTask> findById(Long id) {
        return Optional.ofNullable(taskMapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public DevelopmentTask save(DevelopmentTask task) {
        DevelopmentTaskEntity entity = toEntity(task);
        if (entity.getId() == null) {
            taskMapper.insert(entity);
            task.setId(entity.getId());
        } else {
            taskMapper.updateById(entity);
        }
        return task;
    }

    private LambdaQueryWrapper<DevelopmentTaskEntity> buildQuery(Long requirementId, Long architectId, Long assigneeId, String status) {
        LambdaQueryWrapper<DevelopmentTaskEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(DevelopmentTaskEntity::getCreatedAt);
        if (requirementId != null) {
            wrapper.eq(DevelopmentTaskEntity::getRequirementId, requirementId);
        }
        if (architectId != null) {
            wrapper.eq(DevelopmentTaskEntity::getArchitectId, architectId);
        }
        if (assigneeId != null) {
            wrapper.eq(DevelopmentTaskEntity::getAssigneeId, assigneeId);
        }
        if (status != null && !status.isBlank()) {
            wrapper.eq(DevelopmentTaskEntity::getStatus, status);
        }
        return wrapper;
    }

    private DevelopmentTask toDomain(DevelopmentTaskEntity entity) {
        DevelopmentTask task = new DevelopmentTask();
        task.setId(entity.getId());
        task.setTaskNumber(entity.getTaskNumber());
        task.setRequirementId(entity.getRequirementId());
        task.setTitle(entity.getTitle());
        task.setDescription(entity.getDescription());
        task.setStatus(entity.getStatus());
        task.setPriority(entity.getPriority());
        task.setArchitectId(entity.getArchitectId());
        task.setAssigneeId(entity.getAssigneeId());
        task.setAssigneeType(entity.getAssigneeType());
        task.setEstimatedWorkload(entity.getEstimatedWorkload());
        task.setActualWorkload(entity.getActualWorkload());
        task.setTechnicalDesignUrl(entity.getTechnicalDesignUrl());
        task.setCodeBranchId(entity.getCodeBranchId());
        task.setReviewId(entity.getReviewId());
        task.setStartDate(entity.getStartDate());
        task.setEndDate(entity.getEndDate());
        task.setCompletedAt(entity.getCompletedAt());
        task.setCreatedAt(entity.getCreatedAt());
        task.setUpdatedAt(entity.getUpdatedAt());
        return task;
    }

    private DevelopmentTaskEntity toEntity(DevelopmentTask task) {
        DevelopmentTaskEntity entity = new DevelopmentTaskEntity();
        entity.setId(task.getId());
        entity.setTaskNumber(task.getTaskNumber());
        entity.setRequirementId(task.getRequirementId());
        entity.setTitle(task.getTitle());
        entity.setDescription(task.getDescription());
        entity.setStatus(task.getStatus());
        entity.setPriority(task.getPriority());
        entity.setArchitectId(task.getArchitectId());
        entity.setAssigneeId(task.getAssigneeId());
        entity.setAssigneeType(task.getAssigneeType());
        entity.setEstimatedWorkload(task.getEstimatedWorkload());
        entity.setActualWorkload(task.getActualWorkload());
        entity.setTechnicalDesignUrl(task.getTechnicalDesignUrl());
        entity.setCodeBranchId(task.getCodeBranchId());
        entity.setReviewId(task.getReviewId());
        entity.setStartDate(task.getStartDate());
        entity.setEndDate(task.getEndDate());
        entity.setCompletedAt(task.getCompletedAt());
        entity.setCreatedAt(task.getCreatedAt());
        entity.setUpdatedAt(task.getUpdatedAt());
        return entity;
    }
}

