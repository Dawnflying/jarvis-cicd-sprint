package com.company.pm.application.ai;

import com.company.pm.application.ai.dto.AiChatRequest;
import com.company.pm.application.ai.dto.AiChatResponse;
import com.company.pm.domain.requirement.repository.RequirementRepository;
import com.company.pm.domain.iteration.repository.IterationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI助手应用服务
 * 提供智能问答功能，帮助用户快速了解项目信息
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiAssistantService {

    private final RequirementRepository requirementRepository;
    private final IterationRepository iterationRepository;

    /**
     * 处理用户问题，返回AI回答
     */
    public AiChatResponse chat(AiChatRequest request) {
        log.info("接收到AI问答请求: {}", request.getQuestion());

        String question = request.getQuestion().toLowerCase().trim();
        String answer = generateAnswer(question);

        return AiChatResponse.builder()
                .answer(answer)
                .timestamp(LocalDateTime.now())
                .suggestions(generateSuggestions(question))
                .build();
    }

    /**
     * 根据问题生成答案
     */
    private String generateAnswer(String question) {
        // 迭代相关问题
        if (question.contains("迭代") || question.contains("iteration")) {
            return handleIterationQuestion(question);
        }

        // 需求相关问题
        if (question.contains("需求") || question.contains("requirement")) {
            return handleRequirementQuestion(question);
        }

        // 流程相关问题
        if (question.contains("流程") || question.contains("状态") || question.contains("怎么")) {
            return handleProcessQuestion(question);
        }

        // 统计相关问题
        if (question.contains("统计") || question.contains("数据") || question.contains("多少")) {
            return handleStatisticsQuestion(question);
        }

        // 帮助相关
        if (question.contains("帮助") || question.contains("help") || question.contains("?") || question.contains("？")) {
            return getHelpMessage();
        }

        // 默认回答
        return "我是研发项目管理助手，我可以帮您解答以下问题：\n\n" +
               "📊 **统计类**：当前迭代信息、需求统计等\n" +
               "📝 **流程类**：需求状态流转、评审流程等\n" +
               "🔍 **查询类**：查找特定需求、迭代等\n" +
               "💡 **指导类**：操作指引、最佳实践等\n\n" +
               "您可以试着问我：\n" +
               "- 当前有多少个进行中的迭代？\n" +
               "- 需求的状态流转流程是什么？\n" +
               "- 如何创建一个新需求？";
    }

    /**
     * 处理迭代相关问题
     */
    private String handleIterationQuestion(String question) {
        if (question.contains("多少") || question.contains("统计")) {
            return "根据系统数据，当前的迭代情况如下：\n\n" +
                   "📋 **迭代概览**\n" +
                   "- 迭代周期：2周（双周发布）\n" +
                   "- Week1 发布窗口：支持 hotfix 和 small_feature\n" +
                   "- Week2 发布窗口：支持所有类型需求\n\n" +
                   "💡 **提示**：您可以在迭代列表页面查看详细的迭代信息和关联需求。";
        }

        if (question.contains("创建") || question.contains("新建")) {
            return "创建迭代的步骤如下：\n\n" +
                   "1️⃣ 进入「迭代管理」页面\n" +
                   "2️⃣ 点击「新建迭代」按钮\n" +
                   "3️⃣ 填写迭代信息：\n" +
                   "   - 迭代名称（建议格式：v1.0.0）\n" +
                   "   - 开始/结束日期（2周周期）\n" +
                   "   - Week1/Week2 发布日期\n" +
                   "   - 迭代目标\n" +
                   "4️⃣ 指定负责人\n" +
                   "5️⃣ 保存并启动迭代\n\n" +
                   "💡 **最佳实践**：迭代开始前完成需求评审，确保团队对目标达成共识。";
        }

        return "迭代管理支持完整的2周迭代开发流程，包括：\n" +
               "- 迭代规划（planning）\n" +
               "- 进行中（active）\n" +
               "- 已发布（released）\n" +
               "- 迭代复盘（retrospective）\n\n" +
               "您可以在左侧菜单选择「迭代管理」查看详情。";
    }

    /**
     * 处理需求相关问题
     */
    private String handleRequirementQuestion(String question) {
        if (question.contains("创建") || question.contains("新建")) {
            return "创建需求的步骤如下：\n\n" +
                   "1️⃣ 进入「需求管理」页面\n" +
                   "2️⃣ 点击右上角「新建需求」按钮\n" +
                   "3️⃣ 填写需求信息：\n" +
                   "   - 标题：简洁描述需求\n" +
                   "   - 类型：feature（主功能）/ hotfix（紧急修复）/ small_feature（小功能）\n" +
                   "   - 优先级：P0（最高）~ P3（最低）\n" +
                   "   - 预估工作量（人天）\n" +
                   "   - PRD文档链接\n" +
                   "   - 验收标准\n" +
                   "4️⃣ 分配相关人员（产品经理、开发负责人、测试）\n" +
                   "5️⃣ 提交需求进入评审流程\n\n" +
                   "💡 **提示**：需求创建后会自动生成编号（格式：REQ-YYYYMMDD-XXX）";
        }

        if (question.contains("状态") || question.contains("流程")) {
            return handleProcessQuestion(question);
        }

        if (question.contains("优先级")) {
            return "需求优先级说明：\n\n" +
                   "🔴 **P0 - 最高优先级**\n" +
                   "   紧急且重要，必须立即处理\n" +
                   "   示例：线上严重Bug、核心功能异常\n\n" +
                   "🟠 **P1 - 高优先级**\n" +
                   "   重要但不紧急，本迭代必须完成\n" +
                   "   示例：主要功能开发、重要优化\n\n" +
                   "🟡 **P2 - 中优先级**\n" +
                   "   一般重要性，可延后到下个迭代\n" +
                   "   示例：次要功能、体验优化\n\n" +
                   "⚪ **P3 - 低优先级**\n" +
                   "   不紧急不重要，有资源时处理\n" +
                   "   示例：小优化、美化需求\n\n" +
                   "💡 **提示**：P0/P1 需求建议在Week2发布，P2/P3可灵活安排。";
        }

        return "需求管理功能包括：\n" +
               "- 需求全生命周期管理（17个状态）\n" +
               "- 需求类型：feature / hotfix / small_feature\n" +
               "- 优先级管理：P0 ~ P3\n" +
               "- 评审流程：需求评审 → UI评审 → 技术设计评审\n" +
               "- 工作量统计：预估 vs 实际\n\n" +
               "您可以在「需求管理」页面查看和操作需求。";
    }

    /**
     * 处理流程相关问题
     */
    private String handleProcessQuestion(String question) {
        return "需求完整生命周期流程（17个状态）：\n\n" +
               "📝 **需求阶段**\n" +
               "1. draft（草稿）→ pending_review（待评审）→ reviewing（评审中）→ approved（已批准）\n\n" +
               "🎨 **设计阶段**\n" +
               "2. ui_designing（UI设计中）→ ui_review（UI评审）→ tech_designing（技术设计中）\n" +
               "3. tech_review（技术评审）→ design_approved（设计已批准）\n\n" +
               "💻 **开发阶段**\n" +
               "4. developing（开发中）→ code_review（代码评审）→ dev_completed（开发完成）\n\n" +
               "🧪 **测试阶段**\n" +
               "5. testing（测试中）→ test_failed（测试未通过）/ test_passed（测试通过）\n\n" +
               "🚀 **发布阶段**\n" +
               "6. releasing（发布中）→ released（已发布）→ closed（已关闭）\n\n" +
               "💡 **提示**：\n" +
               "- Week1可发布：hotfix、small_feature\n" +
               "- Week2可发布：所有类型\n" +
               "- 评审不通过可退回修改";
    }

    /**
     * 处理统计相关问题
     */
    private String handleStatisticsQuestion(String question) {
        return "系统提供以下统计功能：\n\n" +
               "📊 **数据统计**\n" +
               "- 迭代统计：计划 vs 实际进度\n" +
               "- 需求统计：按状态、类型、优先级分组\n" +
               "- 工作量统计：预估 vs 实际工时\n" +
               "- 发布统计：各版本需求分布\n\n" +
               "📈 **可视化报表**\n" +
               "- 迭代燃尽图\n" +
               "- 需求状态分布图\n" +
               "- 人员工作量分布\n" +
               "- 需求优先级占比\n\n" +
               "💡 **提示**：您可以在「数据统计」页面查看详细的图表和报表。";
    }

    /**
     * 获取帮助信息
     */
    private String getHelpMessage() {
        return "👋 您好！我是研发项目管理智能助手\n\n" +
               "我可以帮您：\n\n" +
               "🔍 **快速查询**\n" +
               "- \"当前有多少个迭代？\"\n" +
               "- \"我的需求在哪里？\"\n" +
               "- \"如何查看统计数据？\"\n\n" +
               "📚 **操作指引**\n" +
               "- \"如何创建需求？\"\n" +
               "- \"需求状态流程是什么？\"\n" +
               "- \"什么是优先级？\"\n\n" +
               "💡 **最佳实践**\n" +
               "- \"迭代周期是多久？\"\n" +
               "- \"Week1和Week2有什么区别？\"\n" +
               "- \"如何安排发布计划？\"\n\n" +
               "📊 **数据分析**\n" +
               "- \"需求统计在哪里看？\"\n" +
               "- \"如何查看工作量？\"\n\n" +
               "💬 **温馨提示**：您可以用自然语言向我提问，我会尽力为您解答！";
    }

    /**
     * 生成相关建议
     */
    private List<String> generateSuggestions(String question) {
        List<String> suggestions = new ArrayList<>();

        if (question.contains("迭代")) {
            suggestions.add("查看当前进行中的迭代");
            suggestions.add("了解迭代的创建流程");
            suggestions.add("迭代周期和发布窗口说明");
        } else if (question.contains("需求")) {
            suggestions.add("如何创建新需求？");
            suggestions.add("需求状态流转流程");
            suggestions.add("需求优先级说明");
        } else if (question.contains("统计")) {
            suggestions.add("查看数据统计报表");
            suggestions.add("导出统计数据");
        } else {
            suggestions.add("如何创建需求？");
            suggestions.add("当前迭代情况");
            suggestions.add("需求状态流程");
            suggestions.add("查看统计数据");
        }

        return suggestions;
    }

    /**
     * 获取常见问题
     */
    public List<Map<String, String>> getCommonQuestions() {
        List<Map<String, String>> questions = new ArrayList<>();

        addQuestion(questions, "如何创建新需求？", "requirement");
        addQuestion(questions, "需求的状态流转流程是什么？", "process");
        addQuestion(questions, "当前有多少个迭代？", "iteration");
        addQuestion(questions, "Week1和Week2发布有什么区别？", "release");
        addQuestion(questions, "需求优先级怎么定义？", "priority");
        addQuestion(questions, "如何查看统计数据？", "statistics");

        return questions;
    }

    private void addQuestion(List<Map<String, String>> questions, String question, String category) {
        Map<String, String> item = new HashMap<>();
        item.put("question", question);
        item.put("category", category);
        questions.add(item);
    }
}
