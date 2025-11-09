package com.company.pm.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.pm.domain.worktask.model.WorkTaskDependency;
import com.company.pm.domain.worktask.repository.WorkTaskDependencyRepository;
import com.company.pm.infrastructure.persistence.entity.WorkTaskDependencyEntity;
import com.company.pm.infrastructure.persistence.mapper.WorkTaskDependencyMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class MybatisWorkTaskDependencyRepository implements WorkTaskDependencyRepository {

    private final WorkTaskDependencyMapper workTaskDependencyMapper;

    @Override
    public List<WorkTaskDependency> findByTaskId(Long taskId) {
        LambdaQueryWrapper<WorkTaskDependencyEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkTaskDependencyEntity::getTaskId, taskId);
        return workTaskDependencyMapper.selectList(wrapper).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<WorkTaskDependency> findByDependsOnTaskId(Long dependsOnTaskId) {
        LambdaQueryWrapper<WorkTaskDependencyEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkTaskDependencyEntity::getDependsOnTaskId, dependsOnTaskId);
        return workTaskDependencyMapper.selectList(wrapper).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public WorkTaskDependency save(WorkTaskDependency dependency) {
        WorkTaskDependencyEntity entity = toEntity(dependency);
        if (entity.getId() == null) {
            workTaskDependencyMapper.insert(entity);
            dependency.setId(entity.getId());
        } else {
            workTaskDependencyMapper.updateById(entity);
        }
        return dependency;
    }

    @Override
    public List<WorkTaskDependency> saveAll(List<WorkTaskDependency> dependencies) {
        return dependencies.stream().map(this::save).collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        workTaskDependencyMapper.deleteById(id);
    }

    @Override
    public void deleteByTaskId(Long taskId) {
        LambdaQueryWrapper<WorkTaskDependencyEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkTaskDependencyEntity::getTaskId, taskId);
        workTaskDependencyMapper.delete(wrapper);
    }

    private WorkTaskDependency toDomain(WorkTaskDependencyEntity entity) {
        WorkTaskDependency dependency = new WorkTaskDependency();
        dependency.setId(entity.getId());
        dependency.setTaskId(entity.getTaskId());
        dependency.setDependsOnTaskId(entity.getDependsOnTaskId());
        dependency.setDependencyType(entity.getDependencyType());
        dependency.setCreatedAt(entity.getCreatedAt());
        return dependency;
    }

    private WorkTaskDependencyEntity toEntity(WorkTaskDependency dependency) {
        WorkTaskDependencyEntity entity = new WorkTaskDependencyEntity();
        entity.setId(dependency.getId());
        entity.setTaskId(dependency.getTaskId());
        entity.setDependsOnTaskId(dependency.getDependsOnTaskId());
        entity.setDependencyType(dependency.getDependencyType());
        entity.setCreatedAt(dependency.getCreatedAt());
        return entity;
    }
}

