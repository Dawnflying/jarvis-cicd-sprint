package com.company.pm.application.worktask;

import com.company.pm.common.exception.BusinessException;
import com.company.pm.common.result.ResultCode;
import com.company.pm.common.util.NumberGeneratorService;
import com.company.pm.domain.iteration.model.Iteration;
import com.company.pm.domain.iteration.repository.IterationRepository;
import com.company.pm.domain.requirement.model.Requirement;
import com.company.pm.domain.requirement.repository.RequirementRepository;
import com.company.pm.domain.worktask.model.TaskType;
import com.company.pm.domain.worktask.model.WorkTask;
import com.company.pm.domain.worktask.model.WorkTaskDependency;
import com.company.pm.domain.worktask.repository.WorkTaskDependencyRepository;
import com.company.pm.domain.worktask.repository.WorkTaskRepository;
import com.company.pm.application.worktask.config.WorkTaskDAGConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 工作任务流DAG图生成服务
 */
@Service
@RequiredArgsConstructor
public class WorkTaskDAGService {

    private final WorkTaskRepository workTaskRepository;
    private final WorkTaskDependencyRepository workTaskDependencyRepository;
    private final IterationRepository iterationRepository;
    private final RequirementRepository requirementRepository;
    private final WorkTaskDAGConfig dagConfig;
    private final NumberGeneratorService numberGeneratorService;
    private final TaskTimelineCalculator timelineCalculator;
    private final WorkTaskNotificationService notificationService;

    /**
     * 基于迭代需求生成工作任务流DAG图
     */
    @Transactional
    public List<WorkTask> generateWorkflow(Long iterationId) {
        // 1. 获取迭代信息
        Iteration iteration = iterationRepository.findById(iterationId)
            .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "迭代不存在"));

        // 2. 检查是否已生成工作流
        List<WorkTask> existingTasks = workTaskRepository.findByIterationId(iterationId);
        if (!existingTasks.isEmpty()) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "该迭代已生成工作任务流，请先删除现有任务");
        }

        // 3. 获取迭代关联的需求
        List<Requirement> requirements = new ArrayList<>();
        if (iteration.getRequirementIds() != null && !iteration.getRequirementIds().isEmpty()) {
            for (Long reqId : iteration.getRequirementIds()) {
                requirementRepository.findById(reqId)
                    .ifPresent(requirements::add);
            }
        }

        if (requirements.isEmpty()) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "迭代未关联任何需求，无法生成工作任务流");
        }

        // 4. 为每个需求生成标准任务流
        List<WorkTask> allTasks = new ArrayList<>();
        Map<String, List<WorkTask>> tasksByRequirement = new HashMap<>(); // key: requirementId, value: 该需求的任务列表

        for (Requirement requirement : requirements) {
            List<WorkTask> reqTasks = generateStandardTaskFlow(requirement, iteration);
            allTasks.addAll(reqTasks);
            tasksByRequirement.put(requirement.getId().toString(), reqTasks);
        }

        // 5. 先保存任务（获取ID）
        List<WorkTask> savedTasks = workTaskRepository.saveAll(allTasks);

        // 6. 设置任务依赖关系（按需求内顺序）
        List<WorkTaskDependency> dependencies = new ArrayList<>();
        TaskType[] standardWorkflow = dagConfig.getStandardWorkflow();
        
        for (Map.Entry<String, List<WorkTask>> entry : tasksByRequirement.entrySet()) {
            List<WorkTask> reqTasks = entry.getValue();
            
            // 按任务类型排序
            reqTasks.sort(Comparator.comparing(task -> {
                for (int i = 0; i < standardWorkflow.length; i++) {
                    if (standardWorkflow[i].getCode().equals(task.getTaskType())) {
                        return i;
                    }
                }
                return Integer.MAX_VALUE;
            }));

            // 设置依赖关系：每个任务依赖前一个任务
            for (int i = 1; i < reqTasks.size(); i++) {
                WorkTask currentTask = reqTasks.get(i);
                WorkTask previousTask = reqTasks.get(i - 1);
                
                WorkTaskDependency dependency = new WorkTaskDependency();
                dependency.setTaskId(currentTask.getId());
                dependency.setDependsOnTaskId(previousTask.getId());
                dependency.setDependencyType("finish_to_start");
                dependencies.add(dependency);
            }
        }

        // 7. 保存依赖关系
        workTaskDependencyRepository.saveAll(dependencies);

        // 8. 计算任务时间线（需要依赖关系已保存）
        timelineCalculator.calculateTimeline(savedTasks, iteration.getStartDate().atStartOfDay());
        
        // 9. 更新任务时间线
        workTaskRepository.saveAll(savedTasks);

        // 10. 为每个任务调度通知
        for (WorkTask task : savedTasks) {
            if (task.getAssigneeId() != null && task.getPlannedStartTime() != null) {
                notificationService.scheduleNotifications(task.getId());
            }
        }

        return savedTasks;
    }

    /**
     * 为单个需求生成标准任务流
     */
    private List<WorkTask> generateStandardTaskFlow(Requirement requirement, Iteration iteration) {
        List<WorkTask> tasks = new ArrayList<>();
        TaskType[] standardWorkflow = dagConfig.getStandardWorkflow();
        LocalDateTime now = LocalDateTime.now();

        for (TaskType taskType : standardWorkflow) {
            WorkTask task = new WorkTask();
            task.setTaskNumber(numberGeneratorService.generateWorkTaskNumber());
            task.setIterationId(iteration.getId());
            task.setTaskType(taskType.getCode());
            task.setTitle(requirement.getTitle() + " - " + taskType.getName());
            task.setDescription("基于需求 " + requirement.getReqNumber() + " 生成的标准任务");
            task.setStatus("pending");
            task.setPriority(requirement.getPriority() != null ? requirement.getPriority() : "P2");
            task.setRelatedRequirementId(requirement.getId());
            task.setEstimatedDuration(taskType.getDefaultDurationHours());
            task.setNotificationSent(false);
            task.setCreatedAt(now);
            task.setUpdatedAt(now);
            
            tasks.add(task);
        }

        return tasks;
    }


    /**
     * 验证DAG图是否有环
     */
    public boolean validateDAG(Long iterationId) {
        List<WorkTask> tasks = workTaskRepository.findByIterationId(iterationId);
        if (tasks.isEmpty()) {
            return true;
        }

        // 构建邻接表
        Map<Long, List<Long>> graph = new HashMap<>();
        Map<Long, Integer> inDegree = new HashMap<>();
        
        for (WorkTask task : tasks) {
            inDegree.put(task.getId(), 0);
            graph.put(task.getId(), new ArrayList<>());
        }

        // 加载依赖关系
        for (WorkTask task : tasks) {
            List<WorkTaskDependency> dependencies = workTaskDependencyRepository.findByTaskId(task.getId());
            for (WorkTaskDependency dep : dependencies) {
                graph.get(dep.getDependsOnTaskId()).add(task.getId());
                inDegree.put(task.getId(), inDegree.get(task.getId()) + 1);
            }
        }

        // 拓扑排序检测环
        Queue<Long> queue = new LinkedList<>();
        for (Map.Entry<Long, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.offer(entry.getKey());
            }
        }

        int count = 0;
        while (!queue.isEmpty()) {
            Long taskId = queue.poll();
            count++;
            
            for (Long dependentTaskId : graph.get(taskId)) {
                inDegree.put(dependentTaskId, inDegree.get(dependentTaskId) - 1);
                if (inDegree.get(dependentTaskId) == 0) {
                    queue.offer(dependentTaskId);
                }
            }
        }

        // 如果处理的任务数等于总任务数，说明没有环
        return count == tasks.size();
    }
}

