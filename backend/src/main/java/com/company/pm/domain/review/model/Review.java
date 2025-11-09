package com.company.pm.domain.review.model;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 评审聚合根
 */
@Data
public class Review {
    
    /**
     * 评审ID
     */
    private Long id;
    
    /**
     * 评审编号
     */
    private String reviewNumber;
    
    /**
     * 评审类型：requirement-需求评审, ui-UI评审, outline_design-概要设计评审, tech_design-技术设计评审, test-测试分析评审, release-发布方案评审
     */
    private String reviewType;
    
    /**
     * 评审名称
     */
    private String reviewName;
    
    /**
     * 关联类型：requirement-需求, design-设计, test_plan-测试计划, release_plan-发布计划
     */
    private String relatedType;
    
    /**
     * 关联ID
     */
    private Long relatedId;
    
    /**
     * 状态：pending-待定, scheduled-已安排, in_progress-进行中, approved-已通过, rejected-已拒绝, revision-需修订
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
    
    /**
     * 参与者列表
     */
    private List<ReviewParticipant> participants = new ArrayList<>();
    
    /**
     * 安排评审
     */
    public void schedule(LocalDateTime scheduledDate) {
        if (!"pending".equals(this.status)) {
            throw new IllegalStateException("只有待定状态的评审才能安排");
        }
        this.status = "scheduled";
        this.scheduledDate = scheduledDate;
    }
    
    /**
     * 开始评审
     */
    public void start() {
        if (!"scheduled".equals(this.status)) {
            throw new IllegalStateException("只有已安排状态的评审才能开始");
        }
        this.status = "in_progress";
        this.actualStartTime = LocalDateTime.now();
    }
    
    /**
     * 完成评审
     */
    public void complete(String decision, String conclusion, String nextSteps) {
        if (!"in_progress".equals(this.status)) {
            throw new IllegalStateException("只有进行中状态的评审才能完成");
        }
        this.status = "approved".equals(decision) ? "approved" : "rejected";
        this.decision = decision;
        this.conclusion = conclusion;
        this.nextSteps = nextSteps;
        this.actualEndTime = LocalDateTime.now();
    }
    
    /**
     * 添加参与者
     */
    public void addParticipant(ReviewParticipant participant) {
        this.participants.add(participant);
    }
}

