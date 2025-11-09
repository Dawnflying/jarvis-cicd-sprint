package com.company.pm.application.worktask;

import com.company.pm.common.exception.BusinessException;
import com.company.pm.common.result.ResultCode;
import com.company.pm.common.util.NumberGeneratorService;
import com.company.pm.domain.user.repository.UserRepository;
import com.company.pm.domain.worktask.model.WorkSubtask;
import com.company.pm.domain.worktask.repository.WorkSubtaskRepository;
import com.company.pm.domain.worktask.repository.WorkTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 子任务应用服务
 */
@Service
@RequiredArgsConstructor
public class WorkSubtaskService {

    private final WorkSubtaskRepository workSubtaskRepository;
    private final WorkTaskRepository workTaskRepository;
    private final UserRepository userRepository;
    private final NumberGeneratorService numberGeneratorService;

    /**
     * 创建子任务
     */
    @Transactional
    public WorkSubtask createSubtask(Long workTaskId, String title, String description,
                                     Long assigneeId, Integer estimatedDuration,
                                     java.time.LocalDateTime plannedStartTime, java.time.LocalDateTime plannedEndTime) {
        // 验证工作任务存在
        workTaskRepository.findById(workTaskId)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "工作任务不存在"));

        if (title == null || title.isBlank()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "子任务标题不能为空");
        }

        WorkSubtask subtask = new WorkSubtask();
        subtask.setSubtaskNumber(numberGeneratorService.generateSubtaskNumber());
        subtask.setWorkTaskId(workTaskId);
        subtask.setTitle(title);
        subtask.setDescription(description);
        subtask.setStatus("pending");
        subtask.setAssigneeId(assigneeId);
        subtask.setEstimatedDuration(estimatedDuration != null ? estimatedDuration : 2);
        subtask.setPlannedStartTime(plannedStartTime);
        subtask.setPlannedEndTime(plannedEndTime);
        subtask.setCreatedAt(LocalDateTime.now());
        subtask.setUpdatedAt(LocalDateTime.now());

        return workSubtaskRepository.save(subtask);
    }

    /**
     * 更新子任务
     */
    @Transactional
    public WorkSubtask updateSubtask(Long id, String title, String description,
                                     Long assigneeId, Integer estimatedDuration,
                                     java.time.LocalDateTime plannedStartTime, java.time.LocalDateTime plannedEndTime) {
        WorkSubtask subtask = workSubtaskRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "子任务不存在"));

        if (title != null && !title.isBlank()) {
            subtask.setTitle(title);
        }
        if (description != null) {
            subtask.setDescription(description);
        }
        if (assigneeId != null) {
            userRepository.findById(assigneeId)
                .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "执行人不存在"));
            subtask.setAssigneeId(assigneeId);
        }
        if (estimatedDuration != null) {
            subtask.setEstimatedDuration(estimatedDuration);
        }
        if (plannedStartTime != null) {
            subtask.setPlannedStartTime(plannedStartTime);
        }
        if (plannedEndTime != null) {
            subtask.setPlannedEndTime(plannedEndTime);
        }
        subtask.setUpdatedAt(LocalDateTime.now());

        return workSubtaskRepository.save(subtask);
    }

    /**
     * 分配子任务给执行人
     */
    @Transactional
    public WorkSubtask assignSubtask(Long id, Long assigneeId) {
        WorkSubtask subtask = workSubtaskRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "子任务不存在"));

        if (assigneeId != null) {
            userRepository.findById(assigneeId)
                .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "执行人不存在"));
        }

        subtask.assignTo(assigneeId);
        return workSubtaskRepository.save(subtask);
    }

    /**
     * 开始子任务
     */
    @Transactional
    public WorkSubtask startSubtask(Long id) {
        WorkSubtask subtask = workSubtaskRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "子任务不存在"));

        subtask.start();
        return workSubtaskRepository.save(subtask);
    }

    /**
     * 完成子任务
     */
    @Transactional
    public WorkSubtask completeSubtask(Long id) {
        WorkSubtask subtask = workSubtaskRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "子任务不存在"));

        subtask.complete();
        WorkSubtask savedSubtask = workSubtaskRepository.save(subtask);

        // 检查父任务是否可以完成（所有子任务都完成）
        checkParentTaskCompletion(subtask.getWorkTaskId());

        return savedSubtask;
    }

    /**
     * 取消子任务
     */
    @Transactional
    public WorkSubtask cancelSubtask(Long id) {
        WorkSubtask subtask = workSubtaskRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "子任务不存在"));

        subtask.cancel();
        return workSubtaskRepository.save(subtask);
    }

    /**
     * 查询工作任务的所有子任务
     */
    public List<WorkSubtask> listSubtasks(Long workTaskId) {
        return workSubtaskRepository.findByWorkTaskId(workTaskId);
    }

    /**
     * 查询子任务详情
     */
    public WorkSubtask getSubtaskDetail(Long id) {
        return workSubtaskRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "子任务不存在"));
    }

    /**
     * 检查父任务是否可以完成（所有子任务都完成）
     */
    private void checkParentTaskCompletion(Long workTaskId) {
        List<WorkSubtask> subtasks = workSubtaskRepository.findByWorkTaskId(workTaskId);
        
        // 如果没有子任务，不处理
        if (subtasks.isEmpty()) {
            return;
        }

        // 检查是否所有子任务都已完成
        // 注意：这里不自动完成父任务，而是留给用户手动完成
        // 如果需要自动完成，可以在这里调用 workTaskService.completeTask(workTaskId)
        boolean allCompleted = subtasks.stream()
            .allMatch(subtask -> "completed".equals(subtask.getStatus()) || "cancelled".equals(subtask.getStatus()));
        
        // 如果所有子任务都完成，可以提示用户完成父任务（这里暂时不处理）
        // if (allCompleted) {
        //     // 可以在这里添加逻辑，比如发送通知或更新父任务状态
        // }
    }
}

