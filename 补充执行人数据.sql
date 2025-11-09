-- ==========================================
-- 补充执行人测试数据（如果需要更多用户）
-- ==========================================

-- 如果users表中用户不足，可以添加更多执行人
-- 注意：以下数据仅作为示例，实际使用时请根据实际情况调整

-- 检查并添加更多执行人（如果不存在）
INSERT INTO `users` (`username`, `real_name`, `email`, `phone`, `department`, `role`, `status`)
SELECT * FROM (
  SELECT 'dev001' as username, '开发人员001' as real_name, 'dev001@company.com' as email, '13900000001' as phone, '研发部' as department, '开发工程师' as role, 'active' as status
  UNION ALL
  SELECT 'dev002', '开发人员002', 'dev002@company.com', '13900000002', '研发部', '开发工程师', 'active'
  UNION ALL
  SELECT 'test001', '测试人员001', 'test001@company.com', '13900000003', '测试部', '测试工程师', 'active'
  UNION ALL
  SELECT 'test002', '测试人员002', 'test002@company.com', '13900000004', '测试部', '测试工程师', 'active'
  UNION ALL
  SELECT 'design001', '设计师001', 'design001@company.com', '13900000005', '设计部', 'UI设计师', 'active'
  UNION ALL
  SELECT 'pm001', '产品经理001', 'pm001@company.com', '13900000006', '产品部', '产品经理', 'active'
  UNION ALL
  SELECT 'arch001', '架构师001', 'arch001@company.com', '13900000007', '研发部', '架构师', 'active'
  UNION ALL
  SELECT 'release001', '发布经理001', 'release001@company.com', '13900000008', '运维部', '发布经理', 'active'
) AS tmp
WHERE NOT EXISTS (
  SELECT 1 FROM `users` WHERE `users`.`username` = tmp.username
);

-- ==========================================
-- 说明：
-- 1. 以上SQL会检查用户是否存在，如果不存在则插入
-- 2. 可以根据实际需要修改用户信息
-- 3. 执行人分配功能已在前端实现，可以通过下拉选择用户
-- ==========================================

