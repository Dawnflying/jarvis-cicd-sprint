package com.company.pm.application.review.dto;

import com.company.pm.domain.review.model.Review;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 评审DTO
 */
@Data
public class ReviewDto {
    private Long id;
    private String reviewNumber;
    private String reviewType;
    private String reviewName;
    private String relatedType;
    private Long relatedId;
    private String status;
    private String scheduledDate;
    private String meetingUrl;
    private UserSummaryDto initiator;
    private List<ReviewParticipantDto> participants = new ArrayList<>();

    @Data
    public static class UserSummaryDto {
        private Long id;
        private String realName;
        private String avatarUrl;
    }

    @Data
    public static class ReviewParticipantDto {
        private UserSummaryDto user;
        private String role;
        private String vote;
        private String comment;
        private Boolean isRequired;
    }

    public static ReviewDto from(Review review) {
        ReviewDto dto = new ReviewDto();
        dto.setId(review.getId());
        dto.setReviewNumber(review.getReviewNumber());
        dto.setReviewType(review.getReviewType());
        dto.setReviewName(review.getReviewName());
        dto.setRelatedType(review.getRelatedType());
        dto.setRelatedId(review.getRelatedId());
        dto.setStatus(review.getStatus());
        dto.setScheduledDate(review.getScheduledDate() != null ? review.getScheduledDate().toString() : null);
        dto.setMeetingUrl(review.getMeetingUrl());
        return dto;
    }
}

