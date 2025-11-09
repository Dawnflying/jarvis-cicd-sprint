package com.company.pm.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 研发子任务表实体
 */
@Data
@TableName("development_tasks")
public class DevelopmentTaskEntity {
    
    /**
     * 任务ID
     */
    @TableId(type = IdType.AUTO)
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
     * 状态
     */
    private String status;
    
    /**
     * 优先级
     */
    private String priority;
    
    /**
     * 架构师ID
     */
    private Long architectId;
    
    /**
     * 分配人ID
     */
    private Long assigneeId;
    
    /**
     * 分配类型
     */
    private String assigneeType;
    
    /**
     * 预估工作量
     */
    private BigDecimal estimatedWorkload;
    
    /**
     * 实际工作量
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
}

