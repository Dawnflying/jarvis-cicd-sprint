package com.company.pm.application.requirement;

import com.company.pm.common.exception.BusinessException;
import com.company.pm.common.result.ResultCode;
import com.company.pm.common.util.NumberGeneratorService;
import com.company.pm.domain.requirement.model.Requirement;
import com.company.pm.domain.requirement.repository.RequirementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 需求应用服务
 */
@Service
@RequiredArgsConstructor
public class RequirementService {

    private final RequirementRepository requirementRepository;
    private final NumberGeneratorService numberGeneratorService;

    /**
     * 创建需求
     */
    public Requirement createRequirement(String title, String description,
                                         String type, String priority, String workflowType,
                                         Long iterationId, Long creatorId, Long architectId, Long productManagerId, Long devLeaderId,
                                         Long testerId, BigDecimal estimatedWorkload, String prdUrl,
                                         String acceptanceCriteria, String businessValue,
                                         String technicalComplexity, Long parentId) {
        // 验证必填字段
        if (creatorId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "创建人ID不能为空");
        }
        
        Requirement requirement = new Requirement();
        requirement.setReqNumber(numberGeneratorService.generateRequirementNumber());
        requirement.setTitle(title);
        requirement.setDescription(description);
        requirement.setType(type != null && !type.isBlank() ? type : "feature"); // 默认类型为feature
        requirement.setPriority(priority != null && !priority.isBlank() ? priority : "P2"); // 默认优先级为P2
        
        // 自动判断流程类型：如果没有指定，则根据类型和优先级自动判断
        if (workflowType == null || workflowType.isBlank()) {
            workflowType = determineWorkflowType(type, priority);
        }
        requirement.setWorkflowType(workflowType);
        
        requirement.setStatus("draft");
        requirement.setAutoTransitionEnabled(true); // 默认启用自动流转
        requirement.setIterationId(iterationId);
        requirement.setCreatorId(creatorId);
        requirement.setArchitectId(architectId);
        requirement.setProductManagerId(productManagerId);
        requirement.setDevLeaderId(devLeaderId);
        requirement.setTesterId(testerId);
        requirement.setEstimatedWorkload(estimatedWorkload);
        requirement.setPrdUrl(prdUrl);
        requirement.setAcceptanceCriteria(acceptanceCriteria);
        requirement.setBusinessValue(businessValue);
        requirement.setTechnicalComplexity(technicalComplexity);
        requirement.setParentId(parentId);
        requirement.setCreatedAt(LocalDateTime.now());
        requirement.setUpdatedAt(LocalDateTime.now());
        
        return requirementRepository.save(requirement);
    }
    
    /**
     * 根据需求类型和优先级自动判断流程类型
     */
    private String determineWorkflowType(String type, String priority) {
        // 热修复、小功能、P0优先级的需求默认使用快速通道
        if ("hotfix".equals(type) || "small_feature".equals(type) || "P0".equals(priority)) {
            return "fast_track";
        }
        // 其他情况使用标准通道
        return "standard_track";
    }

    /**
     * 更新需求
     */
    public Requirement updateRequirement(Long id, String title, String description,
                                        String type, String priority, String workflowType,
                                        Long iterationId, Long architectId, Long productManagerId, Long devLeaderId,
                                        Long testerId, BigDecimal estimatedWorkload, String prdUrl,
                                        String acceptanceCriteria, String businessValue,
                                        String technicalComplexity, Long parentId) {
        Requirement requirement = requirementRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "需求不存在"));
        
        requirement.setTitle(title);
        requirement.setDescription(description);
        if (type != null && !type.isBlank()) {
            requirement.setType(type);
        }
        if (priority != null && !priority.isBlank()) {
            requirement.setPriority(priority);
        }
        if (workflowType != null && !workflowType.isBlank()) {
            requirement.setWorkflowType(workflowType);
        }
        requirement.setIterationId(iterationId);
        requirement.setArchitectId(architectId);
        requirement.setProductManagerId(productManagerId);
        requirement.setDevLeaderId(devLeaderId);
        requirement.setTesterId(testerId);
        requirement.setEstimatedWorkload(estimatedWorkload);
        requirement.setPrdUrl(prdUrl);
        requirement.setAcceptanceCriteria(acceptanceCriteria);
        requirement.setBusinessValue(businessValue);
        requirement.setTechnicalComplexity(technicalComplexity);
        requirement.setParentId(parentId);
        requirement.setUpdatedAt(LocalDateTime.now());
        
        return requirementRepository.save(requirement);
    }
    
    /**
     * 更新需求状态
     */
    public Requirement updateStatus(Long id, String status, String subStatus, Long operatorId, String comment) {
        Requirement requirement = requirementRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "需求不存在"));
        
        requirement.updateStatus(status, subStatus, operatorId, comment);
        return requirementRepository.save(requirement);
    }
}

