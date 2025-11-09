package com.company.pm.application.ai;

import com.company.pm.domain.ai.model.AiMessage;
import com.company.pm.domain.ai.repository.AiMessageRepository;
import com.company.pm.domain.user.repository.UserRepository;
import com.company.pm.domain.worktask.model.WorkTask;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI消息服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiMessageService {
    
    private final AiMessageRepository aiMessageRepository;
    private final UserRepository userRepository;
    private final AiAssistantService aiAssistantService;
    
    /**
     * 发送任务分配通知消息
     */
    public void sendTaskAssignmentMessage(WorkTask task, Long assigneeId) {
        if (assigneeId == null) {
            return;
        }
        
        try {
            // 生成AI消息内容
            String messageContent = generateTaskAssignmentMessage(task);
            
            // 创建AI消息
            AiMessage message = new AiMessage();
            message.setUserId(assigneeId);
            message.setMessageType("task_assigned");
            message.setTitle("新任务分配通知");
            message.setContent(messageContent);
            message.setRelatedType("work_task");
            message.setRelatedId(task.getId());
            message.setLinkUrl("/work-tasks/" + task.getId());
            message.setIsRead(false);
            message.setCreatedAt(LocalDateTime.now());
            
            aiMessageRepository.save(message);
            log.info("已发送任务分配AI消息：任务ID={}, 执行人ID={}", task.getId(), assigneeId);
        } catch (Exception e) {
            log.error("发送任务分配AI消息失败：任务ID={}, 执行人ID={}", task.getId(), assigneeId, e);
        }
    }
    
    /**
     * 生成任务分配消息内容
     */
    private String generateTaskAssignmentMessage(WorkTask task) {
        StringBuilder content = new StringBuilder();
        content.append("📋 **您有新的任务分配**\n\n");
        content.append("**任务编号**：").append(task.getTaskNumber()).append("\n");
        content.append("**任务标题**：").append(task.getTitle()).append("\n");
        
        if (task.getDescription() != null && !task.getDescription().isEmpty()) {
            content.append("**任务描述**：").append(task.getDescription()).append("\n");
        }
        
        content.append("**任务类型**：").append(getTaskTypeName(task.getTaskType())).append("\n");
        content.append("**优先级**：").append(task.getPriority()).append("\n");
        content.append("**状态**：").append(getTaskStatusName(task.getStatus())).append("\n");
        
        if (task.getPlannedStartTime() != null) {
            content.append("**计划开始时间**：").append(task.getPlannedStartTime()).append("\n");
        }
        
        if (task.getPlannedEndTime() != null) {
            content.append("**计划结束时间**：").append(task.getPlannedEndTime()).append("\n");
        }
        
        if (task.getEstimatedDuration() != null) {
            content.append("**预计工时**：").append(task.getEstimatedDuration()).append("小时\n");
        }
        
        content.append("\n👉 [点击查看任务详情](/work-tasks/").append(task.getId()).append(")\n");
        
        return content.toString();
    }
    
    private String getTaskTypeName(String taskType) {
        // 任务类型映射
        switch (taskType) {
            case "interaction_review": return "交互评审";
            case "ui_review": return "UI评审";
            case "outline_design_review": return "概要设计评审";
            case "detailed_tech_review": return "详细技术评审";
            case "test_analysis_review": return "测试分析评审";
            case "development_task": return "开发任务";
            case "integration_task": return "联调任务";
            case "test_submission_task": return "提测任务";
            case "testing_task": return "测试任务";
            case "release_review_task": return "发布评审任务";
            case "release_task": return "发布任务";
            default: return taskType;
        }
    }
    
    private String getTaskStatusName(String status) {
        // 任务状态映射
        switch (status) {
            case "pending": return "待分配";
            case "assigned": return "已分配";
            case "in_progress": return "进行中";
            case "blocked": return "阻塞中";
            case "completed": return "已完成";
            case "cancelled": return "已取消";
            default: return status;
        }
    }
    
    /**
     * 获取用户未读消息
     */
    public List<AiMessage> getUnreadMessages(Long userId) {
        return aiMessageRepository.findUnreadByUserId(userId);
    }
    
    /**
     * 获取用户最近消息
     */
    public List<AiMessage> getRecentMessages(Long userId, int limit) {
        return aiMessageRepository.findByUserId(userId, limit);
    }
    
    /**
     * 标记消息为已读
     */
    public void markAsRead(Long messageId) {
        aiMessageRepository.markAsRead(messageId);
    }
    
    /**
     * 标记所有消息为已读
     */
    public void markAllAsRead(Long userId) {
        aiMessageRepository.markAllAsRead(userId);
    }
}

