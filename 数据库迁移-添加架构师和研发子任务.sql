-- 数据库迁移脚本：添加架构师字段和研发子任务表
-- 执行时间：2024-01-XX
-- 说明：根据业务需求，添加架构师字段到需求表，创建研发子任务表

-- 1. 添加 architect_id 字段到需求表
ALTER TABLE `requirements` 
ADD COLUMN `architect_id` BIGINT COMMENT '架构师ID' AFTER `creator_id`;

-- 2. 添加 architect_id 索引
ALTER TABLE `requirements` 
ADD INDEX `idx_architect_id` (`architect_id`);

-- 3. 创建研发子任务表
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

-- 4. 验证迁移结果
SELECT 
    COUNT(*) as total_requirements,
    COUNT(architect_id) as requirements_with_architect
FROM `requirements`;

SELECT 
    COUNT(*) as total_tasks,
    status,
    COUNT(*) as count
FROM `development_tasks`
GROUP BY status;

