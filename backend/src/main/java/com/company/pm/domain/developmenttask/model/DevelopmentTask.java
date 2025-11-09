package com.company.pm.domain.developmenttask.model;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 研发子任务聚合根
 */
@Data
public class DevelopmentTask {
    
    /**
     * 任务ID
     */
    private Long id;
    
    /**
     * 任务编号
     */
    private String taskNumber;
    
    /**
     * 需求ID
     */
    private Long requirementId;
    
    /**
     * 标题
     */
    private String title;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * 状态: pending-待分配, assigned-已分配, in_progress-进行中, testing-测试中, completed-已完成, closed-已关闭
     */
    private String status;
    
    /**
     * 优先级：P0/P1/P2/P3
     */
    private String priority;
    
    /**
     * 架构师ID（创建人）
     */
    private Long architectId;
    
    /**
     * 分配给研发经理或研发人员ID
     */
    private Long assigneeId;
    
    /**
     * 分配类型: dev_leader-研发经理, developer-研发人员
     */
    private String assigneeType;
    
    /**
     * 预估工作量（人天）
     */
    private BigDecimal estimatedWorkload;
    
    /**
     * 实际工作量（人天）
     */
    private BigDecimal actualWorkload;
    
    /**
     * 技术设计文档链接
     */
    private String technicalDesignUrl;
    
    /**
     * 关联代码分支ID
     */
    private Long codeBranchId;
    
    /**
     * 关联技术评审ID
     */
    private Long reviewId;
    
    /**
     * 开始日期
     */
    private LocalDate startDate;
    
    /**
     * 结束日期
     */
    private LocalDate endDate;
    
    /**
     * 完成时间
     */
    private LocalDateTime completedAt;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 分配任务给研发经理或研发人员
     */
    public void assignTo(Long assigneeId, String assigneeType) {
        if (assigneeId == null) {
            throw new IllegalStateException("分配人ID不能为空");
        }
        if (!"dev_leader".equals(assigneeType) && !"developer".equals(assigneeType)) {
            throw new IllegalStateException("分配类型必须是dev_leader或developer");
        }
        this.assigneeId = assigneeId;
        this.assigneeType = assigneeType;
        this.status = "assigned";
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 开始任务
     */
    public void start() {
        if (!"assigned".equals(this.status) && !"pending".equals(this.status)) {
            throw new IllegalStateException("只有待分配或已分配状态的任务才能开始");
        }
        this.status = "in_progress";
        if (this.startDate == null) {
            this.startDate = LocalDate.now();
        }
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 完成任务
     */
    public void complete() {
        if (!"in_progress".equals(this.status) && !"testing".equals(this.status)) {
            throw new IllegalStateException("只有进行中或测试中状态的任务才能完成");
        }
        this.status = "completed";
        this.completedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 关联技术评审
     */
    public void linkReview(Long reviewId) {
        this.reviewId = reviewId;
        this.updatedAt = LocalDateTime.now();
    }
}

