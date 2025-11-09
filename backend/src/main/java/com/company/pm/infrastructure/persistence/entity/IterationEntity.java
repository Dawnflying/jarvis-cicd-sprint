package com.company.pm.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 迭代表实体
 */
@Data
@TableName("iterations")
public class IterationEntity {
    
    /**
     * 迭代ID
     */
    @TableId(type = IdType.AUTO)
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
     * 状态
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
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
