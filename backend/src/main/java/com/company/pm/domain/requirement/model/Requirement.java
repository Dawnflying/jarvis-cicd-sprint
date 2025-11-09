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
     * 状态
     */
    private String status;
    
    /**
     * 迭代ID
     */
    private Long iterationId;
    
    /**
     * 创建人ID
     */
    private Long creatorId;
    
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
        this.status = "pending_review";
    }
    
    /**
     * 更新状态
     */
    public void updateStatus(String newStatus, Long operatorId, String comment) {
        // 状态流转验证逻辑
        if (!canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                String.format("状态不能从 %s 流转到 %s", this.status, newStatus)
            );
        }
        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 检查是否可以流转到目标状态
     */
    public boolean canTransitionTo(String targetStatus) {
        // 简化的状态流转规则，实际应该使用状态机
        switch (this.status) {
            case "draft":
                return "pending_review".equals(targetStatus);
            case "pending_review":
                return "reviewing".equals(targetStatus) || "rejected".equals(targetStatus);
            case "reviewing":
                return "approved".equals(targetStatus) || "rejected".equals(targetStatus);
            case "approved":
                return "ui_designing".equals(targetStatus);
            case "ui_designing":
                return "ui_design_reviewing".equals(targetStatus);
            case "ui_design_reviewing":
                return "ui_design_approved".equals(targetStatus) || "ui_design_rejected".equals(targetStatus);
            case "ui_design_approved":
                return "outline_designing".equals(targetStatus);
            case "outline_designing":
                return "outline_design_reviewing".equals(targetStatus);
            case "outline_design_reviewing":
                return "outline_design_approved".equals(targetStatus) || "outline_design_rejected".equals(targetStatus);
            case "outline_design_approved":
                return "tech_designing".equals(targetStatus);
            case "tech_designing":
                return "tech_design_reviewing".equals(targetStatus);
            case "tech_design_reviewing":
                return "tech_design_approved".equals(targetStatus) || "tech_design_rejected".equals(targetStatus);
            case "tech_design_approved":
                return "developing".equals(targetStatus);
            case "developing":
                return "test_analyzing".equals(targetStatus);
            case "test_analyzing":
                return "test_analysis_reviewing".equals(targetStatus);
            case "test_analysis_reviewing":
                return "test_analysis_approved".equals(targetStatus) || "test_analysis_rejected".equals(targetStatus);
            case "test_analysis_approved":
                return "testing".equals(targetStatus);
            case "testing":
                return "pending_release".equals(targetStatus);
            case "pending_release":
                return "released".equals(targetStatus);
            case "released":
                return "closed".equals(targetStatus);
            default:
                return false;
        }
    }
}

