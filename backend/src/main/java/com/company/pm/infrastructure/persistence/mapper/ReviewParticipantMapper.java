package com.company.pm.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.pm.infrastructure.persistence.entity.ReviewParticipantEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 评审参与者Mapper
 */
@Mapper
public interface ReviewParticipantMapper extends BaseMapper<ReviewParticipantEntity> {
    
    /**
     * 根据评审ID查询参与者列表
     */
    @Select("SELECT * FROM review_participants WHERE review_id = #{reviewId} ORDER BY created_at")
    List<ReviewParticipantEntity> selectByReviewId(Long reviewId);
}

