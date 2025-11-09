package com.company.pm.domain.review.model;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评审参与者
 */
@Data
public class ReviewParticipant {
    
    /**
     * 参与者ID
     */
    private Long id;
    
    /**
     * 评审ID
     */
    private Long reviewId;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 角色：reviewer-评审人, approver-批准人, observer-观察者, presenter-汇报人
     */
    private String role;
    
    /**
     * 是否必须参加
     */
    private Boolean isRequired;
    
    /**
     * 参会状态
     */
    private String attendanceStatus;
    
    /**
     * 投票：approve-同意, reject-拒绝, abstain-弃权, conditional-有条件同意
     */
    private String vote;
    
    /**
     * 意见
     */
    private String comment;
    
    /**
     * 评审时间
     */
    private LocalDateTime reviewedAt;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}

