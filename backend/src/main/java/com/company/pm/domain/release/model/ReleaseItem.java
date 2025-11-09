package com.company.pm.domain.release.model;

import lombok.Data;

/**
 * 发布项
 */
@Data
public class ReleaseItem {
    
    /**
     * 发布项ID
     */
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
}

