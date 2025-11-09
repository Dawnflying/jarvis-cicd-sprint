package com.company.pm.interfaces.rest.controller;

import com.company.pm.application.worktask.WorkSubtaskService;
import com.company.pm.common.result.Result;
import com.company.pm.domain.worktask.model.WorkSubtask;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 子任务控制器
 */
@RestController
@RequestMapping("/work-subtasks")
@RequiredArgsConstructor
@Tag(name = "子任务管理", description = "子任务相关接口")
public class WorkSubtaskController {

    private final WorkSubtaskService workSubtaskService;

    @GetMapping("/work-tasks/{taskId}/subtasks")
    @Operation(summary = "查询任务的子任务列表", description = "根据工作任务ID查询所有子任务")
    public Result<List<WorkSubtask>> listSubtasks(@PathVariable Long taskId) {
        List<WorkSubtask> subtasks = workSubtaskService.listSubtasks(taskId);
        return Result.success(subtasks);
    }

    @GetMapping("/{id}")
    @Operation(summary = "子任务详情", description = "根据ID查询子任务详情")
    public Result<WorkSubtask> getSubtaskDetail(@PathVariable Long id) {
        WorkSubtask subtask = workSubtaskService.getSubtaskDetail(id);
        return Result.success(subtask);
    }

    @PostMapping("/work-tasks/{taskId}/subtasks")
    @Operation(summary = "创建子任务", description = "为工作任务创建子任务")
    public Result<WorkSubtask> createSubtask(
        @PathVariable Long taskId,
        @Valid @RequestBody CreateSubtaskRequest request
    ) {
        WorkSubtask subtask = workSubtaskService.createSubtask(
            taskId,
            request.getTitle(),
            request.getDescription(),
            request.getAssigneeId(),
            request.getEstimatedDuration(),
            request.getPlannedStartTime(),
            request.getPlannedEndTime()
        );
        return Result.success(subtask);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新子任务", description = "更新子任务信息")
    public Result<WorkSubtask> updateSubtask(
        @PathVariable Long id,
        @Valid @RequestBody UpdateSubtaskRequest request
    ) {
        WorkSubtask subtask = workSubtaskService.updateSubtask(
            id,
            request.getTitle(),
            request.getDescription(),
            request.getAssigneeId(),
            request.getEstimatedDuration(),
            request.getPlannedStartTime(),
            request.getPlannedEndTime()
        );
        return Result.success(subtask);
    }

    @PutMapping("/{id}/assign")
    @Operation(summary = "分配子任务", description = "分配子任务给执行人")
    public Result<WorkSubtask> assignSubtask(
        @PathVariable Long id,
        @Valid @RequestBody AssignSubtaskRequest request
    ) {
        WorkSubtask subtask = workSubtaskService.assignSubtask(id, request.getAssigneeId());
        return Result.success(subtask);
    }

    @PutMapping("/{id}/start")
    @Operation(summary = "开始子任务", description = "开始执行子任务")
    public Result<WorkSubtask> startSubtask(@PathVariable Long id) {
        WorkSubtask subtask = workSubtaskService.startSubtask(id);
        return Result.success(subtask);
    }

    @PutMapping("/{id}/complete")
    @Operation(summary = "完成子任务", description = "完成子任务（会检查父任务是否可以完成）")
    public Result<WorkSubtask> completeSubtask(@PathVariable Long id) {
        WorkSubtask subtask = workSubtaskService.completeSubtask(id);
        return Result.success(subtask);
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消子任务", description = "取消子任务")
    public Result<WorkSubtask> cancelSubtask(@PathVariable Long id) {
        WorkSubtask subtask = workSubtaskService.cancelSubtask(id);
        return Result.success(subtask);
    }

    @Data
    static class CreateSubtaskRequest {
        @NotBlank(message = "子任务标题不能为空")
        private String title;

        private String description;

        private Long assigneeId;

        private Integer estimatedDuration;

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        private LocalDateTime plannedStartTime;

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        private LocalDateTime plannedEndTime;
    }

    @Data
    static class UpdateSubtaskRequest {
        private String title;

        private String description;

        private Long assigneeId;

        private Integer estimatedDuration;

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        private LocalDateTime plannedStartTime;

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        private LocalDateTime plannedEndTime;
    }

    @Data
    static class AssignSubtaskRequest {
        @NotNull(message = "执行人ID不能为空")
        private Long assigneeId;
    }
}

