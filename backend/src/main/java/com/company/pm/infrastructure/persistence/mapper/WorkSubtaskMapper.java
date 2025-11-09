package com.company.pm.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.pm.infrastructure.persistence.entity.WorkSubtaskEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WorkSubtaskMapper extends BaseMapper<WorkSubtaskEntity> {
}

