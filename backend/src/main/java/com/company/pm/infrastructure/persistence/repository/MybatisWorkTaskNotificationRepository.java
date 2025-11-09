package com.company.pm.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.pm.domain.worktask.repository.WorkTaskNotificationRepository;
import com.company.pm.infrastructure.persistence.entity.WorkTaskNotificationEntity;
import com.company.pm.infrastructure.persistence.mapper.WorkTaskNotificationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class MybatisWorkTaskNotificationRepository implements WorkTaskNotificationRepository {

    private final WorkTaskNotificationMapper workTaskNotificationMapper;

    @Override
    public List<WorkTaskNotificationEntity> findByWorkTaskId(Long workTaskId) {
        LambdaQueryWrapper<WorkTaskNotificationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkTaskNotificationEntity::getWorkTaskId, workTaskId);
        wrapper.orderByAsc(WorkTaskNotificationEntity::getNotificationTime);
        return workTaskNotificationMapper.selectList(wrapper);
    }

    @Override
    public List<WorkTaskNotificationEntity> findPendingNotifications(LocalDateTime beforeTime) {
        LambdaQueryWrapper<WorkTaskNotificationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkTaskNotificationEntity::getSent, false);
        wrapper.le(WorkTaskNotificationEntity::getNotificationTime, beforeTime);
        wrapper.orderByAsc(WorkTaskNotificationEntity::getNotificationTime);
        return workTaskNotificationMapper.selectList(wrapper);
    }

    @Override
    public List<WorkTaskNotificationEntity> findByRecipientId(Long recipientId, Boolean sent) {
        LambdaQueryWrapper<WorkTaskNotificationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkTaskNotificationEntity::getRecipientId, recipientId);
        if (sent != null) {
            wrapper.eq(WorkTaskNotificationEntity::getSent, sent);
        }
        wrapper.orderByDesc(WorkTaskNotificationEntity::getNotificationTime);
        return workTaskNotificationMapper.selectList(wrapper);
    }

    @Override
    public WorkTaskNotificationEntity save(WorkTaskNotificationEntity notification) {
        if (notification.getId() == null) {
            workTaskNotificationMapper.insert(notification);
        } else {
            workTaskNotificationMapper.updateById(notification);
        }
        return notification;
    }

    @Override
    public List<WorkTaskNotificationEntity> saveAll(List<WorkTaskNotificationEntity> notifications) {
        return notifications.stream().map(this::save).collect(Collectors.toList());
    }

    @Override
    public WorkTaskNotificationEntity update(WorkTaskNotificationEntity notification) {
        workTaskNotificationMapper.updateById(notification);
        return notification;
    }
}

