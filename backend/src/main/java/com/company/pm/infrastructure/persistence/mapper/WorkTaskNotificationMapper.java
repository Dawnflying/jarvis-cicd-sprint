package com.company.pm.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.pm.infrastructure.persistence.entity.WorkTaskNotificationEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WorkTaskNotificationMapper extends BaseMapper<WorkTaskNotificationEntity> {
}

