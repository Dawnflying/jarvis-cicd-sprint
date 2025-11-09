package com.company.pm.application.review;

import com.company.pm.common.util.NumberGeneratorService;
import com.company.pm.domain.review.model.Review;
import com.company.pm.domain.review.model.ReviewParticipant;
import com.company.pm.domain.review.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 评审应用服务
 */
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final NumberGeneratorService numberGeneratorService;

    /**
     * 创建评审
     */
    public Review createReview(String reviewType, String reviewName,
                               String relatedType, Long relatedId, Long initiatorId,
                               LocalDateTime scheduledDate, String meetingRoom, String meetingUrl,
                               List<ParticipantRequest> participants) {
        Review review = new Review();
        review.setReviewNumber(numberGeneratorService.generateReviewNumber());
        review.setReviewType(reviewType);
        review.setReviewName(reviewName);
        review.setRelatedType(relatedType);
        review.setRelatedId(relatedId);
        review.setStatus("pending");
        review.setInitiatorId(initiatorId);
        review.setScheduledDate(scheduledDate);
        review.setMeetingRoom(meetingRoom);
        review.setMeetingUrl(meetingUrl);
        review.setCreatedAt(LocalDateTime.now());
        review.setUpdatedAt(LocalDateTime.now());
        
        // 设置参与者
        if (participants != null && !participants.isEmpty()) {
            List<ReviewParticipant> reviewParticipants = new ArrayList<>();
            for (ParticipantRequest participantRequest : participants) {
                ReviewParticipant participant = new ReviewParticipant();
                participant.setUserId(participantRequest.getUserId());
                participant.setRole(participantRequest.getRole());
                participant.setIsRequired(participantRequest.getIsRequired());
                participant.setCreatedAt(LocalDateTime.now());
                reviewParticipants.add(participant);
            }
            review.setParticipants(reviewParticipants);
        }
        
        return reviewRepository.save(review);
    }

    @lombok.Data
    public static class ParticipantRequest {
        private Long userId;
        private String role;
        private Boolean isRequired;
    }
}

