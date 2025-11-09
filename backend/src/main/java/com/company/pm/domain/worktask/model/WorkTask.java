package com.company.pm.domain.worktask.model;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 工作任务聚合根
 */
@Data
public class WorkTask {
    
    /**
     * 任务ID
     */
    private Long id;
    
    /**
     * 任务编号
     */
    private String taskNumber;
    
    /**
     * 迭代ID
     */
    private Long iterationId;
    
    /**
     * 任务类型
     */
    private String taskType;
    
    /**
     * 任务标题
     */
    private String title;
    
    /**
     * 任务描述
     */
    private String description;
    
    /**
     * 状态: pending-待分配, assigned-已分配, in_progress-进行中, blocked-阻塞中, completed-已完成, cancelled-已取消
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
     * 优先级：P0/P1/P2/P3
     */
    private String priority;
    
    /**
     * 关联的需求ID（可选）
     */
    private Long relatedRequirementId;
    
    /**
     * 关联的评审ID（可选）
     */
    private Long relatedReviewId;
    
    /**
     * 是否已发送通知
     */
    private Boolean notificationSent;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 依赖的任务ID列表（用于查询，不持久化）
     */
    private List<Long> dependencyTaskIds = new ArrayList<>();
    
    /**
     * 分配任务给执行人
     */
    public void assignTo(Long assigneeId) {
        if (assigneeId == null) {
            throw new IllegalStateException("执行人ID不能为空");
        }
        if (!"pending".equals(this.status)) {
            throw new IllegalStateException("只有待分配状态的任务才能分配");
        }
        this.assigneeId = assigneeId;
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
        if (this.actualStartTime == null) {
            this.actualStartTime = LocalDateTime.now();
        }
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 完成任务
     */
    public void complete() {
        if (!"in_progress".equals(this.status)) {
            throw new IllegalStateException("只有进行中状态的任务才能完成");
        }
        this.status = "completed";
        if (this.actualEndTime == null) {
            this.actualEndTime = LocalDateTime.now();
        }
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 阻塞任务（依赖任务未完成）
     */
    public void block() {
        if (!"assigned".equals(this.status)) {
            throw new IllegalStateException("只有已分配状态的任务才能阻塞");
        }
        this.status = "blocked";
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 取消阻塞（依赖任务已完成）
     */
    public void unblock() {
        if (!"blocked".equals(this.status)) {
            throw new IllegalStateException("只有阻塞状态的任务才能取消阻塞");
        }
        this.status = "assigned";
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 取消任务
     */
    public void cancel() {
        if ("completed".equals(this.status)) {
            throw new IllegalStateException("已完成的任务不能取消");
        }
        this.status = "cancelled";
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 检查任务是否可以开始（检查依赖任务是否完成）
     * 注意：这个方法需要外部提供依赖任务状态信息
     */
    public boolean canStart(List<WorkTask> dependencyTasks) {
        if (dependencyTasks == null || dependencyTasks.isEmpty()) {
            return true;
        }
        return dependencyTasks.stream()
            .allMatch(task -> "completed".equals(task.getStatus()));
    }
}

