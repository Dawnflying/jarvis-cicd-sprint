package com.company.pm.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.pm.domain.worktask.model.WorkSubtask;
import com.company.pm.domain.worktask.repository.WorkSubtaskRepository;
import com.company.pm.infrastructure.persistence.entity.WorkSubtaskEntity;
import com.company.pm.infrastructure.persistence.mapper.WorkSubtaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class MybatisWorkSubtaskRepository implements WorkSubtaskRepository {

    private final WorkSubtaskMapper workSubtaskMapper;

    @Override
    public List<WorkSubtask> findByWorkTaskId(Long workTaskId) {
        LambdaQueryWrapper<WorkSubtaskEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkSubtaskEntity::getWorkTaskId, workTaskId);
        wrapper.orderByAsc(WorkSubtaskEntity::getPlannedStartTime);
        return workSubtaskMapper.selectList(wrapper).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public Optional<WorkSubtask> findById(Long id) {
        return Optional.ofNullable(workSubtaskMapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public WorkSubtask save(WorkSubtask subtask) {
        WorkSubtaskEntity entity = toEntity(subtask);
        if (entity.getId() == null) {
            workSubtaskMapper.insert(entity);
            subtask.setId(entity.getId());
        } else {
            workSubtaskMapper.updateById(entity);
        }
        return subtask;
    }

    @Override
    public void deleteById(Long id) {
        workSubtaskMapper.deleteById(id);
    }

    @Override
    public void deleteByWorkTaskId(Long workTaskId) {
        LambdaQueryWrapper<WorkSubtaskEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkSubtaskEntity::getWorkTaskId, workTaskId);
        workSubtaskMapper.delete(wrapper);
    }

    private WorkSubtask toDomain(WorkSubtaskEntity entity) {
        WorkSubtask subtask = new WorkSubtask();
        subtask.setId(entity.getId());
        subtask.setSubtaskNumber(entity.getSubtaskNumber());
        subtask.setWorkTaskId(entity.getWorkTaskId());
        subtask.setTitle(entity.getTitle());
        subtask.setDescription(entity.getDescription());
        subtask.setStatus(entity.getStatus());
        subtask.setAssigneeId(entity.getAssigneeId());
        subtask.setPlannedStartTime(entity.getPlannedStartTime());
        subtask.setPlannedEndTime(entity.getPlannedEndTime());
        subtask.setActualStartTime(entity.getActualStartTime());
        subtask.setActualEndTime(entity.getActualEndTime());
        subtask.setEstimatedDuration(entity.getEstimatedDuration());
        subtask.setCreatedAt(entity.getCreatedAt());
        subtask.setUpdatedAt(entity.getUpdatedAt());
        return subtask;
    }

    private WorkSubtaskEntity toEntity(WorkSubtask subtask) {
        WorkSubtaskEntity entity = new WorkSubtaskEntity();
        entity.setId(subtask.getId());
        entity.setSubtaskNumber(subtask.getSubtaskNumber());
        entity.setWorkTaskId(subtask.getWorkTaskId());
        entity.setTitle(subtask.getTitle());
        entity.setDescription(subtask.getDescription());
        entity.setStatus(subtask.getStatus());
        entity.setAssigneeId(subtask.getAssigneeId());
        entity.setPlannedStartTime(subtask.getPlannedStartTime());
        entity.setPlannedEndTime(subtask.getPlannedEndTime());
        entity.setActualStartTime(subtask.getActualStartTime());
        entity.setActualEndTime(subtask.getActualEndTime());
        entity.setEstimatedDuration(subtask.getEstimatedDuration());
        entity.setCreatedAt(subtask.getCreatedAt());
        entity.setUpdatedAt(subtask.getUpdatedAt());
        return entity;
    }
}

