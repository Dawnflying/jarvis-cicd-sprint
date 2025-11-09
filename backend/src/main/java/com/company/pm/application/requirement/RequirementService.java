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
                                         String type, String priority, Long iterationId,
                                         Long creatorId, Long productManagerId, Long devLeaderId,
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
        requirement.setStatus("draft");
        requirement.setIterationId(iterationId);
        requirement.setCreatorId(creatorId);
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
}

