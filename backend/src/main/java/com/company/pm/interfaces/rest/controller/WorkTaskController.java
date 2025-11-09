package com.company.pm.interfaces.rest.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.application.worktask.WorkTaskQueryService;
import com.company.pm.application.worktask.WorkTaskService;
import com.company.pm.common.result.Result;
import com.company.pm.common.util.PaginatedData;
import com.company.pm.domain.worktask.model.WorkTask;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 工作任务控制器
 */
@RestController
@RequestMapping("/work-tasks")
@RequiredArgsConstructor
@Tag(name = "工作任务管理", description = "工作任务相关接口")
public class WorkTaskController {

    private final WorkTaskQueryService workTaskQueryService;
    private final WorkTaskService workTaskService;

    @GetMapping
    @Operation(summary = "工作任务列表", description = "分页查询工作任务列表")
    public Result<PaginatedData<WorkTask>> listTasks(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) Long iterationId,
        @RequestParam(required = false) String taskType,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) Long assigneeId
    ) {
        Page<WorkTask> tasks = workTaskQueryService.listTasks(page, size, iterationId, taskType, status, assigneeId);
        return Result.success(PaginatedData.from(tasks));
    }

    @GetMapping("/{id}")
    @Operation(summary = "工作任务详情", description = "根据ID查询工作任务详情")
    public Result<WorkTask> getTaskDetail(@PathVariable Long id) {
        WorkTask task = workTaskQueryService.getTaskDetail(id);
        return Result.success(task);
    }

    @GetMapping("/{id}/dag")
    @Operation(summary = "获取任务的DAG数据", description = "获取任务的依赖关系和后续任务")
    public Result<WorkTaskQueryService.WorkTaskDAGData> getTaskDAG(@PathVariable Long id) {
        WorkTaskQueryService.WorkTaskDAGData dagData = workTaskQueryService.getTaskDAG(id);
        return Result.success(dagData);
    }

    @PostMapping
    @Operation(summary = "创建工作任务", description = "手动创建工作任务（可选）")
    public Result<WorkTask> createTask(@Valid @RequestBody CreateTaskRequest request) {
        WorkTask task = workTaskService.createTask(
            request.getIterationId(),
            request.getTaskType(),
            request.getTitle(),
            request.getDescription(),
            request.getPriority(),
            request.getAssigneeId(),
            request.getEstimatedDuration(),
            request.getRelatedRequirementId(),
            request.getRelatedReviewId()
        );
        return Result.success(task);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新工作任务", description = "更新工作任务信息")
    public Result<WorkTask> updateTask(
        @PathVariable Long id,
        @Valid @RequestBody UpdateTaskRequest request
    ) {
        WorkTask task = workTaskService.updateTask(
            id,
            request.getTitle(),
            request.getDescription(),
            request.getPriority(),
            request.getEstimatedDuration(),
            request.getRelatedRequirementId(),
            request.getRelatedReviewId(),
            request.getPlannedEndTime()
        );
        return Result.success(task);
    }

    @PutMapping("/{id}/assign")
    @Operation(summary = "分配任务", description = "分配任务给执行人")
    public Result<WorkTask> assignTask(
        @PathVariable Long id,
        @Valid @RequestBody AssignTaskRequest request
    ) {
        WorkTask task = workTaskService.assignTask(id, request.getAssigneeId());
        return Result.success(task);
    }

    @PutMapping("/{id}/start")
    @Operation(summary = "开始任务", description = "开始执行任务（会检查依赖任务是否完成）")
    public Result<WorkTask> startTask(@PathVariable Long id) {
        WorkTask task = workTaskService.startTask(id);
        return Result.success(task);
    }

    @PutMapping("/{id}/complete")
    @Operation(summary = "完成任务", description = "完成任务（会触发后续任务检查）")
    public Result<WorkTask> completeTask(@PathVariable Long id) {
        WorkTask task = workTaskService.completeTask(id);
        return Result.success(task);
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消任务", description = "取消任务")
    public Result<WorkTask> cancelTask(@PathVariable Long id) {
        WorkTask task = workTaskService.cancelTask(id);
        return Result.success(task);
    }

    @Data
    static class CreateTaskRequest {
        @NotNull(message = "迭代ID不能为空")
        private Long iterationId;

        @NotBlank(message = "任务类型不能为空")
        private String taskType;

        @NotBlank(message = "任务标题不能为空")
        private String title;

        private String description;

        private String priority;

        private Long assigneeId;

        private Integer estimatedDuration;

        private Long relatedRequirementId;

        private Long relatedReviewId;
    }

    @Data
    static class UpdateTaskRequest {
        private String title;

        private String description;

        private String priority;

        private Integer estimatedDuration;

        private Long relatedRequirementId;

        private Long relatedReviewId;

        private java.time.LocalDateTime plannedEndTime;
    }

    @Data
    static class AssignTaskRequest {
        @NotNull(message = "执行人ID不能为空")
        private Long assigneeId;
    }
}

