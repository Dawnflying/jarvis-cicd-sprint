package com.company.pm.application.worktask;

import com.company.pm.application.ai.AiMessageService;
import com.company.pm.common.exception.BusinessException;
import com.company.pm.common.result.ResultCode;
import com.company.pm.domain.user.repository.UserRepository;
import com.company.pm.domain.worktask.model.WorkTask;
import com.company.pm.domain.worktask.model.WorkTaskDependency;
import com.company.pm.domain.worktask.repository.WorkTaskDependencyRepository;
import com.company.pm.domain.worktask.repository.WorkTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工作任务应用服务
 */
@Service
@RequiredArgsConstructor
public class WorkTaskService {

    private final WorkTaskRepository workTaskRepository;
    private final WorkTaskDependencyRepository workTaskDependencyRepository;
    private final UserRepository userRepository;
    private final AiMessageService aiMessageService;

    /**
     * 创建工作任务（手动创建，可选）
     */
    @Transactional
    public WorkTask createTask(Long iterationId, String taskType, String title, String description,
                               String priority, Long assigneeId, Integer estimatedDuration,
                               Long relatedRequirementId, Long relatedReviewId) {
        if (iterationId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "迭代ID不能为空");
        }
        if (taskType == null || taskType.isBlank()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "任务类型不能为空");
        }
        if (title == null || title.isBlank()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "任务标题不能为空");
        }

        WorkTask task = new WorkTask();
        task.setIterationId(iterationId);
        task.setTaskType(taskType);
        task.setTitle(title);
        task.setDescription(description);
        task.setStatus("pending");
        task.setPriority(priority != null && !priority.isBlank() ? priority : "P2");
        task.setAssigneeId(assigneeId);
        task.setEstimatedDuration(estimatedDuration != null ? estimatedDuration : 2);
        task.setRelatedRequirementId(relatedRequirementId);
        task.setRelatedReviewId(relatedReviewId);
        task.setNotificationSent(false);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());

        return workTaskRepository.save(task);
    }

    /**
     * 更新工作任务
     */
    @Transactional
    public WorkTask updateTask(Long id, String title, String description, String priority,
                               Integer estimatedDuration, Long relatedRequirementId, Long relatedReviewId,
                               java.time.LocalDateTime plannedEndTime) {
        WorkTask task = workTaskRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "工作任务不存在"));

        if (title != null && !title.isBlank()) {
            task.setTitle(title);
        }
        if (description != null) {
            task.setDescription(description);
        }
        if (priority != null && !priority.isBlank()) {
            task.setPriority(priority);
        }
        if (estimatedDuration != null) {
            task.setEstimatedDuration(estimatedDuration);
        }
        if (relatedRequirementId != null) {
            task.setRelatedRequirementId(relatedRequirementId);
        }
        if (relatedReviewId != null) {
            task.setRelatedReviewId(relatedReviewId);
        }
        if (plannedEndTime != null) {
            task.setPlannedEndTime(plannedEndTime);
        }
        task.setUpdatedAt(LocalDateTime.now());

        return workTaskRepository.save(task);
    }

    /**
     * 分配任务给执行人
     */
    @Transactional
    public WorkTask assignTask(Long id, Long assigneeId) {
        WorkTask task = workTaskRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "工作任务不存在"));

        if (assigneeId != null) {
            userRepository.findById(assigneeId)
                .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "执行人不存在"));
        }

        task.assignTo(assigneeId);
        WorkTask savedTask = workTaskRepository.save(task);
        
        // 发送AI消息通知
        if (assigneeId != null) {
            try {
                aiMessageService.sendTaskAssignmentMessage(savedTask, assigneeId);
            } catch (Exception e) {
                // 记录日志但不影响任务分配
                org.slf4j.LoggerFactory.getLogger(WorkTaskService.class)
                    .error("发送任务分配AI消息失败：任务ID={}, 执行人ID={}", savedTask.getId(), assigneeId, e);
            }
        }
        
        return savedTask;
    }

    /**
     * 开始任务
     */
    @Transactional
    public WorkTask startTask(Long id) {
        WorkTask task = workTaskRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "工作任务不存在"));

        // 检查依赖任务是否完成
        List<WorkTaskDependency> dependencies = workTaskDependencyRepository.findByTaskId(id);
        if (!dependencies.isEmpty()) {
            for (WorkTaskDependency dep : dependencies) {
                WorkTask depTask = workTaskRepository.findById(dep.getDependsOnTaskId())
                    .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "依赖任务不存在"));
                
                if (!dep.isSatisfied(depTask)) {
                    // 依赖任务未完成，阻塞当前任务
                    if (!"blocked".equals(task.getStatus())) {
                        task.block();
                        workTaskRepository.save(task);
                    }
                    throw new BusinessException(ResultCode.BUSINESS_ERROR, 
                        "依赖任务[" + depTask.getTitle() + "]未完成，无法开始当前任务");
                }
            }
        }

        // 如果任务处于阻塞状态，先取消阻塞
        if ("blocked".equals(task.getStatus())) {
            task.unblock();
        }

        task.start();
        WorkTask savedTask = workTaskRepository.save(task);

        // 触发后续任务检查（如果后续任务处于阻塞状态，检查是否可以取消阻塞）
        triggerDependentTasks(id);

        return savedTask;
    }

    /**
     * 完成任务
     */
    @Transactional
    public WorkTask completeTask(Long id) {
        WorkTask task = workTaskRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "工作任务不存在"));

        task.complete();
        WorkTask savedTask = workTaskRepository.save(task);

        // 触发后续任务检查
        triggerDependentTasks(id);

        return savedTask;
    }

    /**
     * 取消任务
     */
    @Transactional
    public WorkTask cancelTask(Long id) {
        WorkTask task = workTaskRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "工作任务不存在"));

        task.cancel();
        return workTaskRepository.save(task);
    }

    /**
     * 触发后续任务检查（当任务完成或开始时，检查后续任务是否可以开始）
     */
    private void triggerDependentTasks(Long taskId) {
        // 查找依赖此任务的所有任务
        List<WorkTaskDependency> dependentTasks = workTaskDependencyRepository.findByDependsOnTaskId(taskId);
        
        for (WorkTaskDependency dep : dependentTasks) {
            WorkTask dependentTask = workTaskRepository.findById(dep.getTaskId())
                .orElse(null);
            
            if (dependentTask == null) {
                continue;
            }

            // 如果后续任务处于阻塞状态，检查是否可以取消阻塞
            if ("blocked".equals(dependentTask.getStatus())) {
                // 检查所有依赖任务是否完成
                List<WorkTaskDependency> allDeps = workTaskDependencyRepository.findByTaskId(dependentTask.getId());
                boolean allSatisfied = true;
                
                for (WorkTaskDependency d : allDeps) {
                    WorkTask depTask = workTaskRepository.findById(d.getDependsOnTaskId())
                        .orElse(null);
                    if (depTask == null || !dep.isSatisfied(depTask)) {
                        allSatisfied = false;
                        break;
                    }
                }
                
                if (allSatisfied) {
                    dependentTask.unblock();
                    workTaskRepository.save(dependentTask);
                }
            }
        }
    }
}

