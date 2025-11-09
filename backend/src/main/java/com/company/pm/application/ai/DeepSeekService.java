package com.company.pm.application.ai;

import com.company.pm.application.ai.dto.DeepSeekChatRequest;
import com.company.pm.application.ai.dto.DeepSeekStreamResponse;
import com.company.pm.common.config.DeepSeekConfig;
import com.company.pm.common.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * DeepSeek AI服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeepSeekService {
    
    private final DeepSeekConfig deepSeekConfig;
    private final ObjectMapper objectMapper;
    private final WebClient webClient;
    private final JwtUtil jwtUtil;
    
    /**
     * 流式聊天
     */
    public Flux<ServerSentEvent<String>> streamChat(String question, String sessionId, String token) {
        Long userId = null;
        if (token != null && token.startsWith("Bearer ")) {
            try {
                userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            } catch (Exception e) {
                log.warn("Failed to parse user ID from token", e);
            }
        }
        
        // 构建消息列表
        List<DeepSeekChatRequest.Message> messages = new ArrayList<>();
        
        // 系统提示词
        String systemPrompt = buildSystemPrompt(userId);
        messages.add(new DeepSeekChatRequest.Message("system", systemPrompt));
        
        // 用户消息
        messages.add(new DeepSeekChatRequest.Message("user", question));
        
        // 构建工具列表（MCP方式）
        List<DeepSeekChatRequest.Tool> tools = buildTools();
        
        // 构建请求
        DeepSeekChatRequest request = new DeepSeekChatRequest();
        request.setModel(deepSeekConfig.getModel());
        request.setMessages(messages);
        request.setTemperature(deepSeekConfig.getTemperature());
        request.setMax_tokens(deepSeekConfig.getMaxTokens());
        request.setStream(true);
        request.setTools(tools);
        
        // 调用DeepSeek API
        return webClient.post()
            .uri(deepSeekConfig.getApiUrl())
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + deepSeekConfig.getApiKey())
            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .header(HttpHeaders.ACCEPT, MediaType.TEXT_EVENT_STREAM_VALUE)
            .bodyValue(request)
            .retrieve()
            .bodyToFlux(String.class)
            .flatMap(data -> {
                if (data.startsWith("data: ")) {
                    String json = data.substring(6).trim();
                    if ("[DONE]".equals(json)) {
                        return Flux.just(ServerSentEvent.<String>builder()
                            .data("[DONE]")
                            .build());
                    }
                    if (!json.isEmpty()) {
                        try {
                            DeepSeekStreamResponse response = objectMapper.readValue(json, DeepSeekStreamResponse.class);
                            if (response.getChoices() != null && !response.getChoices().isEmpty()) {
                                DeepSeekStreamResponse.Choice.Delta delta = response.getChoices().get(0).getDelta();
                                if (delta != null) {
                                    if (delta.getContent() != null) {
                                        return Flux.just(ServerSentEvent.<String>builder()
                                            .data(delta.getContent())
                                            .build());
                                    }
                                    // 处理工具调用
                                    if (delta.getTool_calls() != null && !delta.getTool_calls().isEmpty()) {
                                        // 这里需要累积工具调用，暂时返回空
                                        return Flux.empty();
                                    }
                                }
                            }
                        } catch (Exception e) {
                            log.error("Failed to parse SSE data: " + json, e);
                        }
                    }
                }
                return Flux.empty();
            })
            .timeout(Duration.ofMinutes(5))
            .doOnError(error -> log.error("DeepSeek API error", error));
    }
    
    /**
     * 构建系统提示词
     */
    private String buildSystemPrompt(Long userId) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一个专业的研发项目管理助手。你可以帮助用户：\n\n");
        prompt.append("1. 查询需求、任务、迭代等信息\n");
        prompt.append("2. 创建需求、任务、子任务\n");
        prompt.append("3. 修改需求、任务信息\n");
        prompt.append("4. 分配执行人\n");
        prompt.append("5. 完成任务\n\n");
        prompt.append("请使用提供的工具函数来执行操作。如果用户的问题需要调用工具，请使用工具函数。\n");
        prompt.append("回答要简洁明了，使用中文。");
        return prompt.toString();
    }
    
    /**
     * 构建工具列表（MCP方式）
     */
    private List<DeepSeekChatRequest.Tool> buildTools() {
        List<DeepSeekChatRequest.Tool> tools = new ArrayList<>();
        
        // 查询需求
        tools.add(createTool("query_requirements", 
            "查询需求列表，支持按状态、类型、优先级等条件筛选",
            createSchema(Map.of(
                "type", "object",
                "properties", Map.of(
                    "page", Map.of("type", "integer", "description", "页码，从1开始"),
                    "size", Map.of("type", "integer", "description", "每页数量"),
                    "status", Map.of("type", "string", "description", "需求状态"),
                    "type", Map.of("type", "string", "description", "需求类型：feature/hotfix/small_feature"),
                    "priority", Map.of("type", "string", "description", "优先级：P0/P1/P2/P3")
                )
            ))
        ));
        
        // 创建需求
        tools.add(createTool("create_requirement",
            "创建新需求",
            createSchema(Map.of(
                "type", "object",
                "required", List.of("title", "type", "priority"),
                "properties", Map.of(
                    "title", Map.of("type", "string", "description", "需求标题"),
                    "description", Map.of("type", "string", "description", "需求描述"),
                    "type", Map.of("type", "string", "enum", List.of("feature", "hotfix", "small_feature"), "description", "需求类型"),
                    "priority", Map.of("type", "string", "enum", List.of("P0", "P1", "P2", "P3"), "description", "优先级"),
                    "iterationId", Map.of("type", "integer", "description", "迭代ID（可选）")
                )
            ))
        ));
        
        // 修改需求
        tools.add(createTool("update_requirement",
            "修改需求信息",
            createSchema(Map.of(
                "type", "object",
                "required", List.of("id"),
                "properties", Map.of(
                    "id", Map.of("type", "integer", "description", "需求ID"),
                    "title", Map.of("type", "string", "description", "需求标题"),
                    "description", Map.of("type", "string", "description", "需求描述"),
                    "priority", Map.of("type", "string", "enum", List.of("P0", "P1", "P2", "P3"), "description", "优先级")
                )
            ))
        ));
        
        // 查询任务
        tools.add(createTool("query_work_tasks",
            "查询工作任务列表",
            createSchema(Map.of(
                "type", "object",
                "properties", Map.of(
                    "page", Map.of("type", "integer", "description", "页码"),
                    "size", Map.of("type", "integer", "description", "每页数量"),
                    "status", Map.of("type", "string", "description", "任务状态"),
                    "iterationId", Map.of("type", "integer", "description", "迭代ID")
                )
            ))
        ));
        
        // 创建子任务
        tools.add(createTool("create_subtask",
            "为工作任务创建子任务",
            createSchema(Map.of(
                "type", "object",
                "required", List.of("taskId", "title"),
                "properties", Map.of(
                    "taskId", Map.of("type", "integer", "description", "父任务ID"),
                    "title", Map.of("type", "string", "description", "子任务标题"),
                    "description", Map.of("type", "string", "description", "子任务描述")
                )
            ))
        ));
        
        // 分配执行人
        tools.add(createTool("assign_task",
            "为任务分配执行人",
            createSchema(Map.of(
                "type", "object",
                "required", List.of("taskId", "assigneeId"),
                "properties", Map.of(
                    "taskId", Map.of("type", "integer", "description", "任务ID"),
                    "assigneeId", Map.of("type", "integer", "description", "执行人用户ID")
                )
            ))
        ));
        
        // 完成任务
        tools.add(createTool("complete_task",
            "完成任务",
            createSchema(Map.of(
                "type", "object",
                "required", List.of("taskId"),
                "properties", Map.of(
                    "taskId", Map.of("type", "integer", "description", "任务ID")
                )
            ))
        ));
        
        return tools;
    }
    
    private DeepSeekChatRequest.Tool createTool(String name, String description, Map<String, Object> parameters) {
        DeepSeekChatRequest.Tool tool = new DeepSeekChatRequest.Tool();
        DeepSeekChatRequest.Tool.Function function = new DeepSeekChatRequest.Tool.Function();
        function.setName(name);
        function.setDescription(description);
        function.setParameters(parameters);
        tool.setFunction(function);
        return tool;
    }
    
    private Map<String, Object> createSchema(Map<String, Object> schema) {
        return schema;
    }
}

