-- 修复 work_tasks 表的 planned_end_time 字段，允许为 NULL
ALTER TABLE `work_tasks`
MODIFY COLUMN `planned_end_time` DATETIME COMMENT '计划结束时间';

