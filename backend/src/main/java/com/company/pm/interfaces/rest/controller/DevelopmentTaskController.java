package com.company.pm.interfaces.rest.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.application.developmenttask.DevelopmentTaskQueryService;
import com.company.pm.application.developmenttask.DevelopmentTaskService;
import com.company.pm.common.result.Result;
import com.company.pm.common.util.JwtUtil;
import com.company.pm.common.util.PaginatedData;
import com.company.pm.domain.developmenttask.model.DevelopmentTask;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/development-tasks")
@RequiredArgsConstructor
@Tag(name = "研发子任务管理")
public class DevelopmentTaskController {

    private final DevelopmentTaskQueryService taskQueryService;
    private final DevelopmentTaskService taskService;
    private final JwtUtil jwtUtil;

    @GetMapping
    @Operation(summary = "研发子任务列表", description = "分页查询研发子任务")
    public Result<PaginatedData<DevelopmentTask>> listTasks(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) Long requirementId,
        @RequestParam(required = false) Long architectId,
        @RequestParam(required = false) Long assigneeId,
        @RequestParam(required = false) String status
    ) {
        Page<DevelopmentTask> tasks = taskQueryService.listTasks(page, size, requirementId, architectId, assigneeId, status);
        return Result.success(PaginatedData.from(tasks));
    }

    @PostMapping
    @Operation(summary = "创建研发子任务", description = "架构师创建研发子任务")
    public Result<DevelopmentTask> createTask(
            @Valid @RequestBody CreateTaskRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        // 从JWT token中获取当前用户ID（架构师）
        Long architectId = null;
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.replace("Bearer ", "");
            try {
                architectId = jwtUtil.getUserIdFromToken(token);
            } catch (Exception e) {
                // Token无效时忽略
            }
        }

        // 如果token中没有获取到，使用请求中的architectId（向后兼容）
        if (architectId == null) {
            architectId = request.getArchitectId();
        }

        if (architectId == null) {
            return Result.fail(1001, "未找到架构师信息，请先登录");
        }

        DevelopmentTask task = taskService.createTask(
            request.getRequirementId(),
            request.getTitle(),
            request.getDescription(),
            request.getPriority(),
            architectId,
            request.getEstimatedWorkload(),
            request.getTechnicalDesignUrl(),
            request.getStartDate(),
            request.getEndDate()
        );
        return Result.success(task);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新研发子任务", description = "更新研发子任务信息")
    public Result<DevelopmentTask> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskRequest request) {
        DevelopmentTask task = taskService.updateTask(
            id,
            request.getTitle(),
            request.getDescription(),
            request.getPriority(),
            request.getEstimatedWorkload(),
            request.getTechnicalDesignUrl(),
            request.getStartDate(),
            request.getEndDate()
        );
        return Result.success(task);
    }

    @PutMapping("/{id}/assign")
    @Operation(summary = "分配任务", description = "架构师分配任务给研发经理或研发人员")
    public Result<DevelopmentTask> assignTask(
            @PathVariable Long id,
            @Valid @RequestBody AssignTaskRequest request) {
        DevelopmentTask task = taskService.assignTask(id, request.getAssigneeId(), request.getAssigneeType());
        return Result.success(task);
    }

    @PutMapping("/{id}/start")
    @Operation(summary = "开始任务", description = "研发人员开始任务")
    public Result<DevelopmentTask> startTask(@PathVariable Long id) {
        DevelopmentTask task = taskService.startTask(id);
        return Result.success(task);
    }

    @PutMapping("/{id}/complete")
    @Operation(summary = "完成任务", description = "研发人员完成任务")
    public Result<DevelopmentTask> completeTask(@PathVariable Long id) {
        DevelopmentTask task = taskService.completeTask(id);
        return Result.success(task);
    }

    @PutMapping("/{id}/link-review")
    @Operation(summary = "关联技术评审", description = "关联技术评审到研发子任务")
    public Result<DevelopmentTask> linkReview(
            @PathVariable Long id,
            @RequestBody LinkReviewRequest request) {
        DevelopmentTask task = taskService.linkReview(id, request.getReviewId());
        return Result.success(task);
    }

    @GetMapping("/{id}")
    @Operation(summary = "研发子任务详情", description = "根据ID查询研发子任务")
    public Result<DevelopmentTask> taskDetail(@PathVariable Long id) {
        return taskQueryService
            .taskDetail(id)
            .map(Result::success)
            .orElseGet(() -> Result.fail(3000, "研发子任务不存在"));
    }

    @Data
    static class CreateTaskRequest {
        @NotBlank(message = "标题不能为空")
        private String title;

        private String description;

        private Long requirementId;

        private String priority;

        private Long architectId; // 可选，如果JWT中有则优先使用JWT中的

        private BigDecimal estimatedWorkload;

        private String technicalDesignUrl;

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate startDate;

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate endDate;
    }

    @Data
    static class UpdateTaskRequest {
        @NotBlank(message = "标题不能为空")
        private String title;

        private String description;

        private String priority;

        private BigDecimal estimatedWorkload;

        private String technicalDesignUrl;

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate startDate;

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate endDate;
    }

    @Data
    static class AssignTaskRequest {
        private Long assigneeId;

        @NotBlank(message = "分配类型不能为空")
        private String assigneeType; // dev_leader 或 developer
    }

    @Data
    static class LinkReviewRequest {
        private Long reviewId;
    }
}

