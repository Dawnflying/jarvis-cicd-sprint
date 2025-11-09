package com.company.pm.domain.requirement.model;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 需求聚合根
 */
@Data
public class Requirement {
    
    /**
     * 需求ID
     */
    private Long id;
    
    /**
     * 需求编号
     */
    private String reqNumber;
    
    /**
     * 标题
     */
    private String title;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * 类型：feature-主功能, hotfix-紧急修复, small_feature-小功能
     */
    private String type;
    
    /**
     * 优先级：P0/P1/P2/P3
     */
    private String priority;
    
    /**
     * 流程类型: fast_track-快速通道, standard_track-标准通道
     */
    private String workflowType;
    
    /**
     * 状态（简化后的核心状态）
     */
    private String status;
    
    /**
     * 子状态: 用于详细状态描述，如ui_designing, outline_designing等
     */
    private String subStatus;
    
    /**
     * 是否启用自动状态流转
     */
    private Boolean autoTransitionEnabled;
    
    /**
     * 迭代ID
     */
    private Long iterationId;
    
    /**
     * 创建人ID
     */
    private Long creatorId;
    
    /**
     * 架构师ID
     */
    private Long architectId;
    
    /**
     * 产品经理ID
     */
    private Long productManagerId;
    
    /**
     * 开发负责人ID
     */
    private Long devLeaderId;
    
    /**
     * 测试负责人ID
     */
    private Long testerId;
    
    /**
     * 预估工作量（人天）
     */
    private BigDecimal estimatedWorkload;
    
    /**
     * 实际工作量（人天）
     */
    private BigDecimal actualWorkload;
    
    /**
     * PRD文档链接
     */
    private String prdUrl;
    
    /**
     * 验收标准
     */
    private String acceptanceCriteria;
    
    /**
     * 业务价值：high/medium/low
     */
    private String businessValue;
    
    /**
     * 技术复杂度：high/medium/low
     */
    private String technicalComplexity;
    
    /**
     * 标签
     */
    private List<String> tags = new ArrayList<>();
 
    /**
     * 父需求ID
     */
    private Long parentId;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 提交评审
     */
    public void submitForReview() {
        if (!"draft".equals(this.status)) {
            throw new IllegalStateException("只有草稿状态的需求才能提交评审");
        }
        if ("fast_track".equals(this.workflowType)) {
            this.status = "quick_review";
        } else {
            this.status = "reviewing";
        }
    }
    
    /**
     * 更新状态（优化后的简化状态流转）
     */
    public void updateStatus(String newStatus, String subStatus, Long operatorId, String comment) {
        // 状态流转验证逻辑
        if (!canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                String.format("状态不能从 %s 流转到 %s", this.status, newStatus)
            );
        }
        this.status = newStatus;
        this.subStatus = subStatus;
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 检查是否可以流转到目标状态（优化后的简化状态流转规则）
     */
    public boolean canTransitionTo(String targetStatus) {
        // 快速通道状态流转规则
        if ("fast_track".equals(this.workflowType)) {
            return canTransitionFastTrack(targetStatus);
        }
        
        // 标准通道状态流转规则
        return canTransitionStandardTrack(targetStatus);
    }
    
    /**
     * 快速通道状态流转规则
     */
    private boolean canTransitionFastTrack(String targetStatus) {
        switch (this.status) {
            case "draft":
                return "quick_review".equals(targetStatus);
            case "quick_review":
                return "developing".equals(targetStatus) || "rejected".equals(targetStatus);
            case "developing":
                return "testing".equals(targetStatus);
            case "testing":
                return "pending_release".equals(targetStatus) || "developing".equals(targetStatus);
            case "pending_release":
                return "released".equals(targetStatus);
            case "released":
                return "closed".equals(targetStatus);
            case "rejected":
                return "draft".equals(targetStatus);
            default:
                return false;
        }
    }
    
    /**
     * 标准通道状态流转规则（简化后）
     */
    private boolean canTransitionStandardTrack(String targetStatus) {
        switch (this.status) {
            case "draft":
                return "reviewing".equals(targetStatus);
            case "reviewing":
                return "approved".equals(targetStatus) || "rejected".equals(targetStatus);
            case "approved":
                return "designing".equals(targetStatus);
            case "designing":
                return "design_reviewing".equals(targetStatus);
            case "design_reviewing":
                return "design_approved".equals(targetStatus) || "designing".equals(targetStatus);
            case "design_approved":
                return "developing".equals(targetStatus);
            case "developing":
                return "testing".equals(targetStatus);
            case "testing":
                return "pending_release".equals(targetStatus) || "developing".equals(targetStatus);
            case "pending_release":
                return "released".equals(targetStatus);
            case "released":
                return "closed".equals(targetStatus);
            case "rejected":
                return "draft".equals(targetStatus);
            default:
                return false;
        }
    }
}

