package com.company.pm.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评审表实体
 */
@Data
@TableName("reviews")
public class ReviewEntity {
    
    /**
     * 评审ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 评审编号
     */
    private String reviewNumber;
    
    /**
     * 评审类型
     */
    private String reviewType;
    
    /**
     * 评审名称
     */
    private String reviewName;
    
    /**
     * 关联类型
     */
    private String relatedType;
    
    /**
     * 关联ID
     */
    private Long relatedId;
    
    /**
     * 状态
     */
    private String status;
    
    /**
     * 发起人ID
     */
    private Long initiatorId;
    
    /**
     * 计划时间
     */
    private LocalDateTime scheduledDate;
    
    /**
     * 实际开始时间
     */
    private LocalDateTime actualStartTime;
    
    /**
     * 实际结束时间
     */
    private LocalDateTime actualEndTime;
    
    /**
     * 会议室
     */
    private String meetingRoom;
    
    /**
     * 会议链接
     */
    private String meetingUrl;
    
    /**
     * 飞书事件ID
     */
    private String feishuEventId;
    
    /**
     * 评审材料（JSON）
     */
    private String reviewMaterials;
    
    /**
     * 结论
     */
    private String conclusion;
    
    /**
     * 决策
     */
    private String decision;
    
    /**
     * 后续步骤
     */
    private String nextSteps;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}

