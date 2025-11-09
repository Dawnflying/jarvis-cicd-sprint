package com.company.pm.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.review.model.Review;
import com.company.pm.domain.review.model.ReviewParticipant;
import com.company.pm.domain.review.repository.ReviewRepository;
import com.company.pm.infrastructure.persistence.entity.ReviewEntity;
import com.company.pm.infrastructure.persistence.entity.ReviewParticipantEntity;
import com.company.pm.infrastructure.persistence.mapper.ReviewMapper;
import com.company.pm.infrastructure.persistence.mapper.ReviewParticipantMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * MyBatis评审仓储实现
 */
@Repository
@RequiredArgsConstructor
public class MybatisReviewRepository implements ReviewRepository {

    private final ReviewMapper reviewMapper;
    private final ReviewParticipantMapper reviewParticipantMapper;

    @Override
    public Page<Review> findReviews(int page, int size, String reviewType, String status, Long participantId,
                                   LocalDateTime startDate, LocalDateTime endDate) {
        Page<ReviewEntity> entityPage = reviewMapper.selectPage(
            new Page<>(page, size),
            buildQuery(reviewType, status, participantId, startDate, endDate)
        );
        Page<Review> domainPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        // 列表查询不加载参与者信息，提升性能
        domainPage.setRecords(entityPage.getRecords().stream().map(this::toDomain).collect(Collectors.toList()));
        return domainPage;
    }

    @Override
    public Optional<Review> findById(Long id) {
        ReviewEntity entity = reviewMapper.selectById(id);
        if (entity == null) {
            return Optional.empty();
        }
        Review review = toDomain(entity);
        // 加载参与者列表
        loadParticipants(review);
        return Optional.of(review);
    }

    private LambdaQueryWrapper<ReviewEntity> buildQuery(String reviewType, String status, Long participantId,
                                                       LocalDateTime startDate, LocalDateTime endDate) {
        LambdaQueryWrapper<ReviewEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ReviewEntity::getScheduledDate);
        wrapper.orderByDesc(ReviewEntity::getCreatedAt);
        
        if (reviewType != null && !reviewType.isBlank()) {
            wrapper.eq(ReviewEntity::getReviewType, reviewType);
        }
        if (status != null && !status.isBlank()) {
            wrapper.eq(ReviewEntity::getStatus, status);
        }
        if (startDate != null) {
            wrapper.ge(ReviewEntity::getScheduledDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(ReviewEntity::getScheduledDate, endDate);
        }
        // 如果指定了参与者ID，需要通过关联表查询
        if (participantId != null) {
            List<Long> reviewIds = reviewParticipantMapper.selectList(
                new LambdaQueryWrapper<ReviewParticipantEntity>()
                    .eq(ReviewParticipantEntity::getUserId, participantId)
                    .select(ReviewParticipantEntity::getReviewId)
            ).stream().map(ReviewParticipantEntity::getReviewId).distinct().collect(Collectors.toList());
            if (reviewIds.isEmpty()) {
                // 如果没有找到任何评审，返回空结果
                wrapper.eq(ReviewEntity::getId, -1L);
            } else {
                wrapper.in(ReviewEntity::getId, reviewIds);
            }
        }
        return wrapper;
    }

    private Review toDomain(ReviewEntity entity) {
        Review review = new Review();
        review.setId(entity.getId());
        review.setReviewNumber(entity.getReviewNumber());
        review.setReviewType(entity.getReviewType());
        review.setReviewName(entity.getReviewName());
        review.setRelatedType(entity.getRelatedType());
        review.setRelatedId(entity.getRelatedId());
        review.setStatus(entity.getStatus());
        review.setInitiatorId(entity.getInitiatorId());
        review.setScheduledDate(entity.getScheduledDate());
        review.setActualStartTime(entity.getActualStartTime());
        review.setActualEndTime(entity.getActualEndTime());
        review.setMeetingRoom(entity.getMeetingRoom());
        review.setMeetingUrl(entity.getMeetingUrl());
        review.setFeishuEventId(entity.getFeishuEventId());
        review.setReviewMaterials(entity.getReviewMaterials());
        review.setConclusion(entity.getConclusion());
        review.setDecision(entity.getDecision());
        review.setNextSteps(entity.getNextSteps());
        review.setCreatedAt(entity.getCreatedAt());
        review.setUpdatedAt(entity.getUpdatedAt());
        return review;
    }

    private void loadParticipants(Review review) {
        List<ReviewParticipantEntity> participantEntities = reviewParticipantMapper.selectByReviewId(review.getId());
        List<ReviewParticipant> participants = participantEntities.stream()
            .map(this::toParticipantDomain)
            .collect(Collectors.toList());
        review.setParticipants(participants);
    }

    private ReviewParticipant toParticipantDomain(ReviewParticipantEntity entity) {
        ReviewParticipant participant = new ReviewParticipant();
        participant.setId(entity.getId());
        participant.setReviewId(entity.getReviewId());
        participant.setUserId(entity.getUserId());
        participant.setRole(entity.getRole());
        participant.setIsRequired(entity.getIsRequired());
        participant.setAttendanceStatus(entity.getAttendanceStatus());
        participant.setVote(entity.getVote());
        participant.setComment(entity.getComment());
        participant.setReviewedAt(entity.getReviewedAt());
        participant.setCreatedAt(entity.getCreatedAt());
        return participant;
    }

    private ReviewEntity toEntity(Review review) {
        ReviewEntity entity = new ReviewEntity();
        entity.setId(review.getId());
        entity.setReviewNumber(review.getReviewNumber());
        entity.setReviewType(review.getReviewType());
        entity.setReviewName(review.getReviewName());
        entity.setRelatedType(review.getRelatedType());
        entity.setRelatedId(review.getRelatedId());
        entity.setStatus(review.getStatus());
        entity.setInitiatorId(review.getInitiatorId());
        entity.setScheduledDate(review.getScheduledDate());
        entity.setActualStartTime(review.getActualStartTime());
        entity.setActualEndTime(review.getActualEndTime());
        entity.setMeetingRoom(review.getMeetingRoom());
        entity.setMeetingUrl(review.getMeetingUrl());
        entity.setFeishuEventId(review.getFeishuEventId());
        entity.setReviewMaterials(review.getReviewMaterials());
        entity.setConclusion(review.getConclusion());
        entity.setDecision(review.getDecision());
        entity.setNextSteps(review.getNextSteps());
        entity.setCreatedAt(review.getCreatedAt());
        entity.setUpdatedAt(review.getUpdatedAt());
        return entity;
    }

    @Override
    public Review save(Review review) {
        ReviewEntity entity = toEntity(review);
        if (entity.getId() == null) {
            reviewMapper.insert(entity);
            review.setId(entity.getId());
            // 保存参与者
            if (review.getParticipants() != null && !review.getParticipants().isEmpty()) {
                for (ReviewParticipant participant : review.getParticipants()) {
                    ReviewParticipantEntity participantEntity = new ReviewParticipantEntity();
                    participantEntity.setReviewId(review.getId());
                    participantEntity.setUserId(participant.getUserId());
                    participantEntity.setRole(participant.getRole());
                    participantEntity.setIsRequired(participant.getIsRequired());
                    participantEntity.setCreatedAt(LocalDateTime.now());
                    reviewParticipantMapper.insert(participantEntity);
                }
            }
        } else {
            reviewMapper.updateById(entity);
            // 更新参与者：先删除旧的，再添加新的
            if (review.getParticipants() != null) {
                // 删除旧的参与者
                reviewParticipantMapper.delete(
                    new LambdaQueryWrapper<ReviewParticipantEntity>()
                        .eq(ReviewParticipantEntity::getReviewId, review.getId())
                );
                // 添加新的参与者
                if (!review.getParticipants().isEmpty()) {
                    for (ReviewParticipant participant : review.getParticipants()) {
                        ReviewParticipantEntity participantEntity = new ReviewParticipantEntity();
                        participantEntity.setReviewId(review.getId());
                        participantEntity.setUserId(participant.getUserId());
                        participantEntity.setRole(participant.getRole());
                        participantEntity.setIsRequired(participant.getIsRequired());
                        participantEntity.setCreatedAt(LocalDateTime.now());
                        reviewParticipantMapper.insert(participantEntity);
                    }
                }
            }
        }
        return review;
    }
}

