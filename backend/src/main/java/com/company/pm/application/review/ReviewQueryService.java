package com.company.pm.application.review;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.application.review.dto.ReviewDto;
import com.company.pm.domain.review.model.Review;
import com.company.pm.domain.review.repository.ReviewRepository;
import com.company.pm.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 评审查询服务
 */
@Service
@RequiredArgsConstructor
public class ReviewQueryService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    /**
     * 分页查询评审列表
     */
    public Page<ReviewDto> listReviews(int page, int size, String reviewType, String status, Long participantId,
                                     LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime endDateTime = endDate != null ? endDate.atTime(23, 59, 59) : null;
        
        Page<Review> reviews = reviewRepository.findReviews(page, size, reviewType, status, participantId,
                startDateTime, endDateTime);
        
        // 转换为DTO并加载关联数据
        List<ReviewDto> dtos = reviews.getRecords().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
        
        Page<ReviewDto> dtoPage = new Page<>(reviews.getCurrent(), reviews.getSize(), reviews.getTotal());
        dtoPage.setRecords(dtos);
        return dtoPage;
    }

    /**
     * 查询评审详情
     */
    public Optional<ReviewDto> getReviewDetail(Long id) {
        return reviewRepository.findById(id)
                .map(this::toDto);
    }

    /**
     * 转换为DTO
     */
    private ReviewDto toDto(Review review) {
        ReviewDto dto = ReviewDto.from(review);
        
        // 加载发起人信息
        if (review.getInitiatorId() != null) {
            userRepository.findById(review.getInitiatorId())
                    .ifPresent(user -> {
                        ReviewDto.UserSummaryDto initiator = new ReviewDto.UserSummaryDto();
                        initiator.setId(user.getId());
                        initiator.setRealName(user.getRealName());
                        initiator.setAvatarUrl(user.getAvatarUrl());
                        dto.setInitiator(initiator);
                    });
        }
        
        // 加载参与者信息
        if (review.getParticipants() != null && !review.getParticipants().isEmpty()) {
            List<ReviewDto.ReviewParticipantDto> participantDtos = review.getParticipants().stream()
                    .map(participant -> {
                        ReviewDto.ReviewParticipantDto participantDto = new ReviewDto.ReviewParticipantDto();
                        participantDto.setRole(participant.getRole());
                        participantDto.setVote(participant.getVote());
                        participantDto.setComment(participant.getComment());
                        participantDto.setIsRequired(participant.getIsRequired());
                        
                        // 加载用户信息
                        if (participant.getUserId() != null) {
                            userRepository.findById(participant.getUserId())
                                    .ifPresent(user -> {
                                        ReviewDto.UserSummaryDto userDto = new ReviewDto.UserSummaryDto();
                                        userDto.setId(user.getId());
                                        userDto.setRealName(user.getRealName());
                                        userDto.setAvatarUrl(user.getAvatarUrl());
                                        participantDto.setUser(userDto);
                                    });
                        }
                        
                        return participantDto;
                    })
                    .collect(Collectors.toList());
            dto.setParticipants(participantDtos);
        }
        
        return dto;
    }
}

