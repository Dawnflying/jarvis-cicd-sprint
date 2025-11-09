package com.company.pm.application.statistics;

import com.company.pm.domain.requirement.model.Requirement;
import com.company.pm.domain.requirement.repository.RequirementRepository;
import com.company.pm.domain.user.model.User;
import com.company.pm.domain.user.repository.UserRepository;
import com.company.pm.domain.worktask.model.WorkTask;
import com.company.pm.domain.worktask.repository.WorkTaskRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 统计服务
 */
@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final WorkTaskRepository workTaskRepository;
    private final RequirementRepository requirementRepository;
    private final UserRepository userRepository;

    /**
     * 获取任务统计
     */
    public TaskStatistics getTaskStatistics(Long iterationId) {
        List<WorkTask> tasks;
        if (iterationId != null) {
            tasks = workTaskRepository.findByIterationId(iterationId);
        } else {
            // 查询所有任务（使用大分页）
            tasks = workTaskRepository.findTasks(1, 10000, null, null, null, null).getRecords();
        }

        TaskStatistics statistics = new TaskStatistics();
        statistics.setTotal(tasks.size());
        
        // 按状态统计
        Map<String, Long> statusCount = tasks.stream()
            .collect(Collectors.groupingBy(WorkTask::getStatus, Collectors.counting()));
        statistics.setPending(statusCount.getOrDefault("pending", 0L).intValue());
        statistics.setAssigned(statusCount.getOrDefault("assigned", 0L).intValue());
        statistics.setInProgress(statusCount.getOrDefault("in_progress", 0L).intValue());
        statistics.setBlocked(statusCount.getOrDefault("blocked", 0L).intValue());
        statistics.setCompleted(statusCount.getOrDefault("completed", 0L).intValue());
        statistics.setCancelled(statusCount.getOrDefault("cancelled", 0L).intValue());

        // 按类型统计
        Map<String, Long> typeCount = tasks.stream()
            .collect(Collectors.groupingBy(WorkTask::getTaskType, Collectors.counting()));
        statistics.setTypeStatistics(typeCount.entrySet().stream()
            .map(entry -> {
                TypeStatistic stat = new TypeStatistic();
                stat.setType(entry.getKey());
                stat.setCount(entry.getValue().intValue());
                return stat;
            })
            .collect(Collectors.toList()));

        return statistics;
    }

    /**
     * 获取执行人负载统计
     */
    public AssigneeWorkloadStatistics getAssigneeWorkloadStatistics(Long iterationId) {
        List<WorkTask> tasks;
        if (iterationId != null) {
            tasks = workTaskRepository.findByIterationId(iterationId);
        } else {
            // 查询所有任务（使用大分页）
            tasks = workTaskRepository.findTasks(1, 10000, null, null, null, null).getRecords();
        }

        // 过滤出已分配的任务
        List<WorkTask> assignedTasks = tasks.stream()
            .filter(task -> task.getAssigneeId() != null)
            .collect(Collectors.toList());

        // 按执行人统计
        Map<Long, List<WorkTask>> tasksByAssignee = assignedTasks.stream()
            .collect(Collectors.groupingBy(WorkTask::getAssigneeId));

        List<AssigneeWorkload> workloads = new ArrayList<>();
        for (Map.Entry<Long, List<WorkTask>> entry : tasksByAssignee.entrySet()) {
            Long assigneeId = entry.getKey();
            List<WorkTask> assigneeTasks = entry.getValue();
            
            User user = userRepository.findById(assigneeId).orElse(null);
            if (user == null) continue;

            AssigneeWorkload workload = new AssigneeWorkload();
            workload.setAssigneeId(assigneeId);
            workload.setAssigneeName(user.getRealName() != null ? user.getRealName() : user.getUsername());
            workload.setTotalTasks(assigneeTasks.size());
            
            // 统计各状态任务数
            workload.setPendingTasks((int) assigneeTasks.stream().filter(t -> "pending".equals(t.getStatus())).count());
            workload.setAssignedTasks((int) assigneeTasks.stream().filter(t -> "assigned".equals(t.getStatus())).count());
            workload.setInProgressTasks((int) assigneeTasks.stream().filter(t -> "in_progress".equals(t.getStatus())).count());
            workload.setCompletedTasks((int) assigneeTasks.stream().filter(t -> "completed".equals(t.getStatus())).count());
            
            // 计算总工时
            int totalHours = assigneeTasks.stream()
                .filter(t -> t.getEstimatedDuration() != null)
                .mapToInt(WorkTask::getEstimatedDuration)
                .sum();
            workload.setTotalEstimatedHours(totalHours);

            workloads.add(workload);
        }

        AssigneeWorkloadStatistics statistics = new AssigneeWorkloadStatistics();
        statistics.setWorkloads(workloads);
        return statistics;
    }

    /**
     * 获取需求甘特图数据
     */
    public RequirementGanttData getRequirementGanttData(Long iterationId) {
        List<Requirement> requirements;
        if (iterationId != null) {
            requirements = requirementRepository.findRequirements(1, 10000, null, null, null, null, iterationId).getRecords();
        } else {
            requirements = requirementRepository.findRequirements(1, 10000, null, null, null, null, null).getRecords();
        }

        List<RequirementGanttItem> items = requirements.stream()
            .map(req -> {
                RequirementGanttItem item = new RequirementGanttItem();
                item.setId(req.getId());
                item.setReqNumber(req.getReqNumber());
                item.setTitle(req.getTitle());
                item.setStatus(req.getStatus());
                item.setPriority(req.getPriority());
                
                // 如果有迭代，使用迭代的开始和结束日期
                if (req.getIterationId() != null) {
                    // 这里需要查询迭代信息，简化处理，使用创建时间和更新时间
                    item.setStartDate(req.getCreatedAt() != null ? req.getCreatedAt().toLocalDate() : null);
                    item.setEndDate(req.getUpdatedAt() != null ? req.getUpdatedAt().toLocalDate() : null);
                } else {
                    item.setStartDate(req.getCreatedAt() != null ? req.getCreatedAt().toLocalDate() : null);
                    item.setEndDate(req.getUpdatedAt() != null ? req.getUpdatedAt().toLocalDate() : null);
                }
                
                return item;
            })
            .collect(Collectors.toList());

        RequirementGanttData data = new RequirementGanttData();
        data.setItems(items);
        return data;
    }

    @Data
    public static class TaskStatistics {
        private Integer total;
        private Integer pending;
        private Integer assigned;
        private Integer inProgress;
        private Integer blocked;
        private Integer completed;
        private Integer cancelled;
        private List<TypeStatistic> typeStatistics = new ArrayList<>();
    }

    @Data
    public static class TypeStatistic {
        private String type;
        private Integer count;
    }

    @Data
    public static class AssigneeWorkloadStatistics {
        private List<AssigneeWorkload> workloads = new ArrayList<>();
    }

    @Data
    public static class AssigneeWorkload {
        private Long assigneeId;
        private String assigneeName;
        private Integer totalTasks;
        private Integer pendingTasks;
        private Integer assignedTasks;
        private Integer inProgressTasks;
        private Integer completedTasks;
        private Integer totalEstimatedHours;
    }

    @Data
    public static class RequirementGanttData {
        private List<RequirementGanttItem> items = new ArrayList<>();
    }

    @Data
    public static class RequirementGanttItem {
        private Long id;
        private String reqNumber;
        private String title;
        private String status;
        private String priority;
        private java.time.LocalDate startDate;
        private java.time.LocalDate endDate;
    }
}

