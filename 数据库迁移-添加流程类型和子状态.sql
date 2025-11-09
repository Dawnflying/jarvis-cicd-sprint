-- 数据库迁移脚本：添加流程类型和子状态字段
-- 执行时间：2024-01-XX
-- 说明：根据产品优化方案，添加流程类型（快速通道/标准通道）和子状态支持

-- 1. 添加 workflow_type 字段
ALTER TABLE `requirements` 
ADD COLUMN `workflow_type` VARCHAR(20) DEFAULT 'standard_track' COMMENT '流程类型: fast_track-快速通道, standard_track-标准通道' AFTER `priority`;

-- 2. 添加 sub_status 字段
ALTER TABLE `requirements` 
ADD COLUMN `sub_status` VARCHAR(50) COMMENT '子状态: 用于详细状态描述，如ui_designing, outline_designing等' AFTER `status`;

-- 3. 添加 auto_transition_enabled 字段
ALTER TABLE `requirements` 
ADD COLUMN `auto_transition_enabled` TINYINT(1) DEFAULT 1 COMMENT '是否启用自动状态流转' AFTER `parent_id`;

-- 4. 添加 workflow_type 索引
ALTER TABLE `requirements` 
ADD INDEX `idx_workflow_type` (`workflow_type`);

-- 5. 根据现有数据自动设置流程类型
-- 热修复、小功能、P0优先级的需求设置为快速通道
UPDATE `requirements` 
SET `workflow_type` = 'fast_track' 
WHERE (`type` = 'hotfix' OR `type` = 'small_feature' OR `priority` = 'P0')
AND `workflow_type` IS NULL;

-- 6. 将旧状态映射到新状态（如果需要）
-- 注意：这个迁移需要根据实际情况调整
-- 示例：将 ui_designing 状态迁移到 designing + sub_status = 'ui_designing'
UPDATE `requirements` 
SET `status` = 'designing', `sub_status` = 'ui_designing' 
WHERE `status` = 'ui_designing';

UPDATE `requirements` 
SET `status` = 'designing', `sub_status` = 'outline_designing' 
WHERE `status` = 'outline_designing';

UPDATE `requirements` 
SET `status` = 'designing', `sub_status` = 'tech_designing' 
WHERE `status` = 'tech_designing';

UPDATE `requirements` 
SET `status` = 'design_reviewing' 
WHERE `status` IN ('ui_design_reviewing', 'outline_design_reviewing', 'tech_design_reviewing');

UPDATE `requirements` 
SET `status` = 'design_approved' 
WHERE `status` IN ('ui_design_approved', 'outline_design_approved', 'tech_design_approved');

UPDATE `requirements` 
SET `status` = 'testing', `sub_status` = 'test_analyzing' 
WHERE `status` = 'test_analyzing';

UPDATE `requirements` 
SET `status` = 'reviewing' 
WHERE `status` = 'pending_review';

-- 7. 验证迁移结果
SELECT 
    `workflow_type`, 
    COUNT(*) as count 
FROM `requirements` 
GROUP BY `workflow_type`;

SELECT 
    `status`, 
    `sub_status`, 
    COUNT(*) as count 
FROM `requirements` 
GROUP BY `status`, `sub_status`;

