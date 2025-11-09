package com.company.pm.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.pm.infrastructure.persistence.entity.ReleaseItemEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 发布项Mapper
 */
@Mapper
public interface ReleaseItemMapper extends BaseMapper<ReleaseItemEntity> {
    
    /**
     * 统计发布计划下的发布项数量
     */
    @Select("SELECT COUNT(*) FROM release_items WHERE release_plan_id = #{releasePlanId}")
    Long countByReleasePlanId(Long releasePlanId);
}

