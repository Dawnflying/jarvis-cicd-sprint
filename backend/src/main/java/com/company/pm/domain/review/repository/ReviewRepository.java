package com.company.pm.domain.review.repository;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.review.model.Review;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 评审仓储接口
 */
public interface ReviewRepository {
    
    /**
     * 分页查询评审列表
     */
    Page<Review> findReviews(int page, int size, String reviewType, String status, Long participantId, 
                             LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 根据ID查询评审
     */
    Optional<Review> findById(Long id);

    /**
     * 保存评审
     */
    Review save(Review review);
}

