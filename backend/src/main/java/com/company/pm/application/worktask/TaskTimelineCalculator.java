package com.company.pm.application.worktask;

import com.company.pm.domain.worktask.model.WorkTask;
import com.company.pm.domain.worktask.model.WorkTaskDependency;
import com.company.pm.domain.worktask.repository.WorkTaskDependencyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 任务时间线计算服务
 */
@Service
@RequiredArgsConstructor
public class TaskTimelineCalculator {

    private final WorkTaskDependencyRepository workTaskDependencyRepository;

    /**
     * 计算任务时间线
     * 基于迭代开始时间和任务依赖关系，计算每个任务的计划开始和结束时间
     */
    public void calculateTimeline(List<WorkTask> tasks, LocalDateTime iterationStartTime) {
        if (tasks.isEmpty()) {
            return;
        }

        // 1. 构建任务映射
        Map<Long, WorkTask> taskMap = tasks.stream()
            .collect(Collectors.toMap(WorkTask::getId, task -> task));

        // 2. 构建依赖图
        Map<Long, List<Long>> dependencies = new HashMap<>();
        Map<Long, List<Long>> reverseDependencies = new HashMap<>();
        
        for (WorkTask task : tasks) {
            dependencies.put(task.getId(), new ArrayList<>());
            reverseDependencies.put(task.getId(), new ArrayList<>());
        }

        // 加载依赖关系（如果任务已保存）
        for (WorkTask task : tasks) {
            if (task.getId() != null) {
                List<WorkTaskDependency> deps = workTaskDependencyRepository.findByTaskId(task.getId());
                for (WorkTaskDependency dep : deps) {
                    Long depTaskId = dep.getDependsOnTaskId();
                    dependencies.get(task.getId()).add(depTaskId);
                    reverseDependencies.get(depTaskId).add(task.getId());
                }
            }
        }

        // 3. 拓扑排序
        List<Long> sortedTaskIds = topologicalSort(tasks, dependencies);

        // 4. 计算最早开始时间（ES）和最早结束时间（EF）
        Map<Long, LocalDateTime> earliestStart = new HashMap<>();
        Map<Long, LocalDateTime> earliestFinish = new HashMap<>();
        
        LocalDateTime currentTime = iterationStartTime;
        
        for (Long taskId : sortedTaskIds) {
            WorkTask task = taskMap.get(taskId);
            
            // 计算最早开始时间：取所有依赖任务的最晚结束时间
            LocalDateTime es = currentTime;
            if (dependencies.containsKey(taskId) && !dependencies.get(taskId).isEmpty()) {
                for (Long depTaskId : dependencies.get(taskId)) {
                    if (earliestFinish.containsKey(depTaskId)) {
                        LocalDateTime depFinish = earliestFinish.get(depTaskId);
                        if (depFinish.isAfter(es)) {
                            es = depFinish;
                        }
                    }
                }
            }
            
            earliestStart.put(taskId, es);
            
            // 计算最早结束时间：最早开始时间 + 预估时长
            int duration = task.getEstimatedDuration() != null ? task.getEstimatedDuration() : 2;
            LocalDateTime ef = es.plusHours(duration);
            earliestFinish.put(taskId, ef);
            
            task.setPlannedStartTime(es);
            task.setPlannedEndTime(ef);
        }

        // 5. 计算最晚开始时间（LS）和最晚结束时间（LF）
        // 从后往前计算
        Map<Long, LocalDateTime> latestFinish = new HashMap<>();
        Map<Long, LocalDateTime> latestStart = new HashMap<>();
        
        // 找到项目的结束时间（所有任务的最晚结束时间）
        LocalDateTime projectEndTime = earliestFinish.values().stream()
            .max(LocalDateTime::compareTo)
            .orElse(iterationStartTime.plusDays(14)); // 默认2周
        
        // 从后往前计算
        Collections.reverse(sortedTaskIds);
        for (Long taskId : sortedTaskIds) {
            WorkTask task = taskMap.get(taskId);
            
            // 计算最晚结束时间：取所有后续任务的最早开始时间，如果没有后续任务，则为项目结束时间
            LocalDateTime lf = projectEndTime;
            if (reverseDependencies.containsKey(taskId) && !reverseDependencies.get(taskId).isEmpty()) {
                for (Long dependentTaskId : reverseDependencies.get(taskId)) {
                    if (earliestStart.containsKey(dependentTaskId)) {
                        LocalDateTime depStart = earliestStart.get(dependentTaskId);
                        if (depStart.isBefore(lf)) {
                            lf = depStart;
                        }
                    }
                }
            }
            
            latestFinish.put(taskId, lf);
            
            // 计算最晚开始时间：最晚结束时间 - 预估时长
            int duration = task.getEstimatedDuration() != null ? task.getEstimatedDuration() : 2;
            LocalDateTime ls = lf.minusHours(duration);
            latestStart.put(taskId, ls);
        }
    }

    /**
     * 拓扑排序
     */
    private List<Long> topologicalSort(List<WorkTask> tasks, Map<Long, List<Long>> dependencies) {
        Map<Long, Integer> inDegree = new HashMap<>();
        
        // 初始化入度
        for (WorkTask task : tasks) {
            inDegree.put(task.getId(), 0);
        }
        
        // 计算入度
        for (Map.Entry<Long, List<Long>> entry : dependencies.entrySet()) {
            List<Long> depTaskIds = entry.getValue();
            for (Long depTaskId : depTaskIds) {
                Long taskId = entry.getKey();
                inDegree.put(taskId, inDegree.get(taskId) + 1);
            }
        }
        
        // 拓扑排序
        Queue<Long> queue = new LinkedList<>();
        for (Map.Entry<Long, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.offer(entry.getKey());
            }
        }
        
        List<Long> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            Long taskId = queue.poll();
            result.add(taskId);
            
            // 更新依赖此任务的任务的入度
            for (Map.Entry<Long, List<Long>> entry : dependencies.entrySet()) {
                if (entry.getValue().contains(taskId)) {
                    int newInDegree = inDegree.get(entry.getKey()) - 1;
                    inDegree.put(entry.getKey(), newInDegree);
                    if (newInDegree == 0) {
                        queue.offer(entry.getKey());
                    }
                }
            }
        }
        
        return result;
    }
}

