package com.company.pm.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.worktask.model.WorkTask;
import com.company.pm.domain.worktask.repository.WorkTaskRepository;
import com.company.pm.infrastructure.persistence.entity.WorkTaskEntity;
import com.company.pm.infrastructure.persistence.mapper.WorkTaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class MybatisWorkTaskRepository implements WorkTaskRepository {

    private final WorkTaskMapper workTaskMapper;

    @Override
    public Page<WorkTask> findTasks(int page, int size, Long iterationId, String taskType, String status, Long assigneeId) {
        LambdaQueryWrapper<WorkTaskEntity> wrapper = new LambdaQueryWrapper<>();
        if (iterationId != null) {
            wrapper.eq(WorkTaskEntity::getIterationId, iterationId);
        }
        if (taskType != null && !taskType.isBlank()) {
            wrapper.eq(WorkTaskEntity::getTaskType, taskType);
        }
        if (status != null && !status.isBlank()) {
            wrapper.eq(WorkTaskEntity::getStatus, status);
        }
        if (assigneeId != null) {
            wrapper.eq(WorkTaskEntity::getAssigneeId, assigneeId);
        }
        wrapper.orderByAsc(WorkTaskEntity::getPlannedStartTime);
        
        Page<WorkTaskEntity> entityPage = workTaskMapper.selectPage(new Page<>(page, size), wrapper);
        Page<WorkTask> domainPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        domainPage.setRecords(entityPage.getRecords().stream().map(this::toDomain).collect(Collectors.toList()));
        return domainPage;
    }

    @Override
    public Optional<WorkTask> findById(Long id) {
        return Optional.ofNullable(workTaskMapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public List<WorkTask> findByIterationId(Long iterationId) {
        LambdaQueryWrapper<WorkTaskEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkTaskEntity::getIterationId, iterationId);
        wrapper.orderByAsc(WorkTaskEntity::getPlannedStartTime);
        return workTaskMapper.selectList(wrapper).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public WorkTask save(WorkTask task) {
        WorkTaskEntity entity = toEntity(task);
        if (entity.getId() == null) {
            workTaskMapper.insert(entity);
            task.setId(entity.getId());
        } else {
            workTaskMapper.updateById(entity);
        }
        return task;
    }

    @Override
    public List<WorkTask> saveAll(List<WorkTask> tasks) {
        return tasks.stream().map(this::save).collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        workTaskMapper.deleteById(id);
    }

    private WorkTask toDomain(WorkTaskEntity entity) {
        WorkTask task = new WorkTask();
        task.setId(entity.getId());
        task.setTaskNumber(entity.getTaskNumber());
        task.setIterationId(entity.getIterationId());
        task.setTaskType(entity.getTaskType());
        task.setTitle(entity.getTitle());
        task.setDescription(entity.getDescription());
        task.setStatus(entity.getStatus());
        task.setAssigneeId(entity.getAssigneeId());
        task.setPlannedStartTime(entity.getPlannedStartTime());
        task.setPlannedEndTime(entity.getPlannedEndTime());
        task.setActualStartTime(entity.getActualStartTime());
        task.setActualEndTime(entity.getActualEndTime());
        task.setEstimatedDuration(entity.getEstimatedDuration());
        task.setPriority(entity.getPriority());
        task.setRelatedRequirementId(entity.getRelatedRequirementId());
        task.setRelatedReviewId(entity.getRelatedReviewId());
        task.setNotificationSent(entity.getNotificationSent());
        task.setCreatedAt(entity.getCreatedAt());
        task.setUpdatedAt(entity.getUpdatedAt());
        return task;
    }

    private WorkTaskEntity toEntity(WorkTask task) {
        WorkTaskEntity entity = new WorkTaskEntity();
        entity.setId(task.getId());
        entity.setTaskNumber(task.getTaskNumber());
        entity.setIterationId(task.getIterationId());
        entity.setTaskType(task.getTaskType());
        entity.setTitle(task.getTitle());
        entity.setDescription(task.getDescription());
        entity.setStatus(task.getStatus());
        entity.setAssigneeId(task.getAssigneeId());
        entity.setPlannedStartTime(task.getPlannedStartTime());
        entity.setPlannedEndTime(task.getPlannedEndTime());
        entity.setActualStartTime(task.getActualStartTime());
        entity.setActualEndTime(task.getActualEndTime());
        entity.setEstimatedDuration(task.getEstimatedDuration());
        entity.setPriority(task.getPriority());
        entity.setRelatedRequirementId(task.getRelatedRequirementId());
        entity.setRelatedReviewId(task.getRelatedReviewId());
        entity.setNotificationSent(task.getNotificationSent());
        entity.setCreatedAt(task.getCreatedAt());
        entity.setUpdatedAt(task.getUpdatedAt());
        return entity;
    }
}

