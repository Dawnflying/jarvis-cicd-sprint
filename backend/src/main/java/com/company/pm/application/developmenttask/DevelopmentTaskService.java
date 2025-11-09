package com.company.pm.application.developmenttask;

import com.company.pm.common.exception.BusinessException;
import com.company.pm.common.result.ResultCode;
import com.company.pm.common.util.NumberGeneratorService;
import com.company.pm.domain.developmenttask.model.DevelopmentTask;
import com.company.pm.domain.developmenttask.repository.DevelopmentTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 研发子任务应用服务
 */
@Service
@RequiredArgsConstructor
public class DevelopmentTaskService {

    private final DevelopmentTaskRepository taskRepository;
    private final NumberGeneratorService numberGeneratorService;

    /**
     * 创建研发子任务
     */
    public DevelopmentTask createTask(Long requirementId, String title, String description,
                                     String priority, Long architectId, BigDecimal estimatedWorkload,
                                     String technicalDesignUrl, LocalDate startDate, LocalDate endDate) {
        if (architectId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "架构师ID不能为空");
        }
        if (requirementId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "需求ID不能为空");
        }
        
        DevelopmentTask task = new DevelopmentTask();
        task.setTaskNumber(numberGeneratorService.generateTaskNumber());
        task.setRequirementId(requirementId);
        task.setTitle(title);
        task.setDescription(description);
        task.setPriority(priority != null && !priority.isBlank() ? priority : "P2");
        task.setStatus("pending");
        task.setArchitectId(architectId);
        task.setEstimatedWorkload(estimatedWorkload);
        task.setTechnicalDesignUrl(technicalDesignUrl);
        task.setStartDate(startDate);
        task.setEndDate(endDate);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        
        return taskRepository.save(task);
    }

    /**
     * 更新研发子任务
     */
    public DevelopmentTask updateTask(Long id, String title, String description,
                                     String priority, BigDecimal estimatedWorkload,
                                     String technicalDesignUrl, LocalDate startDate, LocalDate endDate) {
        DevelopmentTask task = taskRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "研发子任务不存在"));
        
        task.setTitle(title);
        task.setDescription(description);
        if (priority != null && !priority.isBlank()) {
            task.setPriority(priority);
        }
        task.setEstimatedWorkload(estimatedWorkload);
        task.setTechnicalDesignUrl(technicalDesignUrl);
        task.setStartDate(startDate);
        task.setEndDate(endDate);
        task.setUpdatedAt(LocalDateTime.now());
        
        return taskRepository.save(task);
    }

    /**
     * 分配任务给研发经理或研发人员
     */
    public DevelopmentTask assignTask(Long id, Long assigneeId, String assigneeType) {
        DevelopmentTask task = taskRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "研发子任务不存在"));
        
        task.assignTo(assigneeId, assigneeType);
        return taskRepository.save(task);
    }

    /**
     * 开始任务
     */
    public DevelopmentTask startTask(Long id) {
        DevelopmentTask task = taskRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "研发子任务不存在"));
        
        task.start();
        return taskRepository.save(task);
    }

    /**
     * 完成任务
     */
    public DevelopmentTask completeTask(Long id) {
        DevelopmentTask task = taskRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "研发子任务不存在"));
        
        task.complete();
        return taskRepository.save(task);
    }

    /**
     * 关联技术评审
     */
    public DevelopmentTask linkReview(Long id, Long reviewId) {
        DevelopmentTask task = taskRepository.findById(id)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "研发子任务不存在"));
        
        task.linkReview(reviewId);
        return taskRepository.save(task);
    }
}

