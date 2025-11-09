package com.company.pm.domain.worktask.model;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 子任务值对象
 */
@Data
public class WorkSubtask {
    
    /**
     * 子任务ID
     */
    private Long id;
    
    /**
     * 子任务编号
     */
    private String subtaskNumber;
    
    /**
     * 工作任务ID
     */
    private Long workTaskId;
    
    /**
     * 子任务标题
     */
    private String title;
    
    /**
     * 子任务描述
     */
    private String description;
    
    /**
     * 状态: pending-待分配, assigned-已分配, in_progress-进行中, completed-已完成, cancelled-已取消
     */
    private String status;
    
    /**
     * 执行人ID
     */
    private Long assigneeId;
    
    /**
     * 计划开始时间
     */
    private LocalDateTime plannedStartTime;
    
    /**
     * 计划结束时间
     */
    private LocalDateTime plannedEndTime;
    
    /**
     * 实际开始时间
     */
    private LocalDateTime actualStartTime;
    
    /**
     * 实际结束时间
     */
    private LocalDateTime actualEndTime;
    
    /**
     * 预估时长（小时）
     */
    private Integer estimatedDuration;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 分配子任务给执行人
     */
    public void assignTo(Long assigneeId) {
        if (assigneeId == null) {
            throw new IllegalStateException("执行人ID不能为空");
        }
        if (!"pending".equals(this.status)) {
            throw new IllegalStateException("只有待分配状态的子任务才能分配");
        }
        this.assigneeId = assigneeId;
        this.status = "assigned";
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 开始子任务
     */
    public void start() {
        if (!"assigned".equals(this.status) && !"pending".equals(this.status)) {
            throw new IllegalStateException("只有待分配或已分配状态的子任务才能开始");
        }
        this.status = "in_progress";
        if (this.actualStartTime == null) {
            this.actualStartTime = LocalDateTime.now();
        }
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 完成子任务
     */
    public void complete() {
        if (!"in_progress".equals(this.status)) {
            throw new IllegalStateException("只有进行中状态的子任务才能完成");
        }
        this.status = "completed";
        if (this.actualEndTime == null) {
            this.actualEndTime = LocalDateTime.now();
        }
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 取消子任务
     */
    public void cancel() {
        if ("completed".equals(this.status)) {
            throw new IllegalStateException("已完成的子任务不能取消");
        }
        this.status = "cancelled";
        this.updatedAt = LocalDateTime.now();
    }
}

