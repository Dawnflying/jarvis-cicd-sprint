-- ==========================================
-- AI消息通知表
-- ==========================================

CREATE TABLE IF NOT EXISTS `ai_messages` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `message_type` VARCHAR(50) NOT NULL COMMENT '消息类型: task_assigned-任务分配, task_completed-任务完成等',
    `title` VARCHAR(200) COMMENT '消息标题',
    `content` TEXT NOT NULL COMMENT '消息内容（支持Markdown）',
    `related_type` VARCHAR(50) COMMENT '关联类型: work_task, requirement等',
    `related_id` BIGINT COMMENT '关联ID',
    `link_url` VARCHAR(500) COMMENT '跳转链接',
    `is_read` TINYINT(1) DEFAULT 0 COMMENT '是否已读',
    `read_at` DATETIME COMMENT '阅读时间',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_is_read` (`is_read`),
    INDEX `idx_created_at` (`created_at`),
    INDEX `idx_related` (`related_type`, `related_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI消息通知表';

