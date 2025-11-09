package com.company.pm.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.release.model.ReleasePlan;
import com.company.pm.domain.release.repository.ReleasePlanRepository;
import com.company.pm.infrastructure.persistence.entity.ReleasePlanEntity;
import com.company.pm.infrastructure.persistence.mapper.ReleasePlanMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * MyBatis发布计划仓储实现
 */
@Repository
@RequiredArgsConstructor
public class MybatisReleasePlanRepository implements ReleasePlanRepository {

    private final ReleasePlanMapper releasePlanMapper;

    @Override
    public Page<ReleasePlan> findReleasePlans(int page, int size, Long iterationId, String releaseType, String status) {
        Page<ReleasePlanEntity> entityPage = releasePlanMapper.selectPage(
            new Page<>(page, size),
            buildQuery(iterationId, releaseType, status)
        );
        Page<ReleasePlan> domainPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        domainPage.setRecords(entityPage.getRecords().stream().map(this::toDomain).toList());
        return domainPage;
    }

    @Override
    public Optional<ReleasePlan> findById(Long id) {
        ReleasePlanEntity entity = releasePlanMapper.selectById(id);
        return entity != null ? Optional.of(toDomain(entity)) : Optional.empty();
    }

    private LambdaQueryWrapper<ReleasePlanEntity> buildQuery(Long iterationId, String releaseType, String status) {
        LambdaQueryWrapper<ReleasePlanEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ReleasePlanEntity::getPlannedDate);
        if (iterationId != null) {
            wrapper.eq(ReleasePlanEntity::getIterationId, iterationId);
        }
        if (releaseType != null && !releaseType.isBlank()) {
            wrapper.eq(ReleasePlanEntity::getReleaseType, releaseType);
        }
        if (status != null && !status.isBlank()) {
            wrapper.eq(ReleasePlanEntity::getStatus, status);
        }
        return wrapper;
    }

    private ReleasePlan toDomain(ReleasePlanEntity entity) {
        ReleasePlan releasePlan = new ReleasePlan();
        releasePlan.setId(entity.getId());
        releasePlan.setReleaseNumber(entity.getReleaseNumber());
        releasePlan.setIterationId(entity.getIterationId());
        releasePlan.setReleaseName(entity.getReleaseName());
        releasePlan.setReleaseType(entity.getReleaseType());
        releasePlan.setPlannedDate(entity.getPlannedDate());
        releasePlan.setActualDate(entity.getActualDate());
        releasePlan.setReleaseWindowStart(entity.getReleaseWindowStart());
        releasePlan.setReleaseWindowEnd(entity.getReleaseWindowEnd());
        releasePlan.setStatus(entity.getStatus());
        releasePlan.setReleaseManagerId(entity.getReleaseManagerId());
        releasePlan.setReviewId(entity.getReviewId());
        releasePlan.setEnvironment(entity.getEnvironment());
        releasePlan.setReleaseNotes(entity.getReleaseNotes());
        releasePlan.setRollbackPlan(entity.getRollbackPlan());
        releasePlan.setRiskAssessment(entity.getRiskAssessment());
        releasePlan.setVersion(entity.getVersion());
        releasePlan.setBuildNumber(entity.getBuildNumber());
        releasePlan.setCreatedAt(entity.getCreatedAt());
        releasePlan.setUpdatedAt(entity.getUpdatedAt());
        // 发布项列表暂时为空，需要时再加载
        return releasePlan;
    }

    private ReleasePlanEntity toEntity(ReleasePlan releasePlan) {
        ReleasePlanEntity entity = new ReleasePlanEntity();
        entity.setId(releasePlan.getId());
        entity.setReleaseNumber(releasePlan.getReleaseNumber());
        entity.setIterationId(releasePlan.getIterationId());
        entity.setReleaseName(releasePlan.getReleaseName());
        entity.setReleaseType(releasePlan.getReleaseType());
        entity.setPlannedDate(releasePlan.getPlannedDate());
        entity.setActualDate(releasePlan.getActualDate());
        entity.setReleaseWindowStart(releasePlan.getReleaseWindowStart());
        entity.setReleaseWindowEnd(releasePlan.getReleaseWindowEnd());
        entity.setStatus(releasePlan.getStatus());
        entity.setReleaseManagerId(releasePlan.getReleaseManagerId());
        entity.setReviewId(releasePlan.getReviewId());
        entity.setEnvironment(releasePlan.getEnvironment());
        entity.setReleaseNotes(releasePlan.getReleaseNotes());
        entity.setRollbackPlan(releasePlan.getRollbackPlan());
        entity.setRiskAssessment(releasePlan.getRiskAssessment());
        entity.setVersion(releasePlan.getVersion());
        entity.setBuildNumber(releasePlan.getBuildNumber());
        entity.setCreatedAt(releasePlan.getCreatedAt());
        entity.setUpdatedAt(releasePlan.getUpdatedAt());
        return entity;
    }

    @Override
    public ReleasePlan save(ReleasePlan releasePlan) {
        ReleasePlanEntity entity = toEntity(releasePlan);
        if (entity.getId() == null) {
            releasePlanMapper.insert(entity);
            releasePlan.setId(entity.getId());
        } else {
            releasePlanMapper.updateById(entity);
        }
        return releasePlan;
    }
}

