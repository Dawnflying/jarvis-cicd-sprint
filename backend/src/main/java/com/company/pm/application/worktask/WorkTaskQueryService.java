package com.company.pm.application.worktask;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.pm.domain.user.repository.UserRepository;
import com.company.pm.domain.worktask.model.WorkSubtask;
import com.company.pm.domain.worktask.model.WorkTask;
import com.company.pm.domain.worktask.model.WorkTaskDependency;
import com.company.pm.domain.worktask.repository.WorkSubtaskRepository;
import com.company.pm.domain.worktask.repository.WorkTaskDependencyRepository;
import com.company.pm.domain.worktask.repository.WorkTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 工作任务查询服务
 */
@Service
@RequiredArgsConstructor
public class WorkTaskQueryService {

    private final WorkTaskRepository workTaskRepository;
    private final WorkTaskDependencyRepository workTaskDependencyRepository;
    private final WorkSubtaskRepository workSubtaskRepository;
    private final UserRepository userRepository;

    /**
     * 分页查询工作任务列表
     */
    public Page<WorkTask> listTasks(int page, int size, Long iterationId, String taskType, 
                                   String status, Long assigneeId) {
        return workTaskRepository.findTasks(page, size, iterationId, taskType, status, assigneeId);
    }

    /**
     * 查询工作任务详情
     */
    public WorkTask getTaskDetail(Long id) {
        WorkTask task = workTaskRepository.findById(id)
            .orElseThrow(() -> new com.company.pm.common.exception.BusinessException(
                com.company.pm.common.result.ResultCode.DATA_NOT_FOUND, "工作任务不存在"));
        
        // 加载依赖任务ID列表
        List<WorkTaskDependency> dependencies = workTaskDependencyRepository.findByTaskId(id);
        List<Long> dependencyTaskIds = dependencies.stream()
            .map(WorkTaskDependency::getDependsOnTaskId)
            .collect(Collectors.toList());
        task.setDependencyTaskIds(dependencyTaskIds);
        
        return task;
    }

    /**
     * 获取迭代的工作任务流DAG图数据
     */
    public WorkflowDAGData getIterationWorkflowDAG(Long iterationId) {
        List<WorkTask> tasks = workTaskRepository.findByIterationId(iterationId);
        
        // 加载所有依赖关系
        Map<Long, List<WorkTaskDependency>> dependenciesMap = tasks.stream()
            .collect(Collectors.toMap(
                WorkTask::getId,
                task -> workTaskDependencyRepository.findByTaskId(task.getId())
            ));
        
        // 加载所有子任务
        Map<Long, List<WorkSubtask>> subtasksMap = tasks.stream()
            .collect(Collectors.toMap(
                WorkTask::getId,
                task -> workSubtaskRepository.findByWorkTaskId(task.getId())
            ));
        
        // 构建节点数据
        List<DAGNode> nodes = tasks.stream()
            .map(task -> {
                DAGNode node = new DAGNode();
                node.setId(task.getId());
                node.setTaskNumber(task.getTaskNumber());
                node.setTaskType(task.getTaskType());
                node.setTitle(task.getTitle());
                node.setStatus(task.getStatus());
                node.setAssigneeId(task.getAssigneeId());
                
                // 加载执行人信息
                if (task.getAssigneeId() != null) {
                    userRepository.findById(task.getAssigneeId()).ifPresent(user -> {
                        node.setAssigneeId(user.getId());
                        node.setAssigneeName(user.getRealName() != null ? user.getRealName() : user.getUsername());
                    });
                }
                
                node.setPlannedStartTime(task.getPlannedStartTime());
                node.setPlannedEndTime(task.getPlannedEndTime());
                
                // 加载子任务
                List<WorkSubtask> subtasks = subtasksMap.getOrDefault(task.getId(), new ArrayList<>());
                node.setSubtasks(subtasks.stream().map(subtask -> {
                    DAGSubtask dagSubtask = new DAGSubtask();
                    dagSubtask.setId(subtask.getId());
                    dagSubtask.setSubtaskNumber(subtask.getSubtaskNumber());
                    dagSubtask.setTitle(subtask.getTitle());
                    dagSubtask.setStatus(subtask.getStatus());
                    dagSubtask.setAssigneeId(subtask.getAssigneeId());
                    dagSubtask.setPlannedStartTime(subtask.getPlannedStartTime());
                    dagSubtask.setPlannedEndTime(subtask.getPlannedEndTime());
                    if (subtask.getAssigneeId() != null) {
                        userRepository.findById(subtask.getAssigneeId()).ifPresent(user -> {
                            dagSubtask.setAssigneeName(user.getRealName() != null ? user.getRealName() : user.getUsername());
                        });
                    }
                    return dagSubtask;
                }).collect(Collectors.toList()));
                
                return node;
            })
            .collect(Collectors.toList());
        
        // 构建边数据
        List<DAGEdge> edges = new ArrayList<>();
        for (Map.Entry<Long, List<WorkTaskDependency>> entry : dependenciesMap.entrySet()) {
            Long taskId = entry.getKey();
            List<WorkTaskDependency> dependencies = entry.getValue();
            
            for (WorkTaskDependency dep : dependencies) {
                DAGEdge edge = new DAGEdge();
                edge.setId("edge_" + dep.getDependsOnTaskId() + "_" + taskId);
                edge.setSource(dep.getDependsOnTaskId());
                edge.setTarget(taskId);
                edge.setDependencyType(dep.getDependencyType());
                edges.add(edge);
            }
        }
        
        WorkflowDAGData dagData = new WorkflowDAGData();
        dagData.setNodes(nodes);
        dagData.setEdges(edges);
        
        return dagData;
    }

    /**
     * 获取任务的DAG图数据（包含依赖关系）
     */
    public WorkTaskDAGData getTaskDAG(Long taskId) {
        WorkTask task = workTaskRepository.findById(taskId)
            .orElseThrow(() -> new com.company.pm.common.exception.BusinessException(
                com.company.pm.common.result.ResultCode.DATA_NOT_FOUND, "工作任务不存在"));
        
        // 加载依赖任务
        List<WorkTaskDependency> dependencies = workTaskDependencyRepository.findByTaskId(taskId);
        List<WorkTask> dependencyTasks = dependencies.stream()
            .map(dep -> workTaskRepository.findById(dep.getDependsOnTaskId()).orElse(null))
            .filter(task1 -> task1 != null)
            .collect(Collectors.toList());
        
        // 加载后续任务（依赖此任务的任务）
        List<WorkTaskDependency> dependentDeps = workTaskDependencyRepository.findByDependsOnTaskId(taskId);
        List<WorkTask> dependentTasks = dependentDeps.stream()
            .map(dep -> workTaskRepository.findById(dep.getTaskId()).orElse(null))
            .filter(task1 -> task1 != null)
            .collect(Collectors.toList());
        
        WorkTaskDAGData dagData = new WorkTaskDAGData();
        dagData.setTask(task);
        dagData.setDependencyTasks(dependencyTasks);
        dagData.setDependentTasks(dependentTasks);
        
        return dagData;
    }

    /**
     * DAG节点数据
     */
    public static class DAGNode {
        private Long id;
        private String taskNumber;
        private String taskType;
        private String title;
        private String status;
        private Long assigneeId;
        private String assigneeName;
        private java.time.LocalDateTime plannedStartTime;
        private java.time.LocalDateTime plannedEndTime;
        private List<DAGSubtask> subtasks = new ArrayList<>();

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTaskNumber() { return taskNumber; }
        public void setTaskNumber(String taskNumber) { this.taskNumber = taskNumber; }
        public String getTaskType() { return taskType; }
        public void setTaskType(String taskType) { this.taskType = taskType; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public Long getAssigneeId() { return assigneeId; }
        public void setAssigneeId(Long assigneeId) { this.assigneeId = assigneeId; }
        public String getAssigneeName() { return assigneeName; }
        public void setAssigneeName(String assigneeName) { this.assigneeName = assigneeName; }
        public java.time.LocalDateTime getPlannedStartTime() { return plannedStartTime; }
        public void setPlannedStartTime(java.time.LocalDateTime plannedStartTime) { this.plannedStartTime = plannedStartTime; }
        public java.time.LocalDateTime getPlannedEndTime() { return plannedEndTime; }
        public void setPlannedEndTime(java.time.LocalDateTime plannedEndTime) { this.plannedEndTime = plannedEndTime; }
        public List<DAGSubtask> getSubtasks() { return subtasks; }
        public void setSubtasks(List<DAGSubtask> subtasks) { this.subtasks = subtasks; }
    }

    /**
     * DAG子任务数据
     */
    public static class DAGSubtask {
        private Long id;
        private String subtaskNumber;
        private String title;
        private String status;
        private Long assigneeId;
        private String assigneeName;
        private java.time.LocalDateTime plannedStartTime;
        private java.time.LocalDateTime plannedEndTime;

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getSubtaskNumber() { return subtaskNumber; }
        public void setSubtaskNumber(String subtaskNumber) { this.subtaskNumber = subtaskNumber; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public Long getAssigneeId() { return assigneeId; }
        public void setAssigneeId(Long assigneeId) { this.assigneeId = assigneeId; }
        public String getAssigneeName() { return assigneeName; }
        public void setAssigneeName(String assigneeName) { this.assigneeName = assigneeName; }
        public java.time.LocalDateTime getPlannedStartTime() { return plannedStartTime; }
        public void setPlannedStartTime(java.time.LocalDateTime plannedStartTime) { this.plannedStartTime = plannedStartTime; }
        public java.time.LocalDateTime getPlannedEndTime() { return plannedEndTime; }
        public void setPlannedEndTime(java.time.LocalDateTime plannedEndTime) { this.plannedEndTime = plannedEndTime; }
    }

    /**
     * DAG边数据
     */
    public static class DAGEdge {
        private String id;
        private Long source;
        private Long target;
        private String dependencyType;

        // Getters and Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public Long getSource() { return source; }
        public void setSource(Long source) { this.source = source; }
        public Long getTarget() { return target; }
        public void setTarget(Long target) { this.target = target; }
        public String getDependencyType() { return dependencyType; }
        public void setDependencyType(String dependencyType) { this.dependencyType = dependencyType; }
    }

    /**
     * 工作流DAG数据
     */
    public static class WorkflowDAGData {
        private List<DAGNode> nodes;
        private List<DAGEdge> edges;

        // Getters and Setters
        public List<DAGNode> getNodes() { return nodes; }
        public void setNodes(List<DAGNode> nodes) { this.nodes = nodes; }
        public List<DAGEdge> getEdges() { return edges; }
        public void setEdges(List<DAGEdge> edges) { this.edges = edges; }
    }

    /**
     * 任务DAG数据
     */
    public static class WorkTaskDAGData {
        private WorkTask task;
        private List<WorkTask> dependencyTasks;
        private List<WorkTask> dependentTasks;

        // Getters and Setters
        public WorkTask getTask() { return task; }
        public void setTask(WorkTask task) { this.task = task; }
        public List<WorkTask> getDependencyTasks() { return dependencyTasks; }
        public void setDependencyTasks(List<WorkTask> dependencyTasks) { this.dependencyTasks = dependencyTasks; }
        public List<WorkTask> getDependentTasks() { return dependentTasks; }
        public void setDependentTasks(List<WorkTask> dependentTasks) { this.dependentTasks = dependentTasks; }
    }
}

