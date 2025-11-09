package com.company.pm.application.ai;

import com.company.pm.application.requirement.RequirementQueryService;
import com.company.pm.application.requirement.RequirementService;
import com.company.pm.application.worktask.WorkSubtaskService;
import com.company.pm.application.worktask.WorkTaskQueryService;
import com.company.pm.application.worktask.WorkTaskService;
import com.company.pm.common.result.Result;
import com.company.pm.common.util.JwtUtil;
import com.company.pm.domain.requirement.model.Requirement;
import com.company.pm.domain.worktask.model.WorkSubtask;
import com.company.pm.domain.worktask.model.WorkTask;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * MCP工具调用服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class McpToolService {
    
    private final RequirementQueryService requirementQueryService;
    private final RequirementService requirementService;
    private final WorkTaskQueryService workTaskQueryService;
    private final WorkTaskService workTaskService;
    private final WorkSubtaskService workSubtaskService;
    private final ObjectMapper objectMapper;
    private final JwtUtil jwtUtil;
    
    /**
     * 执行工具调用
     */
    public String executeTool(String toolName, String argumentsJson, String token) {
        try {
            Long userId = getUserIdFromToken(token);
            Map<String, Object> args = objectMapper.readValue(argumentsJson, Map.class);
            
            switch (toolName) {
                case "query_requirements":
                    return queryRequirements(args);
                case "create_requirement":
                    return createRequirement(args, userId);
                case "update_requirement":
                    return updateRequirement(args);
                case "query_work_tasks":
                    return queryWorkTasks(args);
                case "create_subtask":
                    return createSubtask(args);
                case "assign_task":
                    return assignTask(args);
                case "complete_task":
                    return completeTask(args);
                default:
                    return "未知的工具函数: " + toolName;
            }
        } catch (Exception e) {
            log.error("工具调用失败: " + toolName, e);
            return "工具调用失败: " + e.getMessage();
        }
    }
    
    private String queryRequirements(Map<String, Object> args) {
        try {
            int page = args.get("page") != null ? ((Number) args.get("page")).intValue() : 1;
            int size = args.get("size") != null ? ((Number) args.get("size")).intValue() : 20;
            String status = args.get("status") != null ? args.get("status").toString() : null;
            String type = args.get("type") != null ? args.get("type").toString() : null;
            String priority = args.get("priority") != null ? args.get("priority").toString() : null;
            
            var result = requirementQueryService.listRequirements(page, size, status, type, priority, null, null);
            return "查询到 " + result.getTotal() + " 条需求。\n" + formatRequirements(result.getRecords());
        } catch (Exception e) {
            return "查询需求失败: " + e.getMessage();
        }
    }
    
    private String createRequirement(Map<String, Object> args, Long userId) {
        try {
            String title = args.get("title").toString();
            String description = args.get("description") != null ? args.get("description").toString() : "";
            String type = args.get("type").toString();
            String priority = args.get("priority").toString();
            Long iterationId = args.get("iterationId") != null ? ((Number) args.get("iterationId")).longValue() : null;
            
            Requirement req = requirementService.createRequirement(
                title, description, type, priority, "standard_track", iterationId, userId,
                null, null, null, null, null, null, null, null, null, null
            );
            return "需求创建成功！\n编号: " + req.getReqNumber() + "\n标题: " + req.getTitle();
        } catch (Exception e) {
            return "创建需求失败: " + e.getMessage();
        }
    }
    
    private String updateRequirement(Map<String, Object> args) {
        try {
            Long id = ((Number) args.get("id")).longValue();
            String title = args.get("title") != null ? args.get("title").toString() : null;
            String description = args.get("description") != null ? args.get("description").toString() : null;
            String priority = args.get("priority") != null ? args.get("priority").toString() : null;
            
            Requirement req = requirementService.updateRequirement(
                id, title, description, null, priority, null, null, null, null, null, null, null, null, null, null, null, null
            );
            return "需求更新成功！\n编号: " + req.getReqNumber() + "\n标题: " + req.getTitle();
        } catch (Exception e) {
            return "更新需求失败: " + e.getMessage();
        }
    }
    
    private String queryWorkTasks(Map<String, Object> args) {
        try {
            int page = args.get("page") != null ? ((Number) args.get("page")).intValue() : 1;
            int size = args.get("size") != null ? ((Number) args.get("size")).intValue() : 20;
            String status = args.get("status") != null ? args.get("status").toString() : null;
            Long iterationId = args.get("iterationId") != null ? ((Number) args.get("iterationId")).longValue() : null;
            
            var result = workTaskQueryService.listTasks(page, size, iterationId, null, status, null);
            return "查询到 " + result.getTotal() + " 个任务。\n" + formatWorkTasks(result.getRecords());
        } catch (Exception e) {
            return "查询任务失败: " + e.getMessage();
        }
    }
    
    private String createSubtask(Map<String, Object> args) {
        try {
            Long taskId = ((Number) args.get("taskId")).longValue();
            String title = args.get("title").toString();
            String description = args.get("description") != null ? args.get("description").toString() : "";
            
            WorkSubtask subtask = workSubtaskService.createSubtask(taskId, title, description, null, null, null, null);
            return "子任务创建成功！\n标题: " + subtask.getTitle();
        } catch (Exception e) {
            return "创建子任务失败: " + e.getMessage();
        }
    }
    
    private String assignTask(Map<String, Object> args) {
        try {
            Long taskId = ((Number) args.get("taskId")).longValue();
            Long assigneeId = ((Number) args.get("assigneeId")).longValue();
            
            WorkTask task = workTaskService.assignTask(taskId, assigneeId);
            return "任务分配成功！\n任务: " + task.getTitle();
        } catch (Exception e) {
            return "分配任务失败: " + e.getMessage();
        }
    }
    
    private String completeTask(Map<String, Object> args) {
        try {
            Long taskId = ((Number) args.get("taskId")).longValue();
            
            WorkTask task = workTaskService.completeTask(taskId);
            return "任务完成！\n任务: " + task.getTitle();
        } catch (Exception e) {
            return "完成任务失败: " + e.getMessage();
        }
    }
    
    private String formatRequirements(java.util.List<Requirement> requirements) {
        if (requirements == null || requirements.isEmpty()) {
            return "暂无需求";
        }
        StringBuilder sb = new StringBuilder();
        for (Requirement req : requirements) {
            sb.append("- ").append(req.getReqNumber()).append(": ").append(req.getTitle())
              .append(" (").append(req.getStatus()).append(")\n");
        }
        return sb.toString();
    }
    
    private String formatWorkTasks(java.util.List<WorkTask> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            return "暂无任务";
        }
        StringBuilder sb = new StringBuilder();
        for (WorkTask task : tasks) {
            sb.append("- ").append(task.getTaskNumber()).append(": ").append(task.getTitle())
              .append(" (").append(task.getStatus()).append(")\n");
        }
        return sb.toString();
    }
    
    private Long getUserIdFromToken(String token) {
        if (token == null || !token.startsWith("Bearer ")) {
            return null;
        }
        try {
            return jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        } catch (Exception e) {
            return null;
        }
    }
}

