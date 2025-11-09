package com.company.pm.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评审参与者表实体
 */
@Data
@TableName("review_participants")
public class ReviewParticipantEntity {
    
    /**
     * 参与者ID
     */
    @TableId(type = IdType.AUTO)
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
     * 角色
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
     * 投票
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

