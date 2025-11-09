package com.company.pm.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 发布清单项表实体
 */
@Data
@TableName("release_items")
public class ReleaseItemEntity {
    
    /**
     * 发布项ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 发布计划ID
     */
    private Long releasePlanId;
    
    /**
     * 需求ID
     */
    private Long requirementId;
    
    /**
     * 分支ID
     */
    private Long branchId;
    
    /**
     * 合并请求ID
     */
    private Long mergeRequestId;
    
    /**
     * 项目类型
     */
    private String itemType;
    
    /**
     * 项目状态
     */
    private String itemStatus;
    
    /**
     * 部署顺序
     */
    private Integer deploymentOrder;
    
    /**
     * 备注
     */
    private String notes;
    
    /**
     * 添加人ID
     */
    private Long addedBy;
    
    /**
     * 添加时间
     */
    private LocalDateTime addedAt;
}

