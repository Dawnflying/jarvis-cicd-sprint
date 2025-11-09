package com.company.pm.interfaces.rest.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.application.review.ReviewQueryService;
import com.company.pm.application.review.ReviewService;
import com.company.pm.application.review.dto.ReviewDto;
import com.company.pm.common.result.Result;
import com.company.pm.common.util.PaginatedData;
import com.company.pm.domain.review.model.Review;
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
import java.time.LocalDateTime;
import java.util.List;

/**
 * 评审控制器
 */
@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
@Tag(name = "评审管理", description = "评审相关接口")
public class ReviewController {

    private final ReviewQueryService reviewQueryService;
    private final ReviewService reviewService;

    @GetMapping
    @Operation(summary = "评审列表", description = "分页查询评审列表")
    public Result<PaginatedData<ReviewDto>> listReviews(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "50") int size,
        @RequestParam(required = false) String reviewType,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) Long participantId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        Page<ReviewDto> result = reviewQueryService.listReviews(page, size, reviewType, status, participantId,
                startDate, endDate);
        return Result.success(PaginatedData.from(result));
    }

    @PostMapping
    @Operation(summary = "创建评审", description = "创建新的评审")
    public Result<ReviewDto> createReview(@Valid @RequestBody CreateReviewRequest request) {
        LocalDateTime scheduledDateTime = request.getScheduledDate() != null 
            ? request.getScheduledDate().atStartOfDay() 
            : null;
        
        // 转换参与者请求
        List<ReviewService.ParticipantRequest> participantRequests = null;
        if (request.getParticipants() != null && !request.getParticipants().isEmpty()) {
            participantRequests = request.getParticipants().stream()
                .map(p -> {
                    ReviewService.ParticipantRequest pr = new ReviewService.ParticipantRequest();
                    pr.setUserId(p.getUserId());
                    pr.setRole(p.getRole());
                    pr.setIsRequired(p.getIsRequired());
                    return pr;
                })
                .toList();
        }
        
        Review review = reviewService.createReview(
            request.getReviewType(),
            request.getReviewName(),
            request.getRelatedType(),
            request.getRelatedId(),
            request.getInitiatorId(),
            scheduledDateTime,
            request.getMeetingRoom(),
            request.getMeetingUrl(),
            participantRequests
        );
        
        return reviewQueryService.getReviewDetail(review.getId())
            .map(Result::success)
            .orElseGet(() -> Result.fail(3000, "创建失败"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新评审", description = "更新评审信息")
    public Result<ReviewDto> updateReview(@PathVariable Long id, @Valid @RequestBody UpdateReviewRequest request) {
        LocalDateTime scheduledDateTime = request.getScheduledDate() != null 
            ? request.getScheduledDate().atStartOfDay() 
            : null;
        
        // 转换参与者请求
        List<ReviewService.ParticipantRequest> participantRequests = null;
        if (request.getParticipants() != null && !request.getParticipants().isEmpty()) {
            participantRequests = request.getParticipants().stream()
                .map(p -> {
                    ReviewService.ParticipantRequest pr = new ReviewService.ParticipantRequest();
                    pr.setUserId(p.getUserId());
                    pr.setRole(p.getRole());
                    pr.setIsRequired(p.getIsRequired());
                    return pr;
                })
                .toList();
        }
        
        Review review = reviewService.updateReview(
            id,
            request.getReviewType(),
            request.getReviewName(),
            request.getRelatedType(),
            request.getRelatedId(),
            request.getInitiatorId(),
            scheduledDateTime,
            request.getMeetingRoom(),
            request.getMeetingUrl(),
            participantRequests
        );
        
        return reviewQueryService.getReviewDetail(review.getId())
            .map(Result::success)
            .orElseGet(() -> Result.fail(3000, "更新失败"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "评审详情", description = "根据ID查询评审详情")
    public Result<ReviewDto> reviewDetail(@PathVariable Long id) {
        return reviewQueryService
            .getReviewDetail(id)
            .map(Result::success)
            .orElseGet(() -> Result.fail(3000, "评审不存在"));
    }

    @Data
    static class CreateReviewRequest {
        @NotBlank(message = "评审类型不能为空")
        private String reviewType;
        
        @NotBlank(message = "评审名称不能为空")
        private String reviewName;
        
        @NotBlank(message = "关联类型不能为空")
        private String relatedType;
        
        @NotNull(message = "关联ID不能为空")
        private Long relatedId;
        
        private Long initiatorId;
        
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate scheduledDate;
        
        private String meetingRoom;
        
        private String meetingUrl;
        
        private List<ParticipantRequest> participants;
    }

    @Data
    static class UpdateReviewRequest {
        @NotBlank(message = "评审类型不能为空")
        private String reviewType;
        
        @NotBlank(message = "评审名称不能为空")
        private String reviewName;
        
        @NotBlank(message = "关联类型不能为空")
        private String relatedType;
        
        @NotNull(message = "关联ID不能为空")
        private Long relatedId;
        
        private Long initiatorId;
        
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate scheduledDate;
        
        private String meetingRoom;
        
        private String meetingUrl;
        
        private List<ParticipantRequest> participants;
    }

    @Data
    static class ParticipantRequest {
        @NotNull(message = "用户ID不能为空")
        private Long userId;
        
        @NotBlank(message = "角色不能为空")
        private String role;
        
        private Boolean isRequired;
    }
}

