package com.company.pm.application.worktask;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 任务通知定时调度器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TaskNotificationScheduler {

    private final WorkTaskNotificationService notificationService;

    /**
     * 每小时执行一次：发送提醒通知
     * cron表达式：0 0 * * * ? (每小时的第0分钟执行)
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void sendReminderNotifications() {
        log.debug("开始执行提醒通知定时任务");
        try {
            notificationService.sendReminderNotifications();
        } catch (Exception e) {
            log.error("执行提醒通知定时任务失败", e);
        }
    }

    /**
     * 每5分钟执行一次：发送开始通知
     * cron表达式：0 * /5 * * * ? (每5分钟执行一次)
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void sendStartNotifications() {
        log.debug("开始执行开始通知定时任务");
        try {
            notificationService.sendStartNotifications();
        } catch (Exception e) {
            log.error("执行开始通知定时任务失败", e);
        }
    }

    /**
     * 每天执行一次：发送逾期通知
     * cron表达式：0 0 9 * * ? (每天上午9点执行)
     */
    @Scheduled(cron = "0 0 9 * * ?")
    public void sendOverdueNotifications() {
        log.debug("开始执行逾期通知定时任务");
        try {
            notificationService.sendOverdueNotifications();
        } catch (Exception e) {
            log.error("执行逾期通知定时任务失败", e);
        }
    }
}
