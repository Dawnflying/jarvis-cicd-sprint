package com.company.pm.interfaces.rest.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.application.requirement.RequirementQueryService;
import com.company.pm.application.requirement.RequirementService;
import com.company.pm.common.result.Result;
import com.company.pm.common.util.JwtUtil;
import com.company.pm.common.util.PaginatedData;
import com.company.pm.domain.requirement.model.Requirement;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/requirements")
@RequiredArgsConstructor
@Tag(name = "需求管理")
public class RequirementController {

    private final RequirementQueryService requirementQueryService;
    private final RequirementService requirementService;
    private final JwtUtil jwtUtil;

    @GetMapping
    @Operation(summary = "需求列表", description = "分页查询需求")
    public Result<PaginatedData<Requirement>> listRequirements(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String type,
        @RequestParam(required = false) String priority,
        @RequestParam(required = false) String workflowType,
        @RequestParam(required = false) Long iterationId
    ) {
        Page<Requirement> requirements = requirementQueryService.listRequirements(page, size, status, type, priority, workflowType, iterationId);
        return Result.success(PaginatedData.from(requirements));
    }

    @PostMapping
    @Operation(summary = "创建需求", description = "创建新的需求")
    public Result<Requirement> createRequirement(
            @Valid @RequestBody CreateRequirementRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        // 从JWT token中获取当前用户ID
        Long creatorId = null;
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.replace("Bearer ", "");
            try {
                creatorId = jwtUtil.getUserIdFromToken(token);
            } catch (Exception e) {
                // Token无效时忽略，使用请求中的creatorId或null
            }
        }

        // 如果token中没有获取到，使用请求中的creatorId（向后兼容）
        if (creatorId == null) {
            creatorId = request.getCreatorId();
        }

        // 如果仍然为null，抛出异常
        if (creatorId == null) {
            return Result.fail(1001, "未找到创建人信息，请先登录");
        }

        Requirement requirement = requirementService.createRequirement(
            request.getTitle(),
            request.getDescription(),
            request.getType(),
            request.getPriority(),
            request.getWorkflowType(),
            request.getIterationId(),
            creatorId,
            request.getArchitectId(),
            request.getProductManagerId(),
            request.getDevLeaderId(),
            request.getTesterId(),
            request.getEstimatedWorkload(),
            request.getPrdUrl(),
            request.getAcceptanceCriteria(),
            request.getBusinessValue(),
            request.getTechnicalComplexity(),
            request.getParentId()
        );
        return Result.success(requirement);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新需求", description = "更新需求信息")
    public Result<Requirement> updateRequirement(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRequirementRequest request) {
        Requirement requirement = requirementService.updateRequirement(
            id,
            request.getTitle(),
            request.getDescription(),
            request.getType(),
            request.getPriority(),
            request.getWorkflowType(),
            request.getIterationId(),
            request.getArchitectId(),
            request.getProductManagerId(),
            request.getDevLeaderId(),
            request.getTesterId(),
            request.getEstimatedWorkload(),
            request.getPrdUrl(),
            request.getAcceptanceCriteria(),
            request.getBusinessValue(),
            request.getTechnicalComplexity(),
            request.getParentId()
        );
        return Result.success(requirement);
    }

    @GetMapping("/{id}")
    @Operation(summary = "需求详情", description = "根据ID查询需求")
    public Result<Map<String, Object>> requirementDetail(@PathVariable Long id) {
        return requirementQueryService
            .requirementDetailWithRelations(id)
            .map(Result::success)
            .orElseGet(() -> Result.fail(3000, "需求不存在"));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新需求状态", description = "手动更新需求状态")
    public Result<Requirement> updateRequirementStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        Long operatorId = null;
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.replace("Bearer ", "");
            try {
                operatorId = jwtUtil.getUserIdFromToken(token);
            } catch (Exception e) {
                // Token无效时忽略
            }
        }

        Requirement requirement = requirementService.updateStatus(
            id,
            request.getStatus(),
            request.getSubStatus(),
            operatorId,
            request.getComment()
        );
        return Result.success(requirement);
    }

    @Data
    static class CreateRequirementRequest {
        @NotBlank(message = "标题不能为空")
        private String title;

        private String description;

        private String type;

        private String priority;

        private String workflowType; // fast_track 或 standard_track

        private Long iterationId;

        private Long creatorId;

        private Long architectId; // 架构师ID

        private Long productManagerId;

        private Long devLeaderId;

        private Long testerId;

        private BigDecimal estimatedWorkload;

        private String prdUrl;

        private String acceptanceCriteria;

        private String businessValue;

        private String technicalComplexity;

        private Long parentId;
    }

    @Data
    static class UpdateRequirementRequest {
        @NotBlank(message = "标题不能为空")
        private String title;

        private String description;

        private String type;

        private String priority;

        private String workflowType; // fast_track 或 standard_track

        private Long iterationId;

        private Long architectId; // 架构师ID

        private Long productManagerId;

        private Long devLeaderId;

        private Long testerId;

        private BigDecimal estimatedWorkload;

        private String prdUrl;

        private String acceptanceCriteria;

        private String businessValue;

        private String technicalComplexity;

        private Long parentId;
    }

    @Data
    static class UpdateStatusRequest {
        @NotBlank(message = "状态不能为空")
        private String status;

        private String subStatus;

        private String comment;
    }
}
