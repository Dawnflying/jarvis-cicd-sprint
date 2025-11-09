package com.company.pm.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.iteration.model.Iteration;
import com.company.pm.domain.iteration.repository.IterationRepository;
import com.company.pm.infrastructure.persistence.entity.IterationEntity;
import com.company.pm.infrastructure.persistence.entity.RequirementEntity;
import com.company.pm.infrastructure.persistence.mapper.IterationMapper;
import com.company.pm.infrastructure.persistence.mapper.RequirementMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MybatisIterationRepository implements IterationRepository {

    private final IterationMapper iterationMapper;
    private final RequirementMapper requirementMapper;

    @Override
    public Page<Iteration> findIterations(int page, int size, String status, Integer year) {
        Page<IterationEntity> entityPage = iterationMapper.selectPage(
            new Page<>(page, size),
            buildQuery(status, year)
        );
        Page<Iteration> domainPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        domainPage.setRecords(entityPage.getRecords().stream().map(this::toDomain).toList());
        return domainPage;
    }

    @Override
    public Optional<Iteration> findById(Long id) {
        return Optional.ofNullable(iterationMapper.selectById(id)).map(entity -> {
            Iteration iteration = toDomain(entity);
            iteration.setRequirementIds(
                new ArrayList<>(
                    requirementMapper.selectList(
                            new LambdaQueryWrapper<RequirementEntity>()
                                .eq(RequirementEntity::getIterationId, entity.getId())
                                .select(RequirementEntity::getId)
                        )
                        .stream()
                        .map(RequirementEntity::getId)
                        .toList()
                )
            );
            return iteration;
        });
    }

    private LambdaQueryWrapper<IterationEntity> buildQuery(String status, Integer year) {
        LambdaQueryWrapper<IterationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(IterationEntity::getStartDate);
        if (status != null && !status.isBlank()) {
            wrapper.eq(IterationEntity::getStatus, status);
        }
        if (year != null) {
            LocalDate start = LocalDate.of(year, 1, 1);
            LocalDate end = LocalDate.of(year, 12, 31);
            wrapper.between(IterationEntity::getStartDate, start, end);
        }
        return wrapper;
    }

    private Iteration toDomain(IterationEntity entity) {
        Iteration iteration = new Iteration();
        iteration.setId(entity.getId());
        iteration.setIterationNumber(entity.getIterationNumber());
        iteration.setIterationName(entity.getIterationName());
        iteration.setStartDate(entity.getStartDate());
        iteration.setEndDate(entity.getEndDate());
        iteration.setWeek1ReleaseDate(entity.getWeek1ReleaseDate());
        iteration.setWeek2ReleaseDate(entity.getWeek2ReleaseDate());
        iteration.setStatus(entity.getStatus());
        iteration.setOwnerId(entity.getOwnerId());
        iteration.setDescription(entity.getDescription());
        iteration.setGoals(entity.getGoals());
        iteration.setCreatedAt(entity.getCreatedAt());
        iteration.setUpdatedAt(entity.getUpdatedAt());
        return iteration;
    }

    private IterationEntity toEntity(Iteration iteration) {
        IterationEntity entity = new IterationEntity();
        entity.setId(iteration.getId());
        entity.setIterationNumber(iteration.getIterationNumber());
        entity.setIterationName(iteration.getIterationName());
        entity.setStartDate(iteration.getStartDate());
        entity.setEndDate(iteration.getEndDate());
        entity.setWeek1ReleaseDate(iteration.getWeek1ReleaseDate());
        entity.setWeek2ReleaseDate(iteration.getWeek2ReleaseDate());
        entity.setStatus(iteration.getStatus());
        entity.setOwnerId(iteration.getOwnerId());
        entity.setDescription(iteration.getDescription());
        entity.setGoals(iteration.getGoals());
        entity.setCreatedAt(iteration.getCreatedAt());
        entity.setUpdatedAt(iteration.getUpdatedAt());
        return entity;
    }

    @Override
    public Iteration save(Iteration iteration) {
        IterationEntity entity = toEntity(iteration);
        if (entity.getId() == null) {
            iterationMapper.insert(entity);
            iteration.setId(entity.getId());
        } else {
            iterationMapper.updateById(entity);
        }
        return iteration;
    }
}
