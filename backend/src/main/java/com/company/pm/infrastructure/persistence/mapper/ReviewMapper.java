package com.company.pm.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.pm.infrastructure.persistence.entity.ReviewEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 评审Mapper
 */
@Mapper
public interface ReviewMapper extends BaseMapper<ReviewEntity> {
}

