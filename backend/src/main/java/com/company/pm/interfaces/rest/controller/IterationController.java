package com.company.pm.interfaces.rest.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.application.iteration.IterationQueryService;
import com.company.pm.application.iteration.IterationService;
import com.company.pm.common.result.Result;
import com.company.pm.common.util.PaginatedData;
import com.company.pm.domain.iteration.model.Iteration;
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

@RestController
@RequestMapping("/iterations")
@RequiredArgsConstructor
@Tag(name = "迭代管理")
public class IterationController {

    private final IterationQueryService iterationQueryService;
    private final IterationService iterationService;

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

    @GetMapping("/{id}")
    @Operation(summary = "迭代详情", description = "根据ID查询迭代详情")
    public Result<Iteration> iterationDetail(@PathVariable Long id) {
        return iterationQueryService
            .getIterationDetail(id)
            .map(Result::success)
            .orElseGet(() -> Result.fail(3000, "迭代不存在"));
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
}
