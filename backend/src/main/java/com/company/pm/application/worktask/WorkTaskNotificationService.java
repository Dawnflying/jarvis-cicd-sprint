package com.company.pm.application.worktask;

import com.company.pm.domain.worktask.model.WorkTask;
import com.company.pm.domain.worktask.repository.WorkTaskNotificationRepository;
import com.company.pm.domain.worktask.repository.WorkTaskRepository;
import com.company.pm.infrastructure.persistence.entity.WorkTaskNotificationEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 工作任务通知服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkTaskNotificationService {

    private final WorkTaskNotificationRepository notificationRepository;
    private final WorkTaskRepository workTaskRepository;

    /**
     * 为任务调度通知记录
     * 创建三种类型的通知：提醒通知、开始通知、逾期通知
     */
    @Transactional
    public void scheduleNotifications(Long taskId) {
        WorkTask task = workTaskRepository.findById(taskId)
            .orElseThrow(() -> new com.company.pm.common.exception.BusinessException(
                com.company.pm.common.result.ResultCode.DATA_NOT_FOUND, "工作任务不存在"));

        if (task.getAssigneeId() == null) {
            log.warn("任务[{}]未分配执行人，跳过通知调度", taskId);
            return;
        }

        if (task.getPlannedStartTime() == null || task.getPlannedEndTime() == null) {
            log.warn("任务[{}]未设置计划时间，跳过通知调度", taskId);
            return;
        }

        List<WorkTaskNotificationEntity> notifications = new ArrayList<>();

        // 1. 创建提醒通知（计划开始时间前24小时）
        WorkTaskNotificationEntity reminderNotification = new WorkTaskNotificationEntity();
        reminderNotification.setWorkTaskId(taskId);
        reminderNotification.setNotificationType("reminder");
        reminderNotification.setNotificationTime(task.getPlannedStartTime().minusHours(24));
        reminderNotification.setRecipientId(task.getAssigneeId());
        reminderNotification.setSent(false);
        reminderNotification.setMessage(buildReminderMessage(task));
        reminderNotification.setCreatedAt(LocalDateTime.now());
        notifications.add(reminderNotification);

        // 2. 创建开始通知（计划开始时间）
        WorkTaskNotificationEntity startNotification = new WorkTaskNotificationEntity();
        startNotification.setWorkTaskId(taskId);
        startNotification.setNotificationType("start");
        startNotification.setNotificationTime(task.getPlannedStartTime());
        startNotification.setRecipientId(task.getAssigneeId());
        startNotification.setSent(false);
        startNotification.setMessage(buildStartMessage(task));
        startNotification.setCreatedAt(LocalDateTime.now());
        notifications.add(startNotification);

        // 3. 创建逾期通知（计划结束时间后1天）
        WorkTaskNotificationEntity overdueNotification = new WorkTaskNotificationEntity();
        overdueNotification.setWorkTaskId(taskId);
        overdueNotification.setNotificationType("overdue");
        overdueNotification.setNotificationTime(task.getPlannedEndTime().plusDays(1));
        overdueNotification.setRecipientId(task.getAssigneeId());
        overdueNotification.setSent(false);
        overdueNotification.setMessage(buildOverdueMessage(task));
        overdueNotification.setCreatedAt(LocalDateTime.now());
        notifications.add(overdueNotification);

        // 保存所有通知记录
        notificationRepository.saveAll(notifications);
        log.info("为任务[{}]创建了{}条通知记录", taskId, notifications.size());
    }

    /**
     * 发送提醒通知
     */
    @Transactional
    public void sendReminderNotifications() {
        LocalDateTime now = LocalDateTime.now();
        List<WorkTaskNotificationEntity> pendingNotifications = notificationRepository.findPendingNotifications(now);

        for (WorkTaskNotificationEntity notification : pendingNotifications) {
            if (!"reminder".equals(notification.getNotificationType())) {
                continue;
            }

            try {
                sendNotification(notification);
                notification.setSent(true);
                notification.setSentAt(now);
                notificationRepository.update(notification);
                log.info("发送提醒通知成功：任务ID={}, 接收人ID={}", 
                    notification.getWorkTaskId(), notification.getRecipientId());
            } catch (Exception e) {
                log.error("发送提醒通知失败：任务ID={}, 接收人ID={}, 错误={}", 
                    notification.getWorkTaskId(), notification.getRecipientId(), e.getMessage(), e);
            }
        }
    }

    /**
     * 发送开始通知
     */
    @Transactional
    public void sendStartNotifications() {
        LocalDateTime now = LocalDateTime.now();
        List<WorkTaskNotificationEntity> pendingNotifications = notificationRepository.findPendingNotifications(now);

        for (WorkTaskNotificationEntity notification : pendingNotifications) {
            if (!"start".equals(notification.getNotificationType())) {
                continue;
            }

            try {
                sendNotification(notification);
                notification.setSent(true);
                notification.setSentAt(now);
                notificationRepository.update(notification);
                log.info("发送开始通知成功：任务ID={}, 接收人ID={}", 
                    notification.getWorkTaskId(), notification.getRecipientId());
            } catch (Exception e) {
                log.error("发送开始通知失败：任务ID={}, 接收人ID={}, 错误={}", 
                    notification.getWorkTaskId(), notification.getRecipientId(), e.getMessage(), e);
            }
        }
    }

    /**
     * 发送逾期通知
     */
    @Transactional
    public void sendOverdueNotifications() {
        LocalDateTime now = LocalDateTime.now();
        List<WorkTaskNotificationEntity> pendingNotifications = notificationRepository.findPendingNotifications(now);

        for (WorkTaskNotificationEntity notification : pendingNotifications) {
            if (!"overdue".equals(notification.getNotificationType())) {
                continue;
            }

            // 检查任务是否真的逾期（任务未完成）
            WorkTask task = workTaskRepository.findById(notification.getWorkTaskId()).orElse(null);
            if (task == null || "completed".equals(task.getStatus()) || "cancelled".equals(task.getStatus())) {
                // 任务已完成或已取消，标记通知为已发送（跳过）
                notification.setSent(true);
                notification.setSentAt(now);
                notificationRepository.update(notification);
                continue;
            }

            try {
                sendNotification(notification);
                notification.setSent(true);
                notification.setSentAt(now);
                notificationRepository.update(notification);
                log.info("发送逾期通知成功：任务ID={}, 接收人ID={}", 
                    notification.getWorkTaskId(), notification.getRecipientId());
            } catch (Exception e) {
                log.error("发送逾期通知失败：任务ID={}, 接收人ID={}, 错误={}", 
                    notification.getWorkTaskId(), notification.getRecipientId(), e.getMessage(), e);
            }
        }
    }

    /**
     * 发送通知（实际发送逻辑）
     * 目前实现为站内通知，后续可以扩展为飞书、邮件等
     */
    private void sendNotification(WorkTaskNotificationEntity notification) {
        // TODO: 集成飞书通知API
        // TODO: 集成邮件通知
        // TODO: 集成站内通知系统
        
        // 目前只是记录日志，实际发送逻辑待实现
        log.info("发送通知：任务ID={}, 类型={}, 接收人ID={}, 消息={}", 
            notification.getWorkTaskId(), 
            notification.getNotificationType(),
            notification.getRecipientId(),
            notification.getMessage());
    }

    /**
     * 构建提醒通知消息
     */
    private String buildReminderMessage(WorkTask task) {
        return String.format("提醒：您有一个任务【%s】将在24小时后开始，请做好准备。计划开始时间：%s", 
            task.getTitle(), 
            task.getPlannedStartTime());
    }

    /**
     * 构建开始通知消息
     */
    private String buildStartMessage(WorkTask task) {
        return String.format("任务开始：您的任务【%s】已开始，请及时处理。计划结束时间：%s", 
            task.getTitle(), 
            task.getPlannedEndTime());
    }

    /**
     * 构建逾期通知消息
     */
    private String buildOverdueMessage(WorkTask task) {
        return String.format("任务逾期：您的任务【%s】已超过计划结束时间，请尽快完成。计划结束时间：%s", 
            task.getTitle(), 
            task.getPlannedEndTime());
    }

    /**
     * 查询用户的通知列表
     */
    public List<WorkTaskNotificationEntity> getUserNotifications(Long userId, Boolean sent) {
        return notificationRepository.findByRecipientId(userId, sent);
    }
}

