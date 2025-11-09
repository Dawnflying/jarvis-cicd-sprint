-- ==========================================
-- 研发项目管理工具 - 测试数据
-- MySQL 8.0+
-- ==========================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ==========================================
-- 1. 用户数据
-- ==========================================

INSERT INTO `users` (`username`, `real_name`, `email`, `phone`, `department`, `role`, `status`) VALUES
('zhangsan', '张三', 'zhangsan@company.com', '13800138001', '产品部', '产品经理', 'active'),
('lisi', '李四', 'lisi@company.com', '13800138002', '产品部', '产品经理', 'active'),
('wangwu', '王五', 'wangwu@company.com', '13800138003', '研发部', '开发工程师', 'active'),
('zhaoliu', '赵六', 'zhaoliu@company.com', '13800138004', '研发部', '开发工程师', 'active'),
('sunqi', '孙七', 'sunqi@company.com', '13800138005', '研发部', '开发负责人', 'active'),
('zhouba', '周八', 'zhouba@company.com', '13800138006', '测试部', '测试工程师', 'active'),
('wujiu', '吴九', 'wujiu@company.com', '13800138007', '测试部', '测试负责人', 'active'),
('zhengshi', '郑十', 'zhengshi@company.com', '13800138008', '设计部', 'UI设计师', 'active'),
('wangshiyi', '王十一', 'wangshiyi@company.com', '13800138009', '研发部', '架构师', 'active'),
('linshier', '林十二', 'linshier@company.com', '13800138010', '运维部', '发布经理', 'active'),
('chenshisan', '陈十三', 'chenshisan@company.com', '13800138011', '产品部', '项目经理', 'active'),
('liushisi', '刘十四', 'liushisi@company.com', '13800138012', '研发部', '开发工程师', 'active'),
('yangshiwu', '杨十五', 'yangshiwu@company.com', '13800138013', '研发部', '开发工程师', 'active'),
('huangshiliu', '黄十六', 'huangshiliu@company.com', '13800138014', '测试部', '测试工程师', 'active'),
('admin', '系统管理员', 'admin@company.com', '13800138000', '管理部', '系统管理员', 'active');

-- ==========================================
-- 2. 用户角色关联
-- ==========================================

INSERT INTO `user_roles` (`user_id`, `role_id`) VALUES
(1, 2),  -- 张三 - 产品经理
(2, 2),  -- 李四 - 产品经理
(3, 4),  -- 王五 - 开发工程师
(4, 4),  -- 赵六 - 开发工程师
(5, 4),  -- 孙七 - 开发负责人（开发工程师角色）
(6, 5),  -- 周八 - 测试工程师
(7, 5),  -- 吴九 - 测试负责人（测试工程师角色）
(8, 6),  -- 郑十 - UI设计师
(9, 7),  -- 王十一 - 架构师
(10, 8), -- 林十二 - 发布经理
(11, 3), -- 陈十三 - 项目经理
(12, 4), -- 刘十四 - 开发工程师
(13, 4), -- 杨十五 - 开发工程师
(14, 5), -- 黄十六 - 测试工程师
(15, 1); -- admin - 系统管理员

-- ==========================================
-- 3. 迭代数据
-- ==========================================

INSERT INTO `iterations` (`iteration_number`, `iteration_name`, `start_date`, `end_date`, `week1_release_date`, `week2_release_date`, `status`, `owner_id`, `description`, `goals`) VALUES
('ITER-20250106-001', '2025年第一周迭代', '2025-01-06', '2025-01-17', '2025-01-10', '2025-01-17', 'active', 11, '2025年第一个双周迭代，主要完成核心功能开发', '完成用户认证模块、迭代管理模块、需求管理模块的基础功能'),
('ITER-20250120-001', '2025年第二周迭代', '2025-01-20', '2025-01-31', '2025-01-24', '2025-01-31', 'planning', 11, '第二个双周迭代，继续完善核心功能', '完成评审管理、发布管理模块，优化用户体验'),
('ITER-20241223-001', '2024年最后一周迭代', '2024-12-23', '2025-01-03', '2024-12-27', '2025-01-03', 'released', 11, '2024年最后一个迭代，已完成发布', '完成系统基础架构搭建，实现核心业务流程');

-- ==========================================
-- 4. 需求数据
-- ==========================================

INSERT INTO `requirements` (`req_number`, `title`, `description`, `type`, `priority`, `status`, `iteration_id`, `creator_id`, `product_manager_id`, `dev_leader_id`, `tester_id`, `estimated_workload`, `prd_url`, `acceptance_criteria`, `business_value`, `technical_complexity`, `tags`) VALUES
('REQ-20250106-001', '用户登录注册功能', '实现用户登录和注册功能，支持用户名密码登录，JWT token认证', 'feature', 'P0', 'released', 1, 1, 1, 5, 6, 3.00, 'https://docs.company.com/prd/user-auth', '1. 用户可以注册新账号\n2. 用户可以登录系统\n3. 登录后生成JWT token\n4. Token过期后需要重新登录', 'high', 'medium', '["认证","安全"]'),
('REQ-20250106-002', '迭代管理功能', '实现迭代的创建、查询、更新功能，支持迭代状态流转', 'feature', 'P0', 'released', 1, 1, 1, 5, 6, 5.00, 'https://docs.company.com/prd/iteration', '1. 可以创建迭代\n2. 可以查询迭代列表\n3. 可以更新迭代信息\n4. 支持迭代状态管理', 'high', 'low', '["迭代","管理"]'),
('REQ-20250106-003', '需求管理功能', '实现需求的创建、查询、更新、状态流转功能', 'feature', 'P0', 'in_progress', 1, 1, 1, 5, 6, 8.00, 'https://docs.company.com/prd/requirement', '1. 可以创建需求\n2. 可以查询需求列表和详情\n3. 可以更新需求信息\n4. 支持需求状态流转\n5. 支持需求关联迭代', 'high', 'medium', '["需求","管理"]'),
('REQ-20250106-004', '需求编号自动生成', '需求创建时自动生成唯一编号，格式：REQ-YYYYMMDD-XXX', 'small_feature', 'P1', 'released', 1, 1, 1, 5, 6, 2.00, NULL, '1. 创建需求时自动生成编号\n2. 编号格式符合规范\n3. 编号唯一性保证', 'medium', 'low', '["需求","编号"]'),
('REQ-20250120-001', '评审管理功能', '实现评审的创建、查询、参与者管理功能', 'feature', 'P0', 'planning', 2, 1, 1, 5, 6, 6.00, 'https://docs.company.com/prd/review', '1. 可以创建评审\n2. 可以查询评审列表\n3. 可以添加评审参与者\n4. 支持评审状态管理', 'high', 'medium', '["评审","管理"]'),
('REQ-20250120-002', '发布计划管理功能', '实现发布计划的创建、查询、发布清单管理功能', 'feature', 'P0', 'planning', 2, 1, 1, 5, 6, 7.00, 'https://docs.company.com/prd/release', '1. 可以创建发布计划\n2. 可以查询发布计划列表\n3. 可以管理发布清单\n4. 支持发布状态管理', 'high', 'medium', '["发布","管理"]'),
('REQ-20250106-005', '修复登录页面样式问题', '修复登录页面在移动端的样式显示问题', 'hotfix', 'P1', 'released', 1, 2, 2, 5, 6, 1.00, NULL, '1. 移动端登录页面正常显示\n2. 表单元素对齐正确\n3. 按钮大小合适', 'medium', 'low', '["UI","修复"]'),
('REQ-20250106-006', '优化需求列表查询性能', '优化需求列表查询接口，支持分页和筛选', 'small_feature', 'P2', 'in_progress', 1, 1, 1, 5, 6, 3.00, NULL, '1. 查询响应时间小于500ms\n2. 支持分页查询\n3. 支持多条件筛选', 'medium', 'medium', '["性能","优化"]');

-- ==========================================
-- 5. 评审数据
-- ==========================================

INSERT INTO `reviews` (`review_number`, `review_type`, `review_name`, `related_type`, `related_id`, `status`, `initiator_id`, `scheduled_date`, `meeting_room`, `meeting_url`, `decision`, `conclusion`) VALUES
('REVIEW-20250106-001', 'requirement', '需求评审：用户登录注册功能', 'requirement', 1, 'approved', 1, '2025-01-07 14:00:00', '会议室A', 'https://meeting.company.com/room-a', 'approved', '需求评审通过，可以开始开发'),
('REVIEW-20250106-002', 'requirement', '需求评审：迭代管理功能', 'requirement', 2, 'approved', 1, '2025-01-07 15:00:00', '会议室B', 'https://meeting.company.com/room-b', 'approved', '需求评审通过，功能设计合理'),
('REVIEW-20250106-003', 'tech_design', '技术设计评审：用户认证模块', 'requirement', 1, 'approved', 9, '2025-01-08 10:00:00', '会议室C', 'https://meeting.company.com/room-c', 'approved', '技术方案评审通过，使用JWT token认证'),
('REVIEW-20250106-004', 'requirement', '需求评审：需求管理功能', 'requirement', 3, 'pending', 1, '2025-01-09 14:00:00', '会议室A', NULL, NULL, NULL),
('REVIEW-20250120-001', 'requirement', '需求评审：评审管理功能', 'requirement', 5, 'scheduled', 1, '2025-01-21 14:00:00', '会议室B', NULL, NULL, NULL);

-- ==========================================
-- 6. 评审参与者数据
-- ==========================================

INSERT INTO `review_participants` (`review_id`, `user_id`, `role`, `is_required`, `attendance_status`, `vote`) VALUES
(1, 1, 'presenter', 1, 'attended', 'approved'),
(1, 2, 'reviewer', 1, 'attended', 'approved'),
(1, 5, 'reviewer', 1, 'attended', 'approved'),
(1, 9, 'approver', 1, 'attended', 'approved'),
(2, 1, 'presenter', 1, 'attended', 'approved'),
(2, 2, 'reviewer', 1, 'attended', 'approved'),
(2, 5, 'reviewer', 1, 'attended', 'approved'),
(3, 9, 'presenter', 1, 'attended', 'approved'),
(3, 5, 'reviewer', 1, 'attended', 'approved'),
(3, 4, 'reviewer', 0, 'attended', 'approved'),
(4, 1, 'presenter', 1, NULL, NULL),
(4, 2, 'reviewer', 1, NULL, NULL),
(4, 5, 'reviewer', 1, NULL, NULL),
(5, 1, 'presenter', 1, NULL, NULL),
(5, 2, 'reviewer', 1, NULL, NULL),
(5, 5, 'reviewer', 1, NULL, NULL);

-- ==========================================
-- 7. 发布计划数据
-- ==========================================

INSERT INTO `release_plans` (`release_number`, `iteration_id`, `release_name`, `release_type`, `planned_date`, `release_window_start`, `release_window_end`, `status`, `release_manager_id`, `review_id`, `environment`, `version`, `build_number`, `release_notes`, `rollback_plan`, `risk_assessment`) VALUES
('RELEASE-20250110-001', 1, '第一周发布：用户认证和迭代管理', 'week1', '2025-01-10', '2025-01-10 20:00:00', '2025-01-10 22:00:00', 'completed', 10, 1, 'production', 'v1.0.0', 'build-20250110-001', '发布内容：\n1. 用户登录注册功能\n2. 迭代管理功能\n3. 需求编号自动生成', '如遇问题，回滚到上一个版本，恢复数据库备份', '低风险，已通过测试'),
('RELEASE-20250117-001', 1, '第二周发布：需求管理功能', 'week2', '2025-01-17', '2025-01-17 20:00:00', '2025-01-17 22:00:00', 'planning', 10, 4, 'production', 'v1.1.0', NULL, '发布内容：\n1. 需求管理功能\n2. 需求列表查询优化', '如遇问题，回滚到v1.0.0版本', '中等风险，需要充分测试'),
('RELEASE-20250124-001', 2, '第一周发布：评审管理功能', 'week1', '2025-01-24', '2025-01-24 20:00:00', '2025-01-24 22:00:00', 'planning', 10, 5, 'production', 'v1.2.0', NULL, '发布内容：\n1. 评审管理功能', '如遇问题，回滚到上一个版本', '低风险');

-- ==========================================
-- 8. 发布清单项数据
-- ==========================================

INSERT INTO `release_items` (`release_plan_id`, `requirement_id`, `item_type`, `item_status`, `deployment_order`, `notes`) VALUES
(1, 1, 'feature', 'released', 1, '用户登录注册功能'),
(1, 2, 'feature', 'released', 2, '迭代管理功能'),
(1, 4, 'small_feature', 'released', 3, '需求编号自动生成'),
(2, 3, 'feature', 'pending', 1, '需求管理功能'),
(2, 6, 'small_feature', 'pending', 2, '需求列表查询优化'),
(3, 5, 'feature', 'pending', 1, '评审管理功能');

-- ==========================================
-- 9. 需求状态流转历史
-- ==========================================

INSERT INTO `requirement_status_history` (`requirement_id`, `from_status`, `to_status`, `operator_id`, `comment`) VALUES
(1, NULL, 'draft', 1, '创建需求'),
(1, 'draft', 'reviewing', 1, '提交评审'),
(1, 'reviewing', 'approved', 1, '评审通过'),
(1, 'approved', 'in_progress', 5, '开始开发'),
(1, 'in_progress', 'testing', 5, '开发完成，进入测试'),
(1, 'testing', 'released', 6, '测试通过，已发布'),
(2, NULL, 'draft', 1, '创建需求'),
(2, 'draft', 'reviewing', 1, '提交评审'),
(2, 'reviewing', 'approved', 1, '评审通过'),
(2, 'approved', 'in_progress', 5, '开始开发'),
(2, 'in_progress', 'testing', 5, '开发完成，进入测试'),
(2, 'testing', 'released', 6, '测试通过，已发布'),
(3, NULL, 'draft', 1, '创建需求'),
(3, 'draft', 'reviewing', 1, '提交评审'),
(3, 'reviewing', 'approved', 1, '评审通过'),
(3, 'approved', 'in_progress', 5, '开始开发'),
(4, NULL, 'draft', 1, '创建需求'),
(4, 'draft', 'in_progress', 5, '开始开发'),
(4, 'in_progress', 'released', 5, '开发完成，已发布'),
(5, NULL, 'draft', 1, '创建需求'),
(6, NULL, 'draft', 1, '创建需求'),
(7, NULL, 'draft', 2, '创建需求'),
(7, 'draft', 'in_progress', 5, '开始修复'),
(7, 'in_progress', 'released', 6, '修复完成，已发布'),
(8, NULL, 'draft', 1, '创建需求'),
(8, 'draft', 'in_progress', 5, '开始优化');

-- ==========================================
-- 10. 需求评论数据
-- ==========================================

INSERT INTO `requirement_comments` (`requirement_id`, `user_id`, `content`, `parent_comment_id`) VALUES
(1, 2, '这个需求优先级很高，建议优先开发', NULL),
(1, 5, '收到，会优先安排开发', NULL),
(1, 6, '测试用例已准备完成', NULL),
(3, 2, '需求描述需要更详细一些', NULL),
(3, 1, '已更新需求描述，请查看', NULL),
(3, 5, '技术实现方案需要评审', NULL),
(5, 2, '评审管理功能很重要，建议尽快开发', NULL);

-- ==========================================
-- 11. 需求关注者数据
-- ==========================================

INSERT INTO `requirement_followers` (`requirement_id`, `user_id`) VALUES
(1, 1),
(1, 2),
(1, 5),
(1, 6),
(2, 1),
(2, 5),
(3, 1),
(3, 2),
(3, 5),
(4, 1),
(5, 1),
(5, 2);

-- ==========================================
-- 12. 代码分支数据
-- ==========================================

INSERT INTO `code_branches` (`branch_name`, `branch_type`, `requirement_id`, `repository_name`, `repository_url`, `base_branch`, `status`, `created_by`, `commit_count`, `last_commit_hash`) VALUES
('feature/user-auth', 'feature', 1, 'pm-system-backend', 'https://github.com/company/pm-system-backend.git', 'main', 'merged', 3, 15, 'a1b2c3d4e5f6'),
('feature/iteration-management', 'feature', 2, 'pm-system-backend', 'https://github.com/company/pm-system-backend.git', 'main', 'merged', 4, 20, 'b2c3d4e5f6a7'),
('feature/requirement-management', 'feature', 3, 'pm-system-backend', 'https://github.com/company/pm-system-backend.git', 'main', 'active', 3, 12, 'c3d4e5f6a7b8'),
('feature/auto-number', 'feature', 4, 'pm-system-backend', 'https://github.com/company/pm-system-backend.git', 'main', 'merged', 4, 8, 'd4e5f6a7b8c9'),
('hotfix/login-page-style', 'hotfix', 7, 'pm-system-frontend', 'https://github.com/company/pm-system-frontend.git', 'main', 'merged', 3, 3, 'e5f6a7b8c9d0'),
('feature/review-management', 'feature', 5, 'pm-system-backend', 'https://github.com/company/pm-system-backend.git', 'main', 'active', 3, 5, 'f6a7b8c9d0e1');

-- ==========================================
-- 13. 合并请求数据
-- ==========================================

INSERT INTO `merge_requests` (`mr_number`, `branch_id`, `source_branch`, `target_branch`, `title`, `description`, `status`, `author_id`, `reviewer_ids`, `approver_ids`, `required_approvals`, `has_conflicts`, `changes_count`, `additions_count`, `deletions_count`, `merged_by`, `merged_at`) VALUES
('MR-20250108-001', 1, 'feature/user-auth', 'main', '实现用户认证功能', '实现了用户登录、注册、JWT token生成和验证功能', 'merged', 3, '[5, 9]', '[5, 9]', 2, 0, 15, 1200, 50, 5, '2025-01-08 18:00:00'),
('MR-20250109-001', 2, 'feature/iteration-management', 'main', '实现迭代管理功能', '实现了迭代的CRUD操作和状态管理', 'merged', 4, '[5, 9]', '[5, 9]', 2, 0, 12, 800, 30, 5, '2025-01-09 17:30:00'),
('MR-20250110-001', 4, 'feature/auto-number', 'main', '实现编号自动生成功能', '实现了需求、迭代等编号的自动生成', 'merged', 4, '[5]', '[5]', 1, 0, 5, 300, 20, 5, '2025-01-10 16:00:00'),
('MR-20250111-001', 3, 'feature/requirement-management', 'main', '实现需求管理功能', '实现了需求的CRUD操作、状态流转等功能', 'open', 3, '[5, 9]', NULL, 2, 0, 20, 1500, 100, NULL, NULL),
('MR-20250107-001', 5, 'hotfix/login-page-style', 'main', '修复登录页面样式问题', '修复了移动端登录页面的样式显示问题', 'merged', 3, '[8]', '[8]', 1, 0, 2, 50, 10, 8, '2025-01-07 15:00:00'),
('MR-20250120-001', 6, 'feature/review-management', 'main', '实现评审管理功能', '实现了评审的创建、查询、参与者管理功能', 'open', 3, '[5, 9]', NULL, 2, 0, 18, 1300, 80, NULL, NULL);

-- ==========================================
-- 14. Bug数据
-- ==========================================

INSERT INTO `bugs` (`bug_number`, `requirement_id`, `title`, `description`, `severity`, `priority`, `status`, `bug_type`, `environment`, `steps_to_reproduce`, `reporter_id`, `assignee_id`, `found_in_version`, `reported_at`) VALUES
('BUG-20250108-001', 1, '登录页面在Safari浏览器中显示异常', 'Safari浏览器中登录表单对齐有问题', 'major', 'P1', 'resolved', 'ui', 'production', '1. 使用Safari浏览器打开登录页面\n2. 查看表单对齐情况', 6, 3, 'v1.0.0', '2025-01-08 10:00:00'),
('BUG-20250109-001', 2, '迭代列表分页功能异常', '切换页码时数据没有正确刷新', 'major', 'P1', 'resolved', 'functionality', 'production', '1. 打开迭代列表页面\n2. 切换到第二页\n3. 观察数据是否正确', 6, 4, 'v1.0.0', '2025-01-09 11:00:00'),
('BUG-20250110-001', 3, '需求创建时creator_id字段缺失', '创建需求时提示creator_id字段不能为空', 'critical', 'P0', 'resolved', 'functionality', 'development', '1. 登录系统\n2. 创建新需求\n3. 提交时出现错误', 6, 3, 'v1.1.0-dev', '2025-01-10 09:00:00'),
('BUG-20250111-001', 3, '需求列表查询性能较慢', '需求列表查询响应时间超过2秒', 'minor', 'P2', 'open', 'performance', 'production', '1. 打开需求列表页面\n2. 观察加载时间', 6, 5, 'v1.1.0-dev', '2025-01-11 14:00:00');

-- ==========================================
-- 15. 测试计划数据
-- ==========================================

INSERT INTO `test_plans` (`requirement_id`, `test_number`, `test_analyst_id`, `test_executor_id`, `test_type`, `test_environment`, `status`, `test_cases_count`, `passed_count`, `failed_count`, `start_date`, `end_date`) VALUES
(1, 'TEST-20250108-001', 6, 6, '功能测试', '测试环境', 'completed', 15, 14, 1, '2025-01-08', '2025-01-09'),
(2, 'TEST-20250109-001', 6, 6, '功能测试', '测试环境', 'completed', 12, 12, 0, '2025-01-09', '2025-01-10'),
(3, 'TEST-20250110-001', 7, 7, '功能测试', '测试环境', 'in_progress', 20, 15, 2, '2025-01-10', NULL),
(4, 'TEST-20250110-002', 6, 6, '功能测试', '测试环境', 'completed', 5, 5, 0, '2025-01-10', '2025-01-10');

-- ==========================================
-- 16. 测试用例数据
-- ==========================================

INSERT INTO `test_cases` (`test_plan_id`, `case_number`, `case_name`, `case_type`, `priority`, `preconditions`, `test_steps`, `expected_result`, `status`, `executor_id`, `execution_result`, `executed_at`) VALUES
(1, 'TC-20250108-001', '用户注册功能测试', '功能测试', 'P0', '系统正常运行', '1. 打开注册页面\n2. 输入用户名、密码、真实姓名\n3. 点击注册按钮', '注册成功，跳转到登录页面', 'passed', 6, '测试通过', '2025-01-08 10:00:00'),
(1, 'TC-20250108-002', '用户登录功能测试', '功能测试', 'P0', '已有注册用户', '1. 打开登录页面\n2. 输入用户名和密码\n3. 点击登录按钮', '登录成功，生成JWT token', 'passed', 6, '测试通过', '2025-01-08 10:30:00'),
(1, 'TC-20250108-003', '用户名重复注册测试', '功能测试', 'P1', '已有用户zhangsan', '1. 使用已存在的用户名注册\n2. 提交注册', '提示用户名已存在', 'passed', 6, '测试通过', '2025-01-08 11:00:00'),
(2, 'TC-20250109-001', '创建迭代功能测试', '功能测试', 'P0', '已登录系统', '1. 打开迭代列表页面\n2. 点击新建迭代\n3. 填写迭代信息\n4. 提交', '迭代创建成功，显示在列表中', 'passed', 6, '测试通过', '2025-01-09 10:00:00'),
(2, 'TC-20250109-002', '迭代列表查询测试', '功能测试', 'P0', '已有迭代数据', '1. 打开迭代列表页面\n2. 查看列表数据', '正确显示所有迭代信息', 'passed', 6, '测试通过', '2025-01-09 10:30:00'),
(3, 'TC-20250110-001', '创建需求功能测试', '功能测试', 'P0', '已登录系统', '1. 打开需求列表页面\n2. 点击新建需求\n3. 填写需求信息\n4. 提交', '需求创建成功，自动生成编号', 'passed', 7, '测试通过', '2025-01-10 10:00:00'),
(3, 'TC-20250110-002', '需求状态流转测试', '功能测试', 'P0', '已有需求数据', '1. 打开需求详情\n2. 更新需求状态\n3. 查看状态历史', '状态更新成功，历史记录正确', 'in_progress', 7, NULL, NULL);

-- ==========================================
-- 17. UI设计数据
-- ==========================================

INSERT INTO `ui_designs` (`requirement_id`, `design_number`, `designer_id`, `design_tool`, `design_url`, `prototype_url`, `version`, `status`, `delivered_at`) VALUES
(1, 'UI-20250106-001', 8, 'Figma', 'https://figma.com/design/user-auth', 'https://figma.com/prototype/user-auth', '1.0', 'delivered', '2025-01-06 16:00:00'),
(2, 'UI-20250106-002', 8, 'Figma', 'https://figma.com/design/iteration-management', 'https://figma.com/prototype/iteration-management', '1.0', 'delivered', '2025-01-06 17:00:00'),
(3, 'UI-20250107-001', 8, 'Figma', 'https://figma.com/design/requirement-management', 'https://figma.com/prototype/requirement-management', '1.0', 'reviewing', NULL);

-- ==========================================
-- 18. 技术设计数据
-- ==========================================

INSERT INTO `technical_designs` (`requirement_id`, `design_number`, `design_type`, `designer_id`, `document_url`, `version`, `status`, `approved_at`) VALUES
(1, 'TD-20250106-001', '概要设计', 9, 'https://docs.company.com/design/user-auth-outline', '1.0', 'approved', '2025-01-07 10:00:00'),
(1, 'TD-20250107-001', '详细设计', 9, 'https://docs.company.com/design/user-auth-detail', '1.0', 'approved', '2025-01-08 10:00:00'),
(2, 'TD-20250106-002', '概要设计', 9, 'https://docs.company.com/design/iteration-outline', '1.0', 'approved', '2025-01-07 11:00:00'),
(3, 'TD-20250107-001', '概要设计', 9, 'https://docs.company.com/design/requirement-outline', '1.0', 'reviewing', NULL);

-- ==========================================
-- 19. 复盘数据
-- ==========================================

INSERT INTO `retrospectives` (`retrospective_number`, `iteration_id`, `meeting_date`, `facilitator_id`, `status`, `meeting_url`, `summary`) VALUES
('RETRO-20250103-001', 3, '2025-01-03 15:00:00', 11, 'completed', 'https://meeting.company.com/retro-20250103', '2024年最后一个迭代复盘总结：\n1. 完成了系统基础架构搭建\n2. 核心业务流程已实现\n3. 团队协作良好\n4. 需要改进：代码review流程需要加强');

-- ==========================================
-- 20. 复盘参与者数据
-- ==========================================

INSERT INTO `retrospective_participants` (`retrospective_id`, `user_id`, `attended`) VALUES
(1, 1, 1),
(1, 2, 1),
(1, 3, 1),
(1, 4, 1),
(1, 5, 1),
(1, 6, 1),
(1, 7, 1),
(1, 11, 1);

-- ==========================================
-- 21. 复盘项数据
-- ==========================================

INSERT INTO `retrospective_items` (`retrospective_id`, `item_type`, `category`, `content`, `submitter_id`, `owner_id`, `priority`, `status`) VALUES
(1, 'went_well', '流程', '迭代计划制定合理，时间安排得当', 1, NULL, NULL, NULL),
(1, 'went_well', '技术', '技术选型合理，架构设计清晰', 9, NULL, NULL, NULL),
(1, 'to_improve', '流程', '代码review流程需要加强，建议增加强制review环节', 5, 5, 'high', 'open'),
(1, 'to_improve', '工具', '需要更好的项目管理工具支持', 11, 11, 'medium', 'open'),
(1, 'action_item', '流程', '建立代码review checklist', 5, 5, 'high', 'in_progress');

-- ==========================================
-- 22. 编号序列初始化数据
-- ==========================================

INSERT INTO `number_sequences` (`type`, `date_str`, `sequence_value`) VALUES
('iteration', '20250106', 1),
('iteration', '20250120', 1),
('iteration', '20241223', 1),
('requirement', '20250106', 6),
('requirement', '20250120', 2),
('review', '20250106', 3),
('review', '20250120', 1),
('release', '20250110', 1),
('release', '20250117', 1),
('release', '20250124', 1);

SET FOREIGN_KEY_CHECKS = 1;

-- ==========================================
-- 测试数据插入完成
-- ==========================================

