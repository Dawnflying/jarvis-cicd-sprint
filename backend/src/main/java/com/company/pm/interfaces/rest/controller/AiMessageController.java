package com.company.pm.interfaces.rest.controller;

import com.company.pm.application.ai.AiMessageService;
import com.company.pm.common.result.Result;
import com.company.pm.common.util.JwtUtil;
import com.company.pm.domain.ai.model.AiMessage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AI消息控制器
 */
@Tag(name = "AI消息", description = "AI助手消息通知")
@RestController
@RequestMapping("/ai/messages")
@RequiredArgsConstructor
public class AiMessageController {
    
    private final AiMessageService aiMessageService;
    private final JwtUtil jwtUtil;
    
    /**
     * 获取当前用户未读消息
     */
    @GetMapping("/unread")
    @Operation(summary = "获取未读消息", description = "获取当前用户的未读AI消息")
    public Result<List<AiMessage>> getUnreadMessages(
        @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        Long userId = getCurrentUserId(authorization);
        if (userId == null) {
            return Result.fail(401, "未登录");
        }
        List<AiMessage> messages = aiMessageService.getUnreadMessages(userId);
        return Result.success(messages);
    }
    
    /**
     * 获取当前用户最近消息
     */
    @GetMapping("/recent")
    @Operation(summary = "获取最近消息", description = "获取当前用户的最近AI消息")
    public Result<List<AiMessage>> getRecentMessages(
        @RequestParam(defaultValue = "20") int limit,
        @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        Long userId = getCurrentUserId(authorization);
        if (userId == null) {
            return Result.fail(401, "未登录");
        }
        List<AiMessage> messages = aiMessageService.getRecentMessages(userId, limit);
        return Result.success(messages);
    }
    
    /**
     * 标记消息为已读
     */
    @PutMapping("/{id}/read")
    @Operation(summary = "标记消息为已读", description = "将指定消息标记为已读")
    public Result<Void> markAsRead(@PathVariable Long id) {
        aiMessageService.markAsRead(id);
        return Result.success();
    }
    
    /**
     * 标记所有消息为已读
     */
    @PutMapping("/read-all")
    @Operation(summary = "标记所有消息为已读", description = "将当前用户的所有消息标记为已读")
    public Result<Void> markAllAsRead(
        @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        Long userId = getCurrentUserId(authorization);
        if (userId == null) {
            return Result.fail(401, "未登录");
        }
        aiMessageService.markAllAsRead(userId);
        return Result.success();
    }
    
    private Long getCurrentUserId(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        try {
            String token = authorization.replace("Bearer ", "");
            return jwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            return null;
        }
    }
}

