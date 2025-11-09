package com.company.pm.interfaces.rest.controller;

import com.company.pm.application.statistics.StatisticsService;
import com.company.pm.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 统计控制器
 */
@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
@Tag(name = "数据统计", description = "统计相关接口")
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/tasks")
    @Operation(summary = "任务统计", description = "获取任务统计数据")
    public Result<StatisticsService.TaskStatistics> getTaskStatistics(
        @RequestParam(required = false) Long iterationId
    ) {
        StatisticsService.TaskStatistics statistics = statisticsService.getTaskStatistics(iterationId);
        return Result.success(statistics);
    }

    @GetMapping("/assignee-workload")
    @Operation(summary = "执行人负载统计", description = "获取各个执行人的任务负载统计")
    public Result<StatisticsService.AssigneeWorkloadStatistics> getAssigneeWorkloadStatistics(
        @RequestParam(required = false) Long iterationId
    ) {
        StatisticsService.AssigneeWorkloadStatistics statistics = statisticsService.getAssigneeWorkloadStatistics(iterationId);
        return Result.success(statistics);
    }

    @GetMapping("/requirements-gantt")
    @Operation(summary = "需求甘特图数据", description = "获取需求的甘特图数据")
    public Result<StatisticsService.RequirementGanttData> getRequirementGanttData(
        @RequestParam(required = false) Long iterationId
    ) {
        StatisticsService.RequirementGanttData data = statisticsService.getRequirementGanttData(iterationId);
        return Result.success(data);
    }
}

