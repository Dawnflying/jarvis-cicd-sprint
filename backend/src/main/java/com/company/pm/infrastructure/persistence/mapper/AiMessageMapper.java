package com.company.pm.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.pm.infrastructure.persistence.entity.AiMessageEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI消息Mapper
 */
@Mapper
public interface AiMessageMapper extends BaseMapper<AiMessageEntity> {
}

