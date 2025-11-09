package com.company.pm.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 需求表实体
 */
@Data
@TableName("requirements")
public class RequirementEntity {
    
    /**
     * 需求ID
     */
    @TableId(type = IdType.AUTO)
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
     * 类型: feature/hotfix/small_feature
     */
    private String type;
    
    /**
     * 优先级
     */
    private String priority;
    
    /**
     * 流程类型: fast_track-快速通道, standard_track-标准通道
     */
    private String workflowType;
    
    /**
     * 状态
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
     * 实际工作量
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
     * 业务价值
     */
    private String businessValue;
    
    /**
     * 技术复杂度
     */
    private String technicalComplexity;
    
    /**
     * 标签（JSON格式）
     */
    private String tags;
    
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
}
