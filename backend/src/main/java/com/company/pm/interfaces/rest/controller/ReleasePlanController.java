package com.company.pm.interfaces.rest.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.application.release.ReleasePlanQueryService;
import com.company.pm.application.release.ReleasePlanService;
import com.company.pm.application.release.dto.ReleasePlanDto;
import com.company.pm.common.result.Result;
import com.company.pm.common.util.PaginatedData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 发布计划控制器
 */
@RestController
@RequestMapping("/release-plans")
@RequiredArgsConstructor
@Tag(name = "发布管理", description = "发布计划相关接口")
public class ReleasePlanController {

    private final ReleasePlanQueryService releasePlanQueryService;
    private final ReleasePlanService releasePlanService;

    @GetMapping
    @Operation(summary = "发布计划列表", description = "分页查询发布计划列表")
    public Result<PaginatedData<ReleasePlanDto>> listReleasePlans(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) Long iterationId,
        @RequestParam(required = false) String releaseType,
        @RequestParam(required = false) String status
    ) {
        Page<ReleasePlanDto> result = releasePlanQueryService.listReleasePlans(page, size, iterationId, releaseType, status);
        return Result.success(PaginatedData.from(result));
    }

    @PostMapping
    @Operation(summary = "创建发布计划", description = "创建新的发布计划")
    public Result<ReleasePlanDto> createReleasePlan(@Valid @RequestBody CreateReleasePlanRequest request) {
        LocalDate plannedDate = request.getPlannedDate() != null ? LocalDate.parse(request.getPlannedDate()) : null;
        LocalDateTime releaseWindowStart = request.getReleaseWindowStart() != null 
            ? LocalDateTime.parse(request.getReleaseWindowStart()) : null;
        LocalDateTime releaseWindowEnd = request.getReleaseWindowEnd() != null 
            ? LocalDateTime.parse(request.getReleaseWindowEnd()) : null;
        
        com.company.pm.domain.release.model.ReleasePlan releasePlan = releasePlanService.createReleasePlan(
            request.getIterationId(),
            request.getReleaseName(),
            request.getReleaseType(),
            plannedDate,
            releaseWindowStart,
            releaseWindowEnd,
            request.getReleaseManagerId(),
            request.getReviewId(),
            request.getEnvironment(),
            request.getReleaseNotes(),
            request.getRollbackPlan(),
            request.getRiskAssessment(),
            request.getVersion(),
            request.getBuildNumber()
        );
        
        return releasePlanQueryService.getReleasePlanDetail(releasePlan.getId())
            .map(Result::success)
            .orElseGet(() -> Result.fail(3000, "创建失败"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新发布计划", description = "更新发布计划信息")
    public Result<ReleasePlanDto> updateReleasePlan(@PathVariable Long id, @Valid @RequestBody UpdateReleasePlanRequest request) {
        LocalDate plannedDate = request.getPlannedDate() != null ? LocalDate.parse(request.getPlannedDate()) : null;
        LocalDateTime releaseWindowStart = request.getReleaseWindowStart() != null 
            ? LocalDateTime.parse(request.getReleaseWindowStart()) : null;
        LocalDateTime releaseWindowEnd = request.getReleaseWindowEnd() != null 
            ? LocalDateTime.parse(request.getReleaseWindowEnd()) : null;
        
        com.company.pm.domain.release.model.ReleasePlan releasePlan = releasePlanService.updateReleasePlan(
            id,
            request.getIterationId(),
            request.getReleaseName(),
            request.getReleaseType(),
            plannedDate,
            releaseWindowStart,
            releaseWindowEnd,
            request.getReleaseManagerId(),
            request.getReviewId(),
            request.getEnvironment(),
            request.getReleaseNotes(),
            request.getRollbackPlan(),
            request.getRiskAssessment(),
            request.getVersion(),
            request.getBuildNumber()
        );
        
        return releasePlanQueryService.getReleasePlanDetail(releasePlan.getId())
            .map(Result::success)
            .orElseGet(() -> Result.fail(3000, "更新失败"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "发布计划详情", description = "根据ID查询发布计划详情")
    public Result<ReleasePlanDto> releasePlanDetail(@PathVariable Long id) {
        return releasePlanQueryService
            .getReleasePlanDetail(id)
            .map(Result::success)
            .orElseGet(() -> Result.fail(3000, "发布计划不存在"));
    }

    @Data
    static class CreateReleasePlanRequest {
        private Long iterationId;
        
        @NotBlank(message = "发布名称不能为空")
        private String releaseName;
        
        @NotBlank(message = "发布类型不能为空")
        private String releaseType;
        
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private String plannedDate;
        
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        private String releaseWindowStart;
        
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        private String releaseWindowEnd;
        
        private Long releaseManagerId;
        
        private Long reviewId;
        
        private String environment;
        
        private String releaseNotes;
        
        private String rollbackPlan;
        
        private String riskAssessment;
        
        private String version;
        
        private String buildNumber;
    }

    @Data
    static class UpdateReleasePlanRequest {
        private Long iterationId;
        
        @NotBlank(message = "发布名称不能为空")
        private String releaseName;
        
        @NotBlank(message = "发布类型不能为空")
        private String releaseType;
        
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private String plannedDate;
        
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        private String releaseWindowStart;
        
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        private String releaseWindowEnd;
        
        private Long releaseManagerId;
        
        private Long reviewId;
        
        private String environment;
        
        private String releaseNotes;
        
        private String rollbackPlan;
        
        private String riskAssessment;
        
        private String version;
        
        private String buildNumber;
    }
}

