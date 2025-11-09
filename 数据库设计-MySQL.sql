-- ==========================================
-- 研发项目管理工具 - 数据库设计
-- MySQL 8.0+
-- ==========================================

-- 设置字符集
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ==========================================
-- 0. 删除已存在的表和视图（如果存在）
-- ==========================================

-- 删除视图（必须在删除表之前）
DROP VIEW IF EXISTS `v_bug_stats`;
DROP VIEW IF EXISTS `v_release_plan_stats`;
DROP VIEW IF EXISTS `v_iteration_requirement_stats`;

-- 删除表（按依赖关系逆序删除）
DROP TABLE IF EXISTS `audit_logs`;
DROP TABLE IF EXISTS `system_configs`;
DROP TABLE IF EXISTS `user_notification_preferences`;
DROP TABLE IF EXISTS `notification_logs`;
DROP TABLE IF EXISTS `notification_rules`;
DROP TABLE IF EXISTS `notification_templates`;
DROP TABLE IF EXISTS `retrospective_votes`;
DROP TABLE IF EXISTS `retrospective_items`;
DROP TABLE IF EXISTS `retrospective_participants`;
DROP TABLE IF EXISTS `retrospectives`;
DROP TABLE IF EXISTS `release_logs`;
DROP TABLE IF EXISTS `release_checklist`;
DROP TABLE IF EXISTS `release_items`;
DROP TABLE IF EXISTS `release_plans`;
DROP TABLE IF EXISTS `code_review_comments`;
DROP TABLE IF EXISTS `merge_requests`;
DROP TABLE IF EXISTS `code_branches`;
DROP TABLE IF EXISTS `bugs`;
DROP TABLE IF EXISTS `test_cases`;
DROP TABLE IF EXISTS `test_plans`;
DROP TABLE IF EXISTS `technical_designs`;
DROP TABLE IF EXISTS `ui_designs`;
DROP TABLE IF EXISTS `review_comments`;
DROP TABLE IF EXISTS `review_participants`;
DROP TABLE IF EXISTS `reviews`;
DROP TABLE IF EXISTS `work_task_notifications`;
DROP TABLE IF EXISTS `work_subtasks`;
DROP TABLE IF EXISTS `work_task_dependencies`;
DROP TABLE IF EXISTS `work_tasks`;
DROP TABLE IF EXISTS `development_tasks`;
DROP TABLE IF EXISTS `requirement_followers`;
DROP TABLE IF EXISTS `requirement_comments`;
DROP TABLE IF EXISTS `requirement_attachments`;
DROP TABLE IF EXISTS `requirement_status_history`;
DROP TABLE IF EXISTS `requirements`;
DROP TABLE IF EXISTS `iterations`;
DROP TABLE IF EXISTS `user_roles`;
DROP TABLE IF EXISTS `roles`;
DROP TABLE IF EXISTS `number_sequences`;
DROP TABLE IF EXISTS `users`;

-- ==========================================
-- 1. 基础表
-- ==========================================

-- 用户表
CREATE TABLE IF NOT EXISTS `users` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `real_name` VARCHAR(100) NOT NULL COMMENT '真实姓名',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '手机号',
    `feishu_user_id` VARCHAR(100) COMMENT '飞书用户ID',
    `avatar_url` VARCHAR(500) COMMENT '头像URL',
    `department` VARCHAR(100) COMMENT '部门',
    `role` VARCHAR(50) COMMENT '角色',
    `status` VARCHAR(20) DEFAULT 'active' COMMENT '状态',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_username` (`username`),
    INDEX `idx_feishu_user_id` (`feishu_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色权限表
CREATE TABLE IF NOT EXISTS `roles` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `role_name` VARCHAR(50) NOT NULL UNIQUE COMMENT '角色名称',
    `role_code` VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    `description` TEXT COMMENT '描述',
    `permissions` JSON COMMENT '权限JSON',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS `user_roles` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 编号序列表
CREATE TABLE IF NOT EXISTS `number_sequences` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `type` VARCHAR(50) NOT NULL COMMENT '编号类型: iteration/requirement/review/release',
    `date_str` VARCHAR(8) NOT NULL COMMENT '日期字符串: YYYYMMDD',
    `sequence_value` INT NOT NULL DEFAULT 1 COMMENT '序列值',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_type_date` (`type`, `date_str`),
    INDEX `idx_type` (`type`),
    INDEX `idx_date_str` (`date_str`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='编号序列表';

-- ==========================================
-- 2. 迭代管理
-- ==========================================

-- 迭代表
CREATE TABLE IF NOT EXISTS `iterations` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `iteration_number` VARCHAR(50) NOT NULL UNIQUE COMMENT '迭代编号',
    `iteration_name` VARCHAR(200) NOT NULL COMMENT '迭代名称',
    `start_date` DATE NOT NULL COMMENT '开始日期',
    `end_date` DATE NOT NULL COMMENT '结束日期',
    `week1_release_date` DATE NOT NULL COMMENT '第一周发布日期',
    `week2_release_date` DATE NOT NULL COMMENT '第二周发布日期',
    `status` VARCHAR(30) DEFAULT 'planning' COMMENT '状态',
    `owner_id` BIGINT COMMENT '负责人ID',
    `description` TEXT COMMENT '描述',
    `goals` TEXT COMMENT '目标',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_status` (`status`),
    INDEX `idx_dates` (`start_date`, `end_date`),
    INDEX `idx_owner_id` (`owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='迭代表';

-- ==========================================
-- 3. 需求管理
-- ==========================================

-- 需求表
CREATE TABLE IF NOT EXISTS `requirements` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `req_number` VARCHAR(50) NOT NULL UNIQUE COMMENT '需求编号',
    `title` VARCHAR(500) NOT NULL COMMENT '标题',
    `description` TEXT COMMENT '描述',
    `type` VARCHAR(30) NOT NULL COMMENT '类型: feature/hotfix/small_feature',
    `priority` VARCHAR(10) DEFAULT 'P2' COMMENT '优先级',
    `workflow_type` VARCHAR(20) DEFAULT 'standard_track' COMMENT '流程类型: fast_track-快速通道, standard_track-标准通道',
    `status` VARCHAR(50) DEFAULT 'draft' COMMENT '状态',
    `sub_status` VARCHAR(50) COMMENT '子状态: 用于详细状态描述，如ui_designing, outline_designing等',
    `iteration_id` BIGINT COMMENT '迭代ID',
    `creator_id` BIGINT NOT NULL COMMENT '创建人ID',
    `architect_id` BIGINT COMMENT '架构师ID',
    `product_manager_id` BIGINT COMMENT '产品经理ID',
    `dev_leader_id` BIGINT COMMENT '开发负责人ID',
    `tester_id` BIGINT COMMENT '测试负责人ID',
    `estimated_workload` DECIMAL(5,2) COMMENT '预估工作量（人天）',
    `actual_workload` DECIMAL(5,2) COMMENT '实际工作量',
    `prd_url` VARCHAR(500) COMMENT 'PRD文档链接',
    `acceptance_criteria` TEXT COMMENT '验收标准',
    `business_value` VARCHAR(20) COMMENT '业务价值',
    `technical_complexity` VARCHAR(20) COMMENT '技术复杂度',
    `tags` JSON COMMENT '标签',
    `parent_id` BIGINT COMMENT '父需求ID',
    `auto_transition_enabled` TINYINT(1) DEFAULT 1 COMMENT '是否启用自动状态流转',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_req_number` (`req_number`),
    INDEX `idx_status` (`status`),
    INDEX `idx_workflow_type` (`workflow_type`),
    INDEX `idx_iteration_id` (`iteration_id`),
    INDEX `idx_type` (`type`),
    INDEX `idx_creator_id` (`creator_id`),
    INDEX `idx_architect_id` (`architect_id`),
    INDEX `idx_product_manager_id` (`product_manager_id`),
    FULLTEXT INDEX `ft_title_description` (`title`, `description`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='需求表';

-- 需求状态流转历史
CREATE TABLE IF NOT EXISTS `requirement_status_history` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `requirement_id` BIGINT NOT NULL COMMENT '需求ID',
    `from_status` VARCHAR(50) COMMENT '原状态',
    `to_status` VARCHAR(50) COMMENT '新状态',
    `operator_id` BIGINT COMMENT '操作人ID',
    `comment` TEXT COMMENT '备注',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_requirement_id` (`requirement_id`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='需求状态流转历史';

-- 需求附件
CREATE TABLE IF NOT EXISTS `requirement_attachments` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `requirement_id` BIGINT NOT NULL COMMENT '需求ID',
    `file_name` VARCHAR(200) COMMENT '文件名',
    `file_url` VARCHAR(500) COMMENT '文件URL',
    `file_size` BIGINT COMMENT '文件大小（字节）',
    `file_type` VARCHAR(50) COMMENT '文件类型',
    `uploader_id` BIGINT COMMENT '上传人ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_requirement_id` (`requirement_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='需求附件表';

-- 需求评论
CREATE TABLE IF NOT EXISTS `requirement_comments` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `requirement_id` BIGINT NOT NULL COMMENT '需求ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `content` TEXT NOT NULL COMMENT '内容',
    `parent_comment_id` BIGINT COMMENT '父评论ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_requirement_id` (`requirement_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='需求评论表';

-- 需求关注者
CREATE TABLE IF NOT EXISTS `requirement_followers` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `requirement_id` BIGINT NOT NULL COMMENT '需求ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY `uk_req_user` (`requirement_id`, `user_id`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='需求关注者表';

-- ==========================================
-- 4. 评审管理
-- ==========================================

-- 评审表
CREATE TABLE IF NOT EXISTS `reviews` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `review_number` VARCHAR(50) NOT NULL UNIQUE COMMENT '评审编号',
    `review_type` VARCHAR(30) NOT NULL COMMENT '评审类型',
    `review_name` VARCHAR(200) NOT NULL COMMENT '评审名称',
    `related_type` VARCHAR(30) COMMENT '关联类型',
    `related_id` BIGINT NOT NULL COMMENT '关联ID',
    `status` VARCHAR(30) DEFAULT 'pending' COMMENT '状态',
    `initiator_id` BIGINT COMMENT '发起人ID',
    `scheduled_date` DATETIME COMMENT '计划时间',
    `actual_start_time` DATETIME COMMENT '实际开始时间',
    `actual_end_time` DATETIME COMMENT '实际结束时间',
    `meeting_room` VARCHAR(100) COMMENT '会议室',
    `meeting_url` VARCHAR(500) COMMENT '会议链接',
    `feishu_event_id` VARCHAR(100) COMMENT '飞书事件ID',
    `review_materials` JSON COMMENT '评审材料',
    `conclusion` TEXT COMMENT '结论',
    `decision` VARCHAR(30) COMMENT '决策',
    `next_steps` TEXT COMMENT '后续步骤',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_review_type` (`review_type`),
    INDEX `idx_status` (`status`),
    INDEX `idx_related` (`related_type`, `related_id`),
    INDEX `idx_scheduled_date` (`scheduled_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评审表';

-- 评审参与者
CREATE TABLE IF NOT EXISTS `review_participants` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `review_id` BIGINT NOT NULL COMMENT '评审ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role` VARCHAR(30) NOT NULL COMMENT '角色',
    `is_required` TINYINT(1) DEFAULT 1 COMMENT '是否必须参加',
    `attendance_status` VARCHAR(20) COMMENT '参会状态',
    `vote` VARCHAR(30) COMMENT '投票',
    `comment` TEXT COMMENT '意见',
    `reviewed_at` DATETIME COMMENT '评审时间',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_review_id` (`review_id`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评审参与者表';

-- 评审意见
CREATE TABLE IF NOT EXISTS `review_comments` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `review_id` BIGINT NOT NULL COMMENT '评审ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `comment_type` VARCHAR(30) COMMENT '意见类型',
    `severity` VARCHAR(20) COMMENT '严重程度',
    `content` TEXT NOT NULL COMMENT '内容',
    `status` VARCHAR(20) DEFAULT 'open' COMMENT '状态',
    `resolved_by` BIGINT COMMENT '解决人ID',
    `resolved_at` DATETIME COMMENT '解决时间',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_review_id` (`review_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评审意见表';

-- ==========================================
-- 5. 设计管理
-- ==========================================

-- UI设计表
CREATE TABLE IF NOT EXISTS `ui_designs` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `requirement_id` BIGINT NOT NULL COMMENT '需求ID',
    `design_number` VARCHAR(50) NOT NULL UNIQUE COMMENT '设计编号',
    `designer_id` BIGINT COMMENT '设计师ID',
    `design_tool` VARCHAR(50) COMMENT '设计工具',
    `design_url` VARCHAR(500) COMMENT '设计稿链接',
    `prototype_url` VARCHAR(500) COMMENT '原型链接',
    `version` VARCHAR(20) DEFAULT '1.0' COMMENT '版本',
    `status` VARCHAR(30) DEFAULT 'designing' COMMENT '状态',
    `review_id` BIGINT COMMENT '评审ID',
    `delivered_at` DATETIME COMMENT '交付时间',
    `description` TEXT COMMENT '描述',
    `design_specs` JSON COMMENT '设计规范',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_requirement_id` (`requirement_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_designer_id` (`designer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='UI设计表';

-- 技术设计表
CREATE TABLE IF NOT EXISTS `technical_designs` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `requirement_id` BIGINT NOT NULL COMMENT '需求ID',
    `design_number` VARCHAR(50) NOT NULL UNIQUE COMMENT '设计编号',
    `design_type` VARCHAR(30) NOT NULL COMMENT '设计类型',
    `designer_id` BIGINT COMMENT '设计师ID',
    `document_url` VARCHAR(500) COMMENT '文档链接',
    `version` VARCHAR(20) DEFAULT '1.0' COMMENT '版本',
    `status` VARCHAR(30) DEFAULT 'designing' COMMENT '状态',
    `review_id` BIGINT COMMENT '评审ID',
    `approved_at` DATETIME COMMENT '批准时间',
    `description` TEXT COMMENT '描述',
    `architecture_diagram_url` VARCHAR(500) COMMENT '架构图',
    `database_design_url` VARCHAR(500) COMMENT '数据库设计',
    `api_design_url` VARCHAR(500) COMMENT 'API设计',
    `tech_stack` JSON COMMENT '技术栈',
    `risks` TEXT COMMENT '风险',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_requirement_id` (`requirement_id`),
    INDEX `idx_design_type` (`design_type`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='技术设计表';

-- ==========================================
-- 5.1 迭代工作任务流管理
-- ==========================================

-- 工作任务表
CREATE TABLE IF NOT EXISTS `work_tasks` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `task_number` VARCHAR(50) NOT NULL UNIQUE COMMENT '任务编号',
    `iteration_id` BIGINT NOT NULL COMMENT '迭代ID',
    `task_type` VARCHAR(50) NOT NULL COMMENT '任务类型: interaction_review-交互评审, ui_review-UI评审, outline_design_review-概要设计评审, detailed_tech_review-详细技术评审, test_analysis_review-测试分析评审, development_task-开发任务, integration_task-联调任务, test_submission_task-提测任务, testing_task-测试任务, release_review_task-发布评审任务, release_task-发布任务',
    `title` VARCHAR(500) NOT NULL COMMENT '任务标题',
    `description` TEXT COMMENT '任务描述',
    `status` VARCHAR(30) DEFAULT 'pending' COMMENT '状态: pending-待分配, assigned-已分配, in_progress-进行中, blocked-阻塞中, completed-已完成, cancelled-已取消',
    `assignee_id` BIGINT COMMENT '执行人ID',
    `planned_start_time` DATETIME COMMENT '计划开始时间',
    `planned_end_time` DATETIME COMMENT '计划结束时间',
    `actual_start_time` DATETIME COMMENT '实际开始时间',
    `actual_end_time` DATETIME COMMENT '实际结束时间',
    `estimated_duration` INT COMMENT '预估时长（小时）',
    `priority` VARCHAR(10) DEFAULT 'P2' COMMENT '优先级',
    `related_requirement_id` BIGINT COMMENT '关联的需求ID（可选）',
    `related_review_id` BIGINT COMMENT '关联的评审ID（可选）',
    `notification_sent` TINYINT(1) DEFAULT 0 COMMENT '是否已发送通知',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_task_number` (`task_number`),
    INDEX `idx_iteration_id` (`iteration_id`),
    INDEX `idx_task_type` (`task_type`),
    INDEX `idx_status` (`status`),
    INDEX `idx_assignee_id` (`assignee_id`),
    INDEX `idx_planned_start_time` (`planned_start_time`),
    INDEX `idx_planned_end_time` (`planned_end_time`),
    INDEX `idx_related_requirement_id` (`related_requirement_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作任务表';

-- 任务依赖关系表
CREATE TABLE IF NOT EXISTS `work_task_dependencies` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `task_id` BIGINT NOT NULL COMMENT '任务ID',
    `depends_on_task_id` BIGINT NOT NULL COMMENT '依赖的任务ID',
    `dependency_type` VARCHAR(20) DEFAULT 'finish_to_start' COMMENT '依赖类型: finish_to_start-完成到开始, start_to_start-开始到开始',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY `uk_task_dependency` (`task_id`, `depends_on_task_id`),
    INDEX `idx_task_id` (`task_id`),
    INDEX `idx_depends_on_task_id` (`depends_on_task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务依赖关系表';

-- 子任务表
CREATE TABLE IF NOT EXISTS `work_subtasks` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `subtask_number` VARCHAR(50) NOT NULL UNIQUE COMMENT '子任务编号',
    `work_task_id` BIGINT NOT NULL COMMENT '工作任务ID',
    `title` VARCHAR(500) NOT NULL COMMENT '子任务标题',
    `description` TEXT COMMENT '子任务描述',
    `status` VARCHAR(30) DEFAULT 'pending' COMMENT '状态: pending-待分配, assigned-已分配, in_progress-进行中, completed-已完成, cancelled-已取消',
    `assignee_id` BIGINT COMMENT '执行人ID',
    `planned_start_time` DATETIME COMMENT '计划开始时间',
    `planned_end_time` DATETIME COMMENT '计划结束时间',
    `actual_start_time` DATETIME COMMENT '实际开始时间',
    `actual_end_time` DATETIME COMMENT '实际结束时间',
    `estimated_duration` INT COMMENT '预估时长（小时）',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_subtask_number` (`subtask_number`),
    INDEX `idx_work_task_id` (`work_task_id`),
    INDEX `idx_assignee_id` (`assignee_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='子任务表';

-- 任务通知记录表
CREATE TABLE IF NOT EXISTS `work_task_notifications` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `work_task_id` BIGINT NOT NULL COMMENT '工作任务ID',
    `notification_type` VARCHAR(30) NOT NULL COMMENT '通知类型: reminder-提醒, start-开始, overdue-逾期',
    `notification_time` DATETIME NOT NULL COMMENT '通知时间',
    `recipient_id` BIGINT NOT NULL COMMENT '接收人ID',
    `sent` TINYINT(1) DEFAULT 0 COMMENT '是否已发送',
    `sent_at` DATETIME COMMENT '发送时间',
    `message` TEXT COMMENT '通知消息',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_work_task_id` (`work_task_id`),
    INDEX `idx_recipient_id` (`recipient_id`),
    INDEX `idx_notification_time` (`notification_time`),
    INDEX `idx_sent` (`sent`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务通知记录表';

-- ==========================================
-- 5.2 研发子任务管理
-- ==========================================

-- 研发子任务表
CREATE TABLE IF NOT EXISTS `development_tasks` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `task_number` VARCHAR(50) NOT NULL UNIQUE COMMENT '任务编号',
    `requirement_id` BIGINT NOT NULL COMMENT '需求ID',
    `title` VARCHAR(500) NOT NULL COMMENT '标题',
    `description` TEXT COMMENT '描述',
    `status` VARCHAR(30) DEFAULT 'pending' COMMENT '状态: pending-待分配, assigned-已分配, in_progress-进行中, testing-测试中, completed-已完成, closed-已关闭',
    `priority` VARCHAR(10) DEFAULT 'P2' COMMENT '优先级',
    `architect_id` BIGINT NOT NULL COMMENT '架构师ID（创建人）',
    `assignee_id` BIGINT COMMENT '分配给研发经理或研发人员ID',
    `assignee_type` VARCHAR(20) COMMENT '分配类型: dev_leader-研发经理, developer-研发人员',
    `estimated_workload` DECIMAL(5,2) COMMENT '预估工作量（人天）',
    `actual_workload` DECIMAL(5,2) COMMENT '实际工作量',
    `technical_design_url` VARCHAR(500) COMMENT '技术设计文档链接',
    `code_branch_id` BIGINT COMMENT '关联代码分支ID',
    `review_id` BIGINT COMMENT '关联技术评审ID',
    `start_date` DATE COMMENT '开始日期',
    `end_date` DATE COMMENT '结束日期',
    `completed_at` DATETIME COMMENT '完成时间',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_task_number` (`task_number`),
    INDEX `idx_requirement_id` (`requirement_id`),
    INDEX `idx_architect_id` (`architect_id`),
    INDEX `idx_assignee_id` (`assignee_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_review_id` (`review_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='研发子任务表';

-- ==========================================
-- 6. 测试管理
-- ==========================================

-- 测试计划表
CREATE TABLE IF NOT EXISTS `test_plans` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `requirement_id` BIGINT NOT NULL COMMENT '需求ID',
    `test_number` VARCHAR(50) NOT NULL UNIQUE COMMENT '测试编号',
    `test_analyst_id` BIGINT COMMENT '测试分析人ID',
    `test_executor_id` BIGINT COMMENT '测试执行人ID',
    `analysis_doc_url` VARCHAR(500) COMMENT '分析文档链接',
    `test_type` VARCHAR(30) COMMENT '测试类型',
    `test_environment` VARCHAR(50) COMMENT '测试环境',
    `status` VARCHAR(30) DEFAULT 'analyzing' COMMENT '状态',
    `review_id` BIGINT COMMENT '评审ID',
    `test_cases_count` INT DEFAULT 0 COMMENT '用例数',
    `passed_count` INT DEFAULT 0 COMMENT '通过数',
    `failed_count` INT DEFAULT 0 COMMENT '失败数',
    `blocked_count` INT DEFAULT 0 COMMENT '阻塞数',
    `coverage_rate` DECIMAL(5,2) COMMENT '覆盖率',
    `start_date` DATE COMMENT '开始日期',
    `end_date` DATE COMMENT '结束日期',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_requirement_id` (`requirement_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测试计划表';

-- 测试用例表
CREATE TABLE IF NOT EXISTS `test_cases` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `test_plan_id` BIGINT NOT NULL COMMENT '测试计划ID',
    `case_number` VARCHAR(50) NOT NULL UNIQUE COMMENT '用例编号',
    `case_name` VARCHAR(200) NOT NULL COMMENT '用例名称',
    `case_type` VARCHAR(30) COMMENT '用例类型',
    `priority` VARCHAR(10) COMMENT '优先级',
    `preconditions` TEXT COMMENT '前置条件',
    `test_steps` TEXT COMMENT '测试步骤',
    `expected_result` TEXT COMMENT '预期结果',
    `status` VARCHAR(30) DEFAULT 'draft' COMMENT '状态',
    `executor_id` BIGINT COMMENT '执行人ID',
    `execution_result` TEXT COMMENT '执行结果',
    `executed_at` DATETIME COMMENT '执行时间',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_test_plan_id` (`test_plan_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测试用例表';

-- Bug表
CREATE TABLE IF NOT EXISTS `bugs` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `bug_number` VARCHAR(50) NOT NULL UNIQUE COMMENT 'Bug编号',
    `requirement_id` BIGINT COMMENT '需求ID',
    `test_case_id` BIGINT COMMENT '测试用例ID',
    `title` VARCHAR(500) NOT NULL COMMENT '标题',
    `description` TEXT COMMENT '描述',
    `severity` VARCHAR(20) NOT NULL COMMENT '严重程度',
    `priority` VARCHAR(10) DEFAULT 'P2' COMMENT '优先级',
    `status` VARCHAR(30) DEFAULT 'open' COMMENT '状态',
    `bug_type` VARCHAR(30) COMMENT 'Bug类型',
    `environment` VARCHAR(50) COMMENT '环境',
    `steps_to_reproduce` TEXT COMMENT '复现步骤',
    `reporter_id` BIGINT COMMENT '报告人ID',
    `assignee_id` BIGINT COMMENT '处理人ID',
    `resolver_id` BIGINT COMMENT '解决人ID',
    `root_cause` TEXT COMMENT '根因',
    `resolution` VARCHAR(50) COMMENT '解决方案',
    `found_in_version` VARCHAR(50) COMMENT '发现版本',
    `fixed_in_version` VARCHAR(50) COMMENT '修复版本',
    `reported_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报告时间',
    `assigned_at` DATETIME COMMENT '指派时间',
    `resolved_at` DATETIME COMMENT '解决时间',
    `closed_at` DATETIME COMMENT '关闭时间',
    INDEX `idx_bug_number` (`bug_number`),
    INDEX `idx_requirement_id` (`requirement_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_severity` (`severity`),
    INDEX `idx_assignee_id` (`assignee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Bug表';

-- ==========================================
-- 7. 代码分支管理
-- ==========================================

-- 代码分支表
CREATE TABLE IF NOT EXISTS `code_branches` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `branch_name` VARCHAR(200) NOT NULL COMMENT '分支名称',
    `branch_type` VARCHAR(30) NOT NULL COMMENT '分支类型',
    `requirement_id` BIGINT COMMENT '需求ID',
    `repository_name` VARCHAR(200) COMMENT '仓库名称',
    `repository_url` VARCHAR(500) COMMENT '仓库URL',
    `base_branch` VARCHAR(200) COMMENT '基础分支',
    `status` VARCHAR(30) DEFAULT 'active' COMMENT '状态',
    `created_by` BIGINT COMMENT '创建人ID',
    `commit_count` INT DEFAULT 0 COMMENT '提交数',
    `last_commit_hash` VARCHAR(100) COMMENT '最后提交hash',
    `last_commit_time` DATETIME COMMENT '最后提交时间',
    `merged_by` BIGINT COMMENT '合并人ID',
    `merged_at` DATETIME COMMENT '合并时间',
    `deleted_at` DATETIME COMMENT '删除时间',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_branch_name` (`branch_name`),
    INDEX `idx_requirement_id` (`requirement_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代码分支表';

-- 合并请求表
CREATE TABLE IF NOT EXISTS `merge_requests` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `mr_number` VARCHAR(50) NOT NULL UNIQUE COMMENT 'MR编号',
    `branch_id` BIGINT COMMENT '分支ID',
    `source_branch` VARCHAR(200) NOT NULL COMMENT '源分支',
    `target_branch` VARCHAR(200) NOT NULL COMMENT '目标分支',
    `title` VARCHAR(500) NOT NULL COMMENT '标题',
    `description` TEXT COMMENT '描述',
    `status` VARCHAR(30) DEFAULT 'open' COMMENT '状态',
    `author_id` BIGINT COMMENT '作者ID',
    `reviewer_ids` JSON COMMENT '评审人ID数组',
    `approver_ids` JSON COMMENT '批准人ID数组',
    `required_approvals` INT DEFAULT 2 COMMENT '需要批准数',
    `has_conflicts` TINYINT(1) DEFAULT 0 COMMENT '是否有冲突',
    `changes_count` INT COMMENT '变更文件数',
    `additions_count` INT COMMENT '新增行数',
    `deletions_count` INT COMMENT '删除行数',
    `gitlab_mr_id` VARCHAR(50) COMMENT 'GitLab MR ID',
    `merged_by` BIGINT COMMENT '合并人ID',
    `merged_at` DATETIME COMMENT '合并时间',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_branch_id` (`branch_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_author_id` (`author_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合并请求表';

-- 代码审查意见
CREATE TABLE IF NOT EXISTS `code_review_comments` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `merge_request_id` BIGINT NOT NULL COMMENT 'MR ID',
    `reviewer_id` BIGINT NOT NULL COMMENT '评审人ID',
    `comment_type` VARCHAR(30) COMMENT '意见类型',
    `file_path` VARCHAR(500) COMMENT '文件路径',
    `line_number` INT COMMENT '行号',
    `content` TEXT NOT NULL COMMENT '内容',
    `is_resolved` TINYINT(1) DEFAULT 0 COMMENT '是否已解决',
    `resolved_by` BIGINT COMMENT '解决人ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_merge_request_id` (`merge_request_id`),
    INDEX `idx_reviewer_id` (`reviewer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代码审查意见表';

-- ==========================================
-- 8. 发布管理
-- ==========================================

-- 发布计划表
CREATE TABLE IF NOT EXISTS `release_plans` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `release_number` VARCHAR(50) NOT NULL UNIQUE COMMENT '发布编号',
    `iteration_id` BIGINT COMMENT '迭代ID',
    `release_name` VARCHAR(200) NOT NULL COMMENT '发布名称',
    `release_type` VARCHAR(20) NOT NULL COMMENT '发布类型',
    `planned_date` DATE NOT NULL COMMENT '计划日期',
    `actual_date` DATE COMMENT '实际日期',
    `release_window_start` DATETIME COMMENT '发布窗口开始',
    `release_window_end` DATETIME COMMENT '发布窗口结束',
    `status` VARCHAR(30) DEFAULT 'planning' COMMENT '状态',
    `release_manager_id` BIGINT COMMENT '发布经理ID',
    `review_id` BIGINT COMMENT '评审ID',
    `environment` VARCHAR(50) DEFAULT 'production' COMMENT '环境',
    `release_notes` TEXT COMMENT '发布说明',
    `rollback_plan` TEXT COMMENT '回滚方案',
    `risk_assessment` TEXT COMMENT '风险评估',
    `version` VARCHAR(50) COMMENT '版本号',
    `build_number` VARCHAR(50) COMMENT '构建号',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_iteration_id` (`iteration_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_planned_date` (`planned_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发布计划表';

-- 发布清单项
CREATE TABLE IF NOT EXISTS `release_items` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `release_plan_id` BIGINT NOT NULL COMMENT '发布计划ID',
    `requirement_id` BIGINT COMMENT '需求ID',
    `branch_id` BIGINT COMMENT '分支ID',
    `merge_request_id` BIGINT COMMENT 'MR ID',
    `item_type` VARCHAR(30) COMMENT '项目类型',
    `item_status` VARCHAR(30) DEFAULT 'pending' COMMENT '项目状态',
    `deployment_order` INT COMMENT '部署顺序',
    `notes` TEXT COMMENT '备注',
    `added_by` BIGINT COMMENT '添加人ID',
    `added_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
    INDEX `idx_release_plan_id` (`release_plan_id`),
    INDEX `idx_requirement_id` (`requirement_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发布清单项表';

-- 发布检查清单
CREATE TABLE IF NOT EXISTS `release_checklist` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `release_plan_id` BIGINT NOT NULL COMMENT '发布计划ID',
    `checklist_category` VARCHAR(50) COMMENT '检查类别',
    `check_item` VARCHAR(500) NOT NULL COMMENT '检查项',
    `is_required` TINYINT(1) DEFAULT 1 COMMENT '是否必须',
    `is_checked` TINYINT(1) DEFAULT 0 COMMENT '是否已检查',
    `checked_by` BIGINT COMMENT '检查人ID',
    `checked_at` DATETIME COMMENT '检查时间',
    `comment` TEXT COMMENT '备注',
    `display_order` INT COMMENT '显示顺序',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_release_plan_id` (`release_plan_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发布检查清单表';

-- 发布日志
CREATE TABLE IF NOT EXISTS `release_logs` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `release_plan_id` BIGINT NOT NULL COMMENT '发布计划ID',
    `log_type` VARCHAR(30) COMMENT '日志类型',
    `operation` VARCHAR(100) COMMENT '操作',
    `message` TEXT COMMENT '消息',
    `operator_id` BIGINT COMMENT '操作人ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_release_plan_id` (`release_plan_id`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发布日志表';

-- ==========================================
-- 9. 复盘管理
-- ==========================================

-- 复盘表
CREATE TABLE IF NOT EXISTS `retrospectives` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `retrospective_number` VARCHAR(50) NOT NULL UNIQUE COMMENT '复盘编号',
    `iteration_id` BIGINT NOT NULL COMMENT '迭代ID',
    `meeting_date` DATETIME NOT NULL COMMENT '会议时间',
    `facilitator_id` BIGINT COMMENT '主持人ID',
    `status` VARCHAR(30) DEFAULT 'scheduled' COMMENT '状态',
    `meeting_url` VARCHAR(500) COMMENT '会议链接',
    `summary` TEXT COMMENT '总结',
    `metrics_data` JSON COMMENT '度量数据',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_iteration_id` (`iteration_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='复盘表';

-- 复盘参与者
CREATE TABLE IF NOT EXISTS `retrospective_participants` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `retrospective_id` BIGINT NOT NULL COMMENT '复盘ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `attended` TINYINT(1) DEFAULT 0 COMMENT '是否参加',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY `uk_retro_user` (`retrospective_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='复盘参与者表';

-- 复盘项
CREATE TABLE IF NOT EXISTS `retrospective_items` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `retrospective_id` BIGINT NOT NULL COMMENT '复盘ID',
    `item_type` VARCHAR(30) NOT NULL COMMENT '项目类型',
    `category` VARCHAR(50) COMMENT '类别',
    `content` TEXT NOT NULL COMMENT '内容',
    `submitter_id` BIGINT COMMENT '提交人ID',
    `owner_id` BIGINT COMMENT '负责人ID',
    `priority` VARCHAR(10) COMMENT '优先级',
    `status` VARCHAR(30) COMMENT '状态',
    `due_date` DATE COMMENT '截止日期',
    `completed_at` DATETIME COMMENT '完成时间',
    `votes_count` INT DEFAULT 0 COMMENT '投票数',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_retrospective_id` (`retrospective_id`),
    INDEX `idx_item_type` (`item_type`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='复盘项表';

-- 复盘投票
CREATE TABLE IF NOT EXISTS `retrospective_votes` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `retrospective_item_id` BIGINT NOT NULL COMMENT '复盘项ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY `uk_item_user` (`retrospective_item_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='复盘投票表';

-- ==========================================
-- 10. 通知管理
-- ==========================================

-- 通知模板表
CREATE TABLE IF NOT EXISTS `notification_templates` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `template_code` VARCHAR(50) NOT NULL UNIQUE COMMENT '模板编码',
    `template_name` VARCHAR(200) NOT NULL COMMENT '模板名称',
    `channel` VARCHAR(30) COMMENT '渠道',
    `message_type` VARCHAR(30) COMMENT '消息类型',
    `title_template` TEXT COMMENT '标题模板',
    `content_template` TEXT COMMENT '内容模板',
    `card_config` JSON COMMENT '卡片配置',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_template_code` (`template_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知模板表';

-- 通知规则表
CREATE TABLE IF NOT EXISTS `notification_rules` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `rule_name` VARCHAR(200) NOT NULL COMMENT '规则名称',
    `event_type` VARCHAR(100) NOT NULL COMMENT '事件类型',
    `template_code` VARCHAR(50) COMMENT '模板编码',
    `recipient_rule` JSON COMMENT '接收人规则',
    `conditions` JSON COMMENT '条件',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `priority` INT DEFAULT 0 COMMENT '优先级',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_event_type` (`event_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知规则表';

-- 通知记录表
CREATE TABLE IF NOT EXISTS `notification_logs` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `notification_rule_id` BIGINT COMMENT '规则ID',
    `event_type` VARCHAR(100) COMMENT '事件类型',
    `related_type` VARCHAR(50) COMMENT '关联类型',
    `related_id` BIGINT COMMENT '关联ID',
    `recipient_id` BIGINT COMMENT '接收人ID',
    `channel` VARCHAR(30) COMMENT '渠道',
    `title` VARCHAR(500) COMMENT '标题',
    `content` TEXT COMMENT '内容',
    `status` VARCHAR(30) DEFAULT 'pending' COMMENT '状态',
    `sent_at` DATETIME COMMENT '发送时间',
    `error_message` TEXT COMMENT '错误消息',
    `retry_count` INT DEFAULT 0 COMMENT '重试次数',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_recipient_id` (`recipient_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_related` (`related_type`, `related_id`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知记录表';

-- 用户通知偏好设置
CREATE TABLE IF NOT EXISTS `user_notification_preferences` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `event_type` VARCHAR(100) COMMENT '事件类型',
    `channel` VARCHAR(30) COMMENT '渠道',
    `is_enabled` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `quiet_hours_start` TIME COMMENT '免打扰开始',
    `quiet_hours_end` TIME COMMENT '免打扰结束',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_user_event_channel` (`user_id`, `event_type`, `channel`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户通知偏好表';

-- ==========================================
-- 11. 系统配置与日志
-- ==========================================

-- 系统配置表
CREATE TABLE IF NOT EXISTS `system_configs` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `config_key` VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    `config_value` TEXT COMMENT '配置值',
    `config_type` VARCHAR(30) COMMENT '配置类型',
    `description` TEXT COMMENT '描述',
    `is_sensitive` TINYINT(1) DEFAULT 0 COMMENT '是否敏感',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 审计日志
CREATE TABLE IF NOT EXISTS `audit_logs` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT COMMENT '用户ID',
    `action` VARCHAR(100) NOT NULL COMMENT '操作',
    `resource_type` VARCHAR(50) COMMENT '资源类型',
    `resource_id` BIGINT COMMENT '资源ID',
    `old_value` JSON COMMENT '旧值',
    `new_value` JSON COMMENT '新值',
    `ip_address` VARCHAR(50) COMMENT 'IP地址',
    `user_agent` TEXT COMMENT '用户代理',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_resource` (`resource_type`, `resource_id`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审计日志表';

-- ==========================================
-- 12. 初始化数据
-- ==========================================

-- 插入默认角色
INSERT INTO `roles` (`role_name`, `role_code`, `description`) VALUES
('系统管理员', 'ADMIN', '系统管理员，拥有所有权限'),
('产品经理', 'PM', '产品经理，负责需求管理和评审'),
('项目经理', 'PROJECT_MANAGER', '项目经理，负责项目整体管理'),
('开发工程师', 'DEVELOPER', '开发工程师，负责代码开发'),
('测试工程师', 'TESTER', '测试工程师，负责测试'),
('UI设计师', 'DESIGNER', 'UI设计师，负责UI设计'),
('架构师', 'ARCHITECT', '架构师，负责技术架构设计'),
('发布经理', 'RELEASE_MANAGER', '发布经理，负责发布管理');

-- 插入系统配置
INSERT INTO `system_configs` (`config_key`, `config_value`, `config_type`, `description`) VALUES
('iteration.duration.weeks', '2', 'number', '迭代周期（周）'),
('release.week1.types', '["hotfix","small_feature"]', 'json', '第一周允许发布的类型'),
('release.week2.types', '["feature","hotfix","small_feature"]', 'json', '第二周允许发布的类型'),
('review.required.approvals', '2', 'number', '评审需要的批准数'),
('mr.required.approvals', '2', 'number', 'MR需要的批准数'),
('feishu.app.id', '', 'string', '飞书应用ID'),
('feishu.app.secret', '', 'string', '飞书应用密钥'),
('feishu.webhook.url', '', 'string', '飞书机器人Webhook地址');

-- ==========================================
-- 13. 视图（用于统计和查询）
-- ==========================================

-- 迭代需求统计视图
CREATE OR REPLACE VIEW `v_iteration_requirement_stats` AS
SELECT
    i.id as iteration_id,
    i.iteration_number,
    i.iteration_name,
    COUNT(r.id) as total_requirements,
    COUNT(CASE WHEN r.type = 'feature' THEN 1 END) as feature_count,
    COUNT(CASE WHEN r.type = 'hotfix' THEN 1 END) as hotfix_count,
    COUNT(CASE WHEN r.type = 'small_feature' THEN 1 END) as small_feature_count,
    COUNT(CASE WHEN r.status = 'released' THEN 1 END) as released_count,
    SUM(r.estimated_workload) as total_estimated_workload,
    SUM(r.actual_workload) as total_actual_workload
FROM iterations i
LEFT JOIN requirements r ON i.id = r.iteration_id
GROUP BY i.id, i.iteration_number, i.iteration_name;

-- 发布计划统计视图
CREATE OR REPLACE VIEW `v_release_plan_stats` AS
SELECT
    rp.id as release_plan_id,
    rp.release_number,
    rp.release_name,
    rp.release_type,
    COUNT(ri.id) as total_items,
    COUNT(CASE WHEN ri.item_status = 'released' THEN 1 END) as released_items,
    COUNT(CASE WHEN ri.item_type = 'feature' THEN 1 END) as feature_count,
    COUNT(CASE WHEN ri.item_type = 'hotfix' THEN 1 END) as hotfix_count
FROM release_plans rp
LEFT JOIN release_items ri ON rp.id = ri.release_plan_id
GROUP BY rp.id, rp.release_number, rp.release_name, rp.release_type;

-- Bug统计视图
CREATE OR REPLACE VIEW `v_bug_stats` AS
SELECT
    r.id as requirement_id,
    r.req_number,
    r.title as requirement_title,
    COUNT(b.id) as total_bugs,
    COUNT(CASE WHEN b.severity = 'critical' THEN 1 END) as critical_bugs,
    COUNT(CASE WHEN b.severity = 'major' THEN 1 END) as major_bugs,
    COUNT(CASE WHEN b.status IN ('open', 'confirmed', 'in_progress') THEN 1 END) as open_bugs,
    COUNT(CASE WHEN b.status = 'resolved' THEN 1 END) as resolved_bugs
FROM requirements r
LEFT JOIN bugs b ON r.id = b.requirement_id
GROUP BY r.id, r.req_number, r.title;

-- ==========================================
-- 完成
-- ==========================================

SET FOREIGN_KEY_CHECKS = 1;
