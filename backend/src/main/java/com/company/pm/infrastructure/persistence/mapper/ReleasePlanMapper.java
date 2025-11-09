package com.company.pm.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.pm.infrastructure.persistence.entity.ReleasePlanEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 发布计划Mapper
 */
@Mapper
public interface ReleasePlanMapper extends BaseMapper<ReleasePlanEntity> {
}

