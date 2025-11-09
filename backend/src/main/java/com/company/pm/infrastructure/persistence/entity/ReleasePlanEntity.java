package com.company.pm.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 发布计划表实体
 */
@Data
@TableName("release_plans")
public class ReleasePlanEntity {
    
    /**
     * 发布计划ID
     */
    @TableId(type = IdType.AUTO)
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
     * 发布类型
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
     * 状态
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
     * 环境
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
}

