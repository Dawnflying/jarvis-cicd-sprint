package com.company.pm.domain.release.model;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 发布计划聚合根
 */
@Data
public class ReleasePlan {
    
    /**
     * 发布计划ID
     */
    private Long id;
    
    /**
     * 发布编号
     */
    private String releaseNumber;
    
    /**
     * 迭代ID
     */
    private Long iterationId;
    
    /**
     * 发布名称
     */
    private String releaseName;
    
    /**
     * 发布类型：week1-第一周发布, week2-第二周发布
     */
    private String releaseType;
    
    /**
     * 计划日期
     */
    private LocalDate plannedDate;
    
    /**
     * 实际日期
     */
    private LocalDate actualDate;
    
    /**
     * 发布窗口开始时间
     */
    private LocalDateTime releaseWindowStart;
    
    /**
     * 发布窗口结束时间
     */
    private LocalDateTime releaseWindowEnd;
    
    /**
     * 状态：planning-规划中, ready-就绪, releasing-发布中, completed-已完成, rollback-已回滚
     */
    private String status;
    
    /**
     * 发布经理ID
     */
    private Long releaseManagerId;
    
    /**
     * 评审ID
     */
    private Long reviewId;
    
    /**
     * 环境：production-生产环境, staging-预发布环境
     */
    private String environment;
    
    /**
     * 发布说明
     */
    private String releaseNotes;
    
    /**
     * 回滚方案
     */
    private String rollbackPlan;
    
    /**
     * 风险评估
     */
    private String riskAssessment;
    
    /**
     * 版本号
     */
    private String version;
    
    /**
     * 构建号
     */
    private String buildNumber;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 发布项列表
     */
    private List<ReleaseItem> items = new ArrayList<>();
    
    /**
     * 提交评审
     */
    public void submitForReview() {
        if (!"planning".equals(this.status)) {
            throw new IllegalStateException("只有规划中的发布计划才能提交评审");
        }
        this.status = "ready";
    }
    
    /**
     * 开始发布
     */
    public void startRelease() {
        if (!"ready".equals(this.status)) {
            throw new IllegalStateException("只有就绪状态的发布计划才能开始发布");
        }
        this.status = "releasing";
    }
    
    /**
     * 完成发布
     */
    public void complete() {
        if (!"releasing".equals(this.status)) {
            throw new IllegalStateException("只有发布中的发布计划才能完成");
        }
        this.status = "completed";
        this.actualDate = LocalDate.now();
    }
    
    /**
     * 回滚
     */
    public void rollback(String reason) {
        if (!"releasing".equals(this.status) && !"completed".equals(this.status)) {
            throw new IllegalStateException("只有发布中或已完成的发布计划才能回滚");
        }
        this.status = "rollback";
        if (reason != null && !reason.isEmpty()) {
            this.rollbackPlan = (this.rollbackPlan != null ? this.rollbackPlan + "\n" : "") + reason;
        }
    }
    
    /**
     * 添加发布项
     */
    public void addItem(ReleaseItem item) {
        this.items.add(item);
    }
    
    /**
     * 移除发布项
     */
    public void removeItem(Long itemId) {
        this.items.removeIf(item -> item.getId().equals(itemId));
    }
}

