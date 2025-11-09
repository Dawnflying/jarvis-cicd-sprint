package com.company.pm.interfaces.rest.controller;

import com.company.pm.application.ai.AiAssistantService;
import com.company.pm.application.ai.dto.AiChatRequest;
import com.company.pm.application.ai.dto.AiChatResponse;
import com.company.pm.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AI助手控制器
 * 提供智能问答功能
 */
@Tag(name = "AI助手", description = "智能问答和辅助功能")
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiAssistantController {

    private final AiAssistantService aiAssistantService;

    @PostMapping("/chat")
    @Operation(summary = "AI问答", description = "向AI助手提问并获取回答")
    public Result<AiChatResponse> chat(@Valid @RequestBody AiChatRequest request) {
        AiChatResponse response = aiAssistantService.chat(request);
        return Result.success(response);
    }

    @GetMapping("/common-questions")
    @Operation(summary = "获取常见问题", description = "获取常见问题列表")
    public Result<List<Map<String, String>>> getCommonQuestions() {
        List<Map<String, String>> questions = aiAssistantService.getCommonQuestions();
        return Result.success(questions);
    }
}
