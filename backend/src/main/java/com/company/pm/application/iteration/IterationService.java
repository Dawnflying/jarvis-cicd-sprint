package com.company.pm.application.iteration;

import com.company.pm.common.exception.BusinessException;
import com.company.pm.common.result.ResultCode;
import com.company.pm.common.util.NumberGeneratorService;
import com.company.pm.domain.iteration.model.Iteration;
import com.company.pm.domain.iteration.repository.IterationRepository;
import com.company.pm.domain.requirement.model.Requirement;
import com.company.pm.domain.requirement.repository.RequirementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 迭代应用服务
 */
@Service
@RequiredArgsConstructor
public class IterationService {

    private final IterationRepository iterationRepository;
    private final RequirementRepository requirementRepository;
    private final NumberGeneratorService numberGeneratorService;

    /**
     * 创建迭代
     */
    public Iteration createIteration(String iterationName, 
                                     java.time.LocalDate startDate, java.time.LocalDate endDate,
                                     java.time.LocalDate week1ReleaseDate, java.time.LocalDate week2ReleaseDate,
                                     Long ownerId, String description, String goals) {
        Iteration iteration = new Iteration();
        iteration.setIterationNumber(numberGeneratorService.generateIterationNumber());
        iteration.setIterationName(iterationName);
        iteration.setStartDate(startDate);
        iteration.setEndDate(endDate);
        iteration.setWeek1ReleaseDate(week1ReleaseDate);
        iteration.setWeek2ReleaseDate(week2ReleaseDate);
        iteration.setStatus("planning");
        iteration.setOwnerId(ownerId);
        iteration.setDescription(description);
        iteration.setGoals(goals);
        iteration.setCreatedAt(LocalDateTime.now());
        iteration.setUpdatedAt(LocalDateTime.now());
        
        return iterationRepository.save(iteration);
    }

    /**
     * 更新迭代
     */
    public Iteration updateIteration(Long id, String iterationName,
                                     java.time.LocalDate startDate, java.time.LocalDate endDate,
                                     java.time.LocalDate week1ReleaseDate, java.time.LocalDate week2ReleaseDate,
                                     Long ownerId, String description, String goals) {
        Iteration iteration = iterationRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "迭代不存在"));
        
        iteration.setIterationName(iterationName);
        iteration.setStartDate(startDate);
        iteration.setEndDate(endDate);
        iteration.setWeek1ReleaseDate(week1ReleaseDate);
        iteration.setWeek2ReleaseDate(week2ReleaseDate);
        iteration.setOwnerId(ownerId);
        iteration.setDescription(description);
        iteration.setGoals(goals);
        iteration.setUpdatedAt(LocalDateTime.now());
        
        return iterationRepository.save(iteration);
    }

    /**
     * 添加需求到迭代
     */
    @Transactional
    public Iteration addRequirement(Long iterationId, Long requirementId) {
        Iteration iteration = iterationRepository.findById(iterationId)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "迭代不存在"));
        
        Requirement requirement = requirementRepository.findById(requirementId)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "需求不存在"));
        
        // 如果需求已经关联到其他迭代，先移除关联
        if (requirement.getIterationId() != null && !requirement.getIterationId().equals(iterationId)) {
            Iteration oldIteration = iterationRepository.findById(requirement.getIterationId())
                .orElse(null);
            if (oldIteration != null) {
                oldIteration.removeRequirement(requirementId);
                iterationRepository.save(oldIteration);
            }
        }
        
        // 更新需求的迭代ID
        requirement.setIterationId(iterationId);
        requirementRepository.save(requirement);
        
        // 更新迭代的需求ID列表
        iteration.addRequirement(requirementId);
        iteration.setUpdatedAt(LocalDateTime.now());
        
        return iterationRepository.save(iteration);
    }

    /**
     * 从迭代移除需求
     */
    @Transactional
    public Iteration removeRequirement(Long iterationId, Long requirementId) {
        Iteration iteration = iterationRepository.findById(iterationId)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "迭代不存在"));
        
        Requirement requirement = requirementRepository.findById(requirementId)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "需求不存在"));
        
        // 更新需求的迭代ID为null
        if (iterationId.equals(requirement.getIterationId())) {
            requirement.setIterationId(null);
            requirementRepository.save(requirement);
        }
        
        // 更新迭代的需求ID列表
        iteration.removeRequirement(requirementId);
        iteration.setUpdatedAt(LocalDateTime.now());
        
        return iterationRepository.save(iteration);
    }
}

