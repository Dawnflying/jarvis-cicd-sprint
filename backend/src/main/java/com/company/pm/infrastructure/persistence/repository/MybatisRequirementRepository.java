package com.company.pm.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.requirement.model.Requirement;
import com.company.pm.domain.requirement.repository.RequirementRepository;
import com.company.pm.infrastructure.persistence.entity.RequirementEntity;
import com.company.pm.infrastructure.persistence.mapper.RequirementMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;
import java.util.Collections;

@Repository
@RequiredArgsConstructor
public class MybatisRequirementRepository implements RequirementRepository {

    private final RequirementMapper requirementMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Page<Requirement> findRequirements(int page, int size, String status, String type, String priority, String workflowType, Long iterationId) {
        Page<RequirementEntity> entityPage = requirementMapper.selectPage(
            new Page<>(page, size),
            buildQuery(status, type, priority, workflowType, iterationId)
        );
        Page<Requirement> domainPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        domainPage.setRecords(entityPage.getRecords().stream().map(this::toDomain).toList());
        return domainPage;
    }

    @Override
    public Optional<Requirement> findById(Long id) {
        return Optional.ofNullable(requirementMapper.selectById(id)).map(this::toDomain);
    }

    private LambdaQueryWrapper<RequirementEntity> buildQuery(String status, String type, String priority, String workflowType, Long iterationId) {
        LambdaQueryWrapper<RequirementEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(RequirementEntity::getCreatedAt);
        if (status != null && !status.isBlank()) {
            wrapper.eq(RequirementEntity::getStatus, status);
        }
        if (type != null && !type.isBlank()) {
            wrapper.eq(RequirementEntity::getType, type);
        }
        if (priority != null && !priority.isBlank()) {
            wrapper.eq(RequirementEntity::getPriority, priority);
        }
        if (workflowType != null && !workflowType.isBlank()) {
            wrapper.eq(RequirementEntity::getWorkflowType, workflowType);
        }
        if (iterationId != null) {
            wrapper.eq(RequirementEntity::getIterationId, iterationId);
        }
        return wrapper;
    }

    private Requirement toDomain(RequirementEntity entity) {
        Requirement requirement = new Requirement();
        requirement.setId(entity.getId());
        requirement.setReqNumber(entity.getReqNumber());
        requirement.setTitle(entity.getTitle());
        requirement.setDescription(entity.getDescription());
        requirement.setType(entity.getType());
        requirement.setPriority(entity.getPriority());
        requirement.setWorkflowType(entity.getWorkflowType() != null ? entity.getWorkflowType() : "standard_track");
        requirement.setStatus(entity.getStatus());
        requirement.setSubStatus(entity.getSubStatus());
        requirement.setAutoTransitionEnabled(entity.getAutoTransitionEnabled() != null ? entity.getAutoTransitionEnabled() : true);
        requirement.setIterationId(entity.getIterationId());
        requirement.setCreatorId(entity.getCreatorId());
        requirement.setArchitectId(entity.getArchitectId());
        requirement.setProductManagerId(entity.getProductManagerId());
        requirement.setDevLeaderId(entity.getDevLeaderId());
        requirement.setTesterId(entity.getTesterId());
        requirement.setEstimatedWorkload(entity.getEstimatedWorkload());
        requirement.setActualWorkload(entity.getActualWorkload());
        requirement.setPrdUrl(entity.getPrdUrl());
        requirement.setAcceptanceCriteria(entity.getAcceptanceCriteria());
        requirement.setBusinessValue(entity.getBusinessValue());
        requirement.setTechnicalComplexity(entity.getTechnicalComplexity());
        requirement.setTags(parseTags(entity.getTags()));
        requirement.setParentId(entity.getParentId());
        requirement.setCreatedAt(entity.getCreatedAt());
        requirement.setUpdatedAt(entity.getUpdatedAt());
        return requirement;
    }

    private List<String> parseTags(String raw) {
        if (raw == null || raw.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(raw, new TypeReference<>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private String serializeTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(tags);
        } catch (Exception e) {
            return null;
        }
    }

    private RequirementEntity toEntity(Requirement requirement) {
        RequirementEntity entity = new RequirementEntity();
        entity.setId(requirement.getId());
        entity.setReqNumber(requirement.getReqNumber());
        entity.setTitle(requirement.getTitle());
        entity.setDescription(requirement.getDescription());
        entity.setType(requirement.getType());
        entity.setPriority(requirement.getPriority());
        entity.setWorkflowType(requirement.getWorkflowType() != null ? requirement.getWorkflowType() : "standard_track");
        entity.setStatus(requirement.getStatus());
        entity.setSubStatus(requirement.getSubStatus());
        entity.setAutoTransitionEnabled(requirement.getAutoTransitionEnabled() != null ? requirement.getAutoTransitionEnabled() : true);
        entity.setIterationId(requirement.getIterationId());
        entity.setCreatorId(requirement.getCreatorId());
        entity.setArchitectId(requirement.getArchitectId());
        entity.setProductManagerId(requirement.getProductManagerId());
        entity.setDevLeaderId(requirement.getDevLeaderId());
        entity.setTesterId(requirement.getTesterId());
        entity.setEstimatedWorkload(requirement.getEstimatedWorkload());
        entity.setActualWorkload(requirement.getActualWorkload());
        entity.setPrdUrl(requirement.getPrdUrl());
        entity.setAcceptanceCriteria(requirement.getAcceptanceCriteria());
        entity.setBusinessValue(requirement.getBusinessValue());
        entity.setTechnicalComplexity(requirement.getTechnicalComplexity());
        entity.setTags(serializeTags(requirement.getTags()));
        entity.setParentId(requirement.getParentId());
        entity.setCreatedAt(requirement.getCreatedAt());
        entity.setUpdatedAt(requirement.getUpdatedAt());
        return entity;
    }

    @Override
    public Requirement save(Requirement requirement) {
        RequirementEntity entity = toEntity(requirement);
        if (entity.getId() == null) {
            requirementMapper.insert(entity);
            requirement.setId(entity.getId());
        } else {
            requirementMapper.updateById(entity);
        }
        return requirement;
    }
}
