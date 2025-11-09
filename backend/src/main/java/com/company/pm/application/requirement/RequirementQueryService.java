package com.company.pm.application.requirement;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.iteration.repository.IterationRepository;
import com.company.pm.domain.requirement.model.Requirement;
import com.company.pm.domain.requirement.repository.RequirementRepository;
import com.company.pm.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RequirementQueryService {

    private final RequirementRepository requirementRepository;
    private final UserRepository userRepository;
    private final IterationRepository iterationRepository;

    public Page<Requirement> listRequirements(int page, int size, String status, String type, String priority, String workflowType, Long iterationId) {
        return requirementRepository.findRequirements(page, size, status, type, priority, workflowType, iterationId);
    }

    public Optional<Requirement> requirementDetail(Long id) {
        return requirementRepository.findById(id);
    }

    /**
     * 获取需求详情，包含关联的用户和迭代信息
     */
    public Optional<Map<String, Object>> requirementDetailWithRelations(Long id) {
        Optional<Requirement> requirementOpt = requirementRepository.findById(id);
        if (requirementOpt.isEmpty()) {
            return Optional.empty();
        }

        Requirement requirement = requirementOpt.get();
        Map<String, Object> result = new HashMap<>();

        // 复制需求的所有字段
        result.put("id", requirement.getId());
        result.put("reqNumber", requirement.getReqNumber());
        result.put("title", requirement.getTitle());
        result.put("description", requirement.getDescription());
        result.put("type", requirement.getType());
        result.put("priority", requirement.getPriority());
        result.put("workflowType", requirement.getWorkflowType());
        result.put("status", requirement.getStatus());
        result.put("subStatus", requirement.getSubStatus());
        result.put("autoTransitionEnabled", requirement.getAutoTransitionEnabled());
        result.put("iterationId", requirement.getIterationId());
        result.put("creatorId", requirement.getCreatorId());
        result.put("architectId", requirement.getArchitectId());
        result.put("productManagerId", requirement.getProductManagerId());
        result.put("devLeaderId", requirement.getDevLeaderId());
        result.put("testerId", requirement.getTesterId());
        result.put("estimatedWorkload", requirement.getEstimatedWorkload());
        result.put("actualWorkload", requirement.getActualWorkload());
        result.put("prdUrl", requirement.getPrdUrl());
        result.put("acceptanceCriteria", requirement.getAcceptanceCriteria());
        result.put("businessValue", requirement.getBusinessValue());
        result.put("technicalComplexity", requirement.getTechnicalComplexity());
        result.put("tags", requirement.getTags());
        result.put("parentId", requirement.getParentId());
        result.put("createdAt", requirement.getCreatedAt());
        result.put("updatedAt", requirement.getUpdatedAt());

        // 加载关联的用户信息
        if (requirement.getCreatorId() != null) {
            userRepository.findById(requirement.getCreatorId()).ifPresent(user -> {
                Map<String, Object> creator = new HashMap<>();
                creator.put("id", user.getId());
                creator.put("username", user.getUsername());
                creator.put("realName", user.getRealName());
                creator.put("email", user.getEmail());
                result.put("creator", creator);
            });
        }

        if (requirement.getArchitectId() != null) {
            userRepository.findById(requirement.getArchitectId()).ifPresent(user -> {
                Map<String, Object> architect = new HashMap<>();
                architect.put("id", user.getId());
                architect.put("username", user.getUsername());
                architect.put("realName", user.getRealName());
                architect.put("email", user.getEmail());
                result.put("architect", architect);
            });
        }

        if (requirement.getProductManagerId() != null) {
            userRepository.findById(requirement.getProductManagerId()).ifPresent(user -> {
                Map<String, Object> productManager = new HashMap<>();
                productManager.put("id", user.getId());
                productManager.put("username", user.getUsername());
                productManager.put("realName", user.getRealName());
                productManager.put("email", user.getEmail());
                result.put("productManager", productManager);
            });
        }

        if (requirement.getDevLeaderId() != null) {
            userRepository.findById(requirement.getDevLeaderId()).ifPresent(user -> {
                Map<String, Object> devLeader = new HashMap<>();
                devLeader.put("id", user.getId());
                devLeader.put("username", user.getUsername());
                devLeader.put("realName", user.getRealName());
                devLeader.put("email", user.getEmail());
                result.put("devLeader", devLeader);
            });
        }

        if (requirement.getTesterId() != null) {
            userRepository.findById(requirement.getTesterId()).ifPresent(user -> {
                Map<String, Object> tester = new HashMap<>();
                tester.put("id", user.getId());
                tester.put("username", user.getUsername());
                tester.put("realName", user.getRealName());
                tester.put("email", user.getEmail());
                result.put("tester", tester);
            });
        }

        // 加载关联的迭代信息
        if (requirement.getIterationId() != null) {
            iterationRepository.findById(requirement.getIterationId()).ifPresent(iteration -> {
                result.put("iterationName", iteration.getIterationName());
            });
        }

        return Optional.of(result);
    }
}
