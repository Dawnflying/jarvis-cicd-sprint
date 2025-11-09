package com.company.pm.interfaces.rest.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.application.iteration.IterationQueryService;
import com.company.pm.application.iteration.IterationService;
import com.company.pm.application.worktask.WorkTaskDAGService;
import com.company.pm.application.worktask.WorkTaskQueryService;
import com.company.pm.common.result.Result;
import com.company.pm.common.util.PaginatedData;
import com.company.pm.domain.iteration.model.Iteration;
import com.company.pm.domain.worktask.model.WorkTask;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/iterations")
@RequiredArgsConstructor
@Tag(name = "迭代管理")
public class IterationController {

    private final IterationQueryService iterationQueryService;
    private final IterationService iterationService;
    private final WorkTaskDAGService workTaskDAGService;
    private final WorkTaskQueryService workTaskQueryService;

    @GetMapping
    @Operation(summary = "迭代列表", description = "分页查询迭代列表")
    public Result<PaginatedData<Iteration>> listIterations(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) Integer year
    ) {
        Page<Iteration> result = iterationQueryService.listIterations(page, size, status, year);
        return Result.success(PaginatedData.from(result));
    }

    @PostMapping
    @Operation(summary = "创建迭代", description = "创建新的迭代")
    public Result<Iteration> createIteration(@Valid @RequestBody CreateIterationRequest request) {
        Iteration iteration = iterationService.createIteration(
            request.getIterationName(),
            request.getStartDate(),
            request.getEndDate(),
            request.getWeek1ReleaseDate(),
            request.getWeek2ReleaseDate(),
            request.getOwnerId(),
            request.getDescription(),
            request.getGoals()
        );
        return Result.success(iteration);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新迭代", description = "更新迭代信息")
    public Result<Iteration> updateIteration(@PathVariable Long id, @Valid @RequestBody UpdateIterationRequest request) {
        Iteration iteration = iterationService.updateIteration(
            id,
            request.getIterationName(),
            request.getStartDate(),
            request.getEndDate(),
            request.getWeek1ReleaseDate(),
            request.getWeek2ReleaseDate(),
            request.getOwnerId(),
            request.getDescription(),
            request.getGoals()
        );
        return Result.success(iteration);
    }

    @GetMapping("/{id}")
    @Operation(summary = "迭代详情", description = "根据ID查询迭代详情")
    public Result<IterationQueryService.IterationDetail> iterationDetail(@PathVariable Long id) {
        return iterationQueryService
            .getIterationDetail(id)
            .map(Result::success)
            .orElseGet(() -> Result.fail(3000, "迭代不存在"));
    }

    @PutMapping("/{id}/generate-workflow")
    @Operation(summary = "生成工作任务流", description = "基于迭代关联的需求生成工作任务流DAG图")
    public Result<List<WorkTask>> generateWorkflow(@PathVariable Long id) {
        List<WorkTask> tasks = workTaskDAGService.generateWorkflow(id);
        return Result.success(tasks);
    }

    @GetMapping("/{id}/workflow-dag")
    @Operation(summary = "获取迭代的工作流DAG图", description = "获取迭代的工作任务流DAG图数据（节点和边）")
    public Result<WorkTaskQueryService.WorkflowDAGData> getWorkflowDAG(@PathVariable Long id) {
        WorkTaskQueryService.WorkflowDAGData dagData = workTaskQueryService.getIterationWorkflowDAG(id);
        return Result.success(dagData);
    }

    @PostMapping("/{id}/requirements")
    @Operation(summary = "添加需求到迭代", description = "将需求添加到迭代的关联需求列表中")
    public Result<Iteration> addRequirement(@PathVariable Long id, @Valid @RequestBody AddRequirementRequest request) {
        Iteration iteration = iterationService.addRequirement(id, request.getRequirementId());
        return Result.success(iteration);
    }

    @DeleteMapping("/{id}/requirements/{requirementId}")
    @Operation(summary = "从迭代移除需求", description = "从迭代的关联需求列表中移除需求")
    public Result<Iteration> removeRequirement(@PathVariable Long id, @PathVariable Long requirementId) {
        Iteration iteration = iterationService.removeRequirement(id, requirementId);
        return Result.success(iteration);
    }

    @Data
    static class CreateIterationRequest {
        @NotBlank(message = "迭代名称不能为空")
        private String iterationName;

        @NotNull(message = "开始日期不能为空")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate startDate;

        @NotNull(message = "结束日期不能为空")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate endDate;

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate week1ReleaseDate;

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate week2ReleaseDate;

        private Long ownerId;

        private String description;

        private String goals;
    }

    @Data
    static class UpdateIterationRequest {
        @NotBlank(message = "迭代名称不能为空")
        private String iterationName;

        @NotNull(message = "开始日期不能为空")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate startDate;

        @NotNull(message = "结束日期不能为空")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate endDate;

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate week1ReleaseDate;

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate week2ReleaseDate;

        private Long ownerId;

        private String description;

        private String goals;
    }

    @Data
    static class AddRequirementRequest {
        @NotNull(message = "需求ID不能为空")
        private Long requirementId;
    }
}
