# 迭代工作任务流DAG图功能 - 实施检查清单

## 一、设计文档 ✅

- [x] 功能设计方案文档
- [x] 代码实现流程规划文档
- [x] 可视化示例文档
- [x] 数据库设计（已添加到数据库设计-MySQL.sql）

## 二、数据库设计 ✅

### 2.1 表结构设计

- [x] `work_tasks` 表（工作任务表）
- [x] `work_task_dependencies` 表（任务依赖关系表）
- [x] `work_subtasks` 表（子任务表）
- [x] `work_task_notifications` 表（任务通知记录表）
- [x] 更新 `iterations` 表注释（确认owner_id为迭代负责人）

### 2.2 索引设计

- [x] 工作任务表索引（task_number, iteration_id, task_type, status, assignee_id等）
- [x] 任务依赖关系表索引（task_id, depends_on_task_id）
- [x] 子任务表索引（work_task_id, assignee_id, status）
- [x] 通知记录表索引（work_task_id, recipient_id, notification_time, sent）

## 三、后端实现（待实施）

### 3.1 领域模型层

- [ ] WorkTask聚合根
- [ ] WorkSubtask值对象
- [ ] WorkTaskDependency值对象
- [ ] TaskType枚举
- [ ] 更新Iteration模型（确认ownerId用途）

### 3.2 基础设施层

- [ ] WorkTaskEntity
- [ ] WorkSubtaskEntity
- [ ] WorkTaskDependencyEntity
- [ ] WorkTaskNotificationEntity
- [ ] WorkTaskMapper
- [ ] WorkSubtaskMapper
- [ ] WorkTaskDependencyMapper
- [ ] WorkTaskNotificationMapper
- [ ] WorkTaskRepository接口和实现
- [ ] WorkSubtaskRepository接口和实现

### 3.3 应用服务层

- [ ] WorkTaskDAGConfig（DAG配置）
- [ ] WorkTaskDAGService（DAG图生成服务）
- [ ] TaskTimelineCalculator（时间计算服务）
- [ ] WorkTaskService（任务管理服务）
- [ ] WorkTaskQueryService（任务查询服务）
- [ ] WorkSubtaskService（子任务管理服务）
- [ ] WorkTaskNotificationService（通知服务）
- [ ] TaskNotificationScheduler（定时任务）

### 3.4 接口层

- [ ] WorkTaskController
- [ ] WorkSubtaskController
- [ ] 更新IterationController（添加生成工作流接口）

### 3.5 工具类

- [ ] 更新NumberGeneratorService（添加子任务编号生成）

## 四、前端实现（待实施）

### 4.1 类型定义

- [ ] WorkTask类型定义
- [ ] WorkSubtask类型定义
- [ ] TaskType类型定义
- [ ] DAG图相关类型定义

### 4.2 API客户端

- [ ] WorkTask API客户端
- [ ] WorkSubtask API客户端
- [ ] 更新Iteration API客户端

### 4.3 Hooks

- [ ] useWorkTaskList Hook
- [ ] useWorkTaskDetail Hook
- [ ] useWorkflowDAG Hook

### 4.4 页面组件

- [ ] 更新迭代管理页面（添加生成工作流功能）
- [ ] WorkflowDAG组件（DAG图可视化）
- [ ] 工作任务列表页面
- [ ] 任务详情页面
- [ ] 我的任务页面

## 五、关键算法实现（待实施）

### 5.1 DAG图生成算法

- [ ] 拓扑排序实现
- [ ] DAG图构建逻辑
- [ ] 依赖关系设置逻辑
- [ ] 环检测算法

### 5.2 时间计算算法

- [ ] 最早开始时间计算（ES）
- [ ] 最晚开始时间计算（LS）
- [ ] 浮动时间计算
- [ ] 关键路径识别

### 5.3 依赖检查算法

- [ ] 依赖任务完成检查
- [ ] 任务可开始判断
- [ ] 自动触发后续任务

### 5.4 通知调度算法

- [ ] 通知时间计算
- [ ] 通知记录创建
- [ ] 定时任务扫描和发送

## 六、测试计划（待实施）

### 6.1 单元测试

- [ ] DAG图生成测试
- [ ] 时间计算测试
- [ ] 依赖检查测试
- [ ] 通知调度测试

### 6.2 集成测试

- [ ] 工作任务流生成集成测试
- [ ] 任务分配和执行集成测试
- [ ] 通知发送集成测试

### 6.3 端到端测试

- [ ] 完整工作流测试（从迭代创建到任务完成）
- [ ] DAG图可视化测试
- [ ] 通知功能测试

## 七、文档（待完善）

- [ ] API接口文档更新
- [ ] 用户使用手册
- [ ] 开发文档

---

**检查清单创建时间：** 2024-01-XX
**当前状态：** 设计完成，待开始实施

