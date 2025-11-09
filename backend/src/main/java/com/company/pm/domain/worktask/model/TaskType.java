package com.company.pm.domain.worktask.model;

/**
 * 工作任务类型枚举
 */
public enum TaskType {
    /**
     * 交互评审
     */
    INTERACTION_REVIEW("interaction_review", "交互评审", 2, "product_manager"),
    
    /**
     * UI评审
     */
    UI_REVIEW("ui_review", "UI评审", 2, "ui_designer"),
    
    /**
     * 概要设计评审
     */
    OUTLINE_DESIGN_REVIEW("outline_design_review", "概要设计评审", 4, "dev_leader"),
    
    /**
     * 详细技术评审
     */
    DETAILED_TECH_REVIEW("detailed_tech_review", "详细技术评审", 4, "architect"),
    
    /**
     * 开发任务
     */
    DEVELOPMENT_TASK("development_task", "开发任务", 40, "developer"),
    
    /**
     * 联调任务
     */
    INTEGRATION_TASK("integration_task", "联调任务", 8, "developer"),
    
    /**
     * 提测任务
     */
    TEST_SUBMISSION_TASK("test_submission_task", "提测任务", 2, "developer"),
    
    /**
     * 测试任务
     */
    TESTING_TASK("testing_task", "测试任务", 16, "qa"),
    
    /**
     * 测试分析评审
     */
    TEST_ANALYSIS_REVIEW("test_analysis_review", "测试分析评审", 2, "test_leader"),
    
    /**
     * 发布评审任务
     */
    RELEASE_REVIEW_TASK("release_review_task", "发布评审任务", 2, "release_manager"),
    
    /**
     * 发布任务
     */
    RELEASE_TASK("release_task", "发布任务", 4, "release_manager");
    
    private final String code;
    private final String name;
    private final int defaultDurationHours;
    private final String defaultRole;
    
    TaskType(String code, String name, int defaultDurationHours, String defaultRole) {
        this.code = code;
        this.name = name;
        this.defaultDurationHours = defaultDurationHours;
        this.defaultRole = defaultRole;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getName() {
        return name;
    }
    
    public int getDefaultDurationHours() {
        return defaultDurationHours;
    }
    
    public String getDefaultRole() {
        return defaultRole;
    }
    
    /**
     * 根据代码获取任务类型
     */
    public static TaskType fromCode(String code) {
        for (TaskType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的任务类型: " + code);
    }
    
    /**
     * 获取标准任务流顺序
     */
    public static TaskType[] getStandardWorkflow() {
        return new TaskType[]{
            INTERACTION_REVIEW,
            UI_REVIEW,
            OUTLINE_DESIGN_REVIEW,
            DETAILED_TECH_REVIEW,
            DEVELOPMENT_TASK,
            INTEGRATION_TASK,
            TEST_SUBMISSION_TASK,
            TESTING_TASK,
            TEST_ANALYSIS_REVIEW,
            RELEASE_REVIEW_TASK,
            RELEASE_TASK
        };
    }
}

