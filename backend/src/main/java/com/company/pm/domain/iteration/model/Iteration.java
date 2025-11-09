package com.company.pm.domain.iteration.model;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 迭代聚合根
 */
@Data
public class Iteration {
    
    /**
     * 迭代ID
     */
    private Long id;
    
    /**
     * 迭代编号
     */
    private String iterationNumber;
    
    /**
     * 迭代名称
     */
    private String iterationName;
    
    /**
     * 开始日期
     */
    private LocalDate startDate;
    
    /**
     * 结束日期
     */
    private LocalDate endDate;
    
    /**
     * 第一周发布日期
     */
    private LocalDate week1ReleaseDate;
    
    /**
     * 第二周发布日期
     */
    private LocalDate week2ReleaseDate;
    
    /**
     * 状态：planning-规划中, active-进行中, released-已发布, retrospective-已复盘
     */
    private String status;
    
    /**
     * 负责人ID
     */
    private Long ownerId;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * 目标
     */
    private String goals;
    
    /**
     * 需求ID列表
     */
    private List<Long> requirementIds = new ArrayList<>();

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 启动迭代
     */
    public void start() {
        if (!"planning".equals(this.status)) {
            throw new IllegalStateException("只有规划中的迭代才能启动");
        }
        this.status = "active";
    }
    
    /**
     * 完成迭代
     */
    public void complete() {
        if (!"active".equals(this.status)) {
            throw new IllegalStateException("只有进行中的迭代才能完成");
        }
        this.status = "released";
    }
    
    /**
     * 添加需求
     */
    public void addRequirement(Long requirementId) {
        if (!this.requirementIds.contains(requirementId)) {
            this.requirementIds.add(requirementId);
        }
    }
    
    /**
     * 移除需求
     */
    public void removeRequirement(Long requirementId) {
        this.requirementIds.remove(requirementId);
    }
    
    /**
     * 检查是否包含日期
     */
    public boolean containsDate(LocalDate date) {
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }
}

