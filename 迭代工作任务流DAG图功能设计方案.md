# 迭代工作任务流DAG图功能设计方案

## 一、需求概述

### 1.1 核心需求

1. **迭代管理增强**
   - 创建迭代时可以指定迭代负责人
   - 迭代可以关联多个需求

2. **工作任务流DAG图**
   - 基于迭代关联的需求，自动生成工作任务流DAG图
   - 工作任务类型包括：交互评审、UI评审、概要设计评审、详细技术评审、测试分析评审、开发任务、联调任务、提测任务、测试任务、发布评审任务、发布任务
   - 每个工作任务可以分配给一个执行人
   - 每个执行人可以基于工作任务拆分出子任务
   - 任务之间依赖关系采用固定的DAG图表示
   - 创建任务后需要设定每个节点的执行时间
   - 到达指定时间前需要提前通知各个执行人

### 1.2 业务流程

```
迭代负责人创建迭代
    ↓
关联需求到迭代
    ↓
基于迭代需求生成工作任务流DAG图
    ↓
迭代负责人分配任务给执行人
    ↓
执行人接收任务，可以拆分子任务
    ↓
任务执行（按DAG依赖顺序）
    ↓
到达执行时间前，系统自动通知执行人
    ↓
任务完成，触发后续依赖任务
```

---

## 二、数据模型设计

### 2.1 迭代表更新

**表名：** `iterations`

**新增/修改字段：**
- `owner_id`：迭代负责人ID（已存在，确认用途）
- 保持现有的需求关联方式（通过 `requirements.iteration_id`）

### 2.2 工作任务表（新建）

**表名：** `work_tasks`

**字段设计：**
```sql
CREATE TABLE `work_tasks` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `task_number` VARCHAR(50) UNIQUE NOT NULL COMMENT '任务编号',
    `iteration_id` BIGINT NOT NULL COMMENT '迭代ID',
    `task_type` VARCHAR(50) NOT NULL COMMENT '任务类型',
    `title` VARCHAR(500) NOT NULL COMMENT '任务标题',
    `description` TEXT COMMENT '任务描述',
    `status` VARCHAR(30) DEFAULT 'pending' COMMENT '状态',
    `assignee_id` BIGINT COMMENT '执行人ID',
    `planned_start_time` DATETIME COMMENT '计划开始时间',
    `planned_end_time` DATETIME NOT NULL COMMENT '计划结束时间',
    `actual_start_time` DATETIME COMMENT '实际开始时间',
    `actual_end_time` DATETIME COMMENT '实际结束时间',
    `estimated_duration` INT COMMENT '预估时长（小时）',
    `priority` VARCHAR(10) DEFAULT 'P2' COMMENT '优先级',
    `related_requirement_id` BIGINT COMMENT '关联的需求ID（可选）',
    `related_review_id` BIGINT COMMENT '关联的评审ID（可选）',
    `notification_sent` TINYINT(1) DEFAULT 0 COMMENT '是否已发送通知',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

**任务类型（task_type）枚举：**
- `interaction_review`：交互评审
- `ui_review`：UI评审
- `outline_design_review`：概要设计评审
- `detailed_tech_review`：详细技术评审
- `test_analysis_review`：测试分析评审
- `development_task`：开发任务
- `integration_task`：联调任务
- `test_submission_task`：提测任务
- `testing_task`：测试任务
- `release_review_task`：发布评审任务
- `release_task`：发布任务

**状态（status）枚举：**
- `pending`：待分配
- `assigned`：已分配
- `in_progress`：进行中
- `blocked`：阻塞中（依赖任务未完成）
- `completed`：已完成
- `cancelled`：已取消

### 2.3 任务依赖关系表（新建）

**表名：** `work_task_dependencies`

**字段设计：**
```sql
CREATE TABLE `work_task_dependencies` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `task_id` BIGINT NOT NULL COMMENT '任务ID',
    `depends_on_task_id` BIGINT NOT NULL COMMENT '依赖的任务ID',
    `dependency_type` VARCHAR(20) DEFAULT 'finish_to_start' COMMENT '依赖类型：finish_to_start-完成到开始, start_to_start-开始到开始',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_task_dependency` (`task_id`, `depends_on_task_id`),
    INDEX `idx_task_id` (`task_id`),
    INDEX `idx_depends_on_task_id` (`depends_on_task_id`)
);
```

**依赖类型：**
- `finish_to_start`：前置任务完成后才能开始（默认）
- `start_to_start`：前置任务开始后才能开始

### 2.4 子任务表（新建）

**表名：** `work_subtasks`

**字段设计：**
```sql
CREATE TABLE `work_subtasks` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `subtask_number` VARCHAR(50) UNIQUE NOT NULL COMMENT '子任务编号',
    `work_task_id` BIGINT NOT NULL COMMENT '工作任务ID',
    `title` VARCHAR(500) NOT NULL COMMENT '子任务标题',
    `description` TEXT COMMENT '子任务描述',
    `status` VARCHAR(30) DEFAULT 'pending' COMMENT '状态',
    `assignee_id` BIGINT COMMENT '执行人ID',
    `planned_start_time` DATETIME COMMENT '计划开始时间',
    `planned_end_time` DATETIME COMMENT '计划结束时间',
    `actual_start_time` DATETIME COMMENT '实际开始时间',
    `actual_end_time` DATETIME COMMENT '实际结束时间',
    `estimated_duration` INT COMMENT '预估时长（小时）',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_work_task_id` (`work_task_id`),
    INDEX `idx_assignee_id` (`assignee_id`)
);
```

**状态（status）枚举：**
- `pending`：待分配
- `assigned`：已分配
- `in_progress`：进行中
- `completed`：已完成
- `cancelled`：已取消

### 2.5 任务通知记录表（新建）

**表名：** `work_task_notifications`

**字段设计：**
```sql
CREATE TABLE `work_task_notifications` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `work_task_id` BIGINT NOT NULL COMMENT '工作任务ID',
    `notification_type` VARCHAR(30) NOT NULL COMMENT '通知类型：reminder-提醒, start-开始, overdue-逾期',
    `notification_time` DATETIME NOT NULL COMMENT '通知时间',
    `recipient_id` BIGINT NOT NULL COMMENT '接收人ID',
    `sent` TINYINT(1) DEFAULT 0 COMMENT '是否已发送',
    `sent_at` DATETIME COMMENT '发送时间',
    `message` TEXT COMMENT '通知消息',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_work_task_id` (`work_task_id`),
    INDEX `idx_recipient_id` (`recipient_id`),
    INDEX `idx_notification_time` (`notification_time`),
    INDEX `idx_sent` (`sent`)
);
```

---

## 三、DAG图设计

### 3.1 固定DAG图结构

基于标准研发流程，设计固定的任务依赖关系：

```
开始
    ↓
交互评审（interaction_review）
    ↓
UI评审（ui_review）
    ↓
概要设计评审（outline_design_review）
    ↓
详细技术评审（detailed_tech_review）
    ↓
开发任务（development_task）
    ↓
联调任务（integration_task）
    ↓
提测任务（test_submission_task）
    ↓
测试任务（testing_task）
    ↓
测试分析评审（test_analysis_review）
    ↓
发布评审任务（release_review_task）
    ↓
发布任务（release_task）
    ↓
结束
```

### 3.2 DAG图配置

**配置方式：** 使用配置表或代码配置

**任务类型配置：**
```json
{
  "task_types": [
    {
      "type": "interaction_review",
      "name": "交互评审",
      "default_duration_hours": 2,
      "default_assignee_role": "product_manager"
    },
    {
      "type": "ui_review",
      "name": "UI评审",
      "default_duration_hours": 2,
      "default_assignee_role": "ui_designer"
    },
    {
      "type": "outline_design_review",
      "name": "概要设计评审",
      "default_duration_hours": 4,
      "default_assignee_role": "dev_leader"
    },
    {
      "type": "detailed_tech_review",
      "name": "详细技术评审",
      "default_duration_hours": 4,
      "default_assignee_role": "architect"
    },
    {
      "type": "development_task",
      "name": "开发任务",
      "default_duration_hours": 40,
      "default_assignee_role": "developer"
    },
    {
      "type": "integration_task",
      "name": "联调任务",
      "default_duration_hours": 8,
      "default_assignee_role": "developer"
    },
    {
      "type": "test_submission_task",
      "name": "提测任务",
      "default_duration_hours": 2,
      "default_assignee_role": "developer"
    },
    {
      "type": "testing_task",
      "name": "测试任务",
      "default_duration_hours": 16,
      "default_assignee_role": "qa"
    },
    {
      "type": "test_analysis_review",
      "name": "测试分析评审",
      "default_duration_hours": 2,
      "default_assignee_role": "test_leader"
    },
    {
      "type": "release_review_task",
      "name": "发布评审任务",
      "default_duration_hours": 2,
      "default_assignee_role": "release_manager"
    },
    {
      "type": "release_task",
      "name": "发布任务",
      "default_duration_hours": 4,
      "default_assignee_role": "release_manager"
    }
  ],
  "dependencies": [
    {
      "from": "interaction_review",
      "to": "ui_review",
      "type": "finish_to_start"
    },
    {
      "from": "ui_review",
      "to": "outline_design_review",
      "type": "finish_to_start"
    },
    {
      "from": "outline_design_review",
      "to": "detailed_tech_review",
      "type": "finish_to_start"
    },
    {
      "from": "detailed_tech_review",
      "to": "development_task",
      "type": "finish_to_start"
    },
    {
      "from": "development_task",
      "to": "integration_task",
      "type": "finish_to_start"
    },
    {
      "from": "integration_task",
      "to": "test_submission_task",
      "type": "finish_to_start"
    },
    {
      "from": "test_submission_task",
      "to": "testing_task",
      "type": "finish_to_start"
    },
    {
      "from": "testing_task",
      "to": "test_analysis_review",
      "type": "finish_to_start"
    },
    {
      "from": "test_analysis_review",
      "to": "release_review_task",
      "type": "finish_to_start"
    },
    {
      "from": "release_review_task",
      "to": "release_task",
      "type": "finish_to_start"
    }
  ]
}
```

---

## 四、功能设计

### 4.1 迭代管理功能

#### 4.1.1 创建迭代
- 指定迭代负责人（owner_id）
- 设置迭代时间范围
- 关联需求（通过需求表的iteration_id字段）

#### 4.1.2 生成工作任务流
- 基于迭代关联的需求，自动生成工作任务流DAG图
- 根据DAG配置，创建所有任务节点
- 设置任务依赖关系
- 计算任务时间（基于迭代时间范围和任务预估时长）

### 4.2 工作任务管理功能

#### 4.2.1 任务分配
- 迭代负责人分配任务给执行人
- 支持按角色推荐执行人
- 支持批量分配

#### 4.2.2 任务执行
- 执行人查看分配给自己的任务
- 执行人可以拆分任务为子任务
- 执行人可以更新任务状态
- 任务完成后，自动检查依赖任务是否可以开始

#### 4.2.3 子任务管理
- 执行人基于工作任务创建子任务
- 子任务可以分配给其他执行人
- 子任务状态独立管理
- 工作任务完成条件：所有子任务完成

### 4.3 DAG图可视化

#### 4.3.1 任务依赖图
- 可视化展示任务依赖关系
- 显示任务状态（颜色区分）
- 显示任务时间线
- 支持点击查看任务详情

#### 4.3.2 关键路径分析
- 识别关键路径（最长路径）
- 显示项目总时长
- 显示任务浮动时间

### 4.4 时间管理与通知

#### 4.4.1 时间计算
- 基于迭代开始时间，按DAG依赖关系计算每个任务的计划时间
- 考虑任务预估时长
- 考虑工作日/节假日

#### 4.4.2 通知机制
- **提前通知**：任务开始前N小时通知执行人（可配置，默认24小时）
- **开始通知**：任务计划开始时间到达时通知
- **逾期通知**：任务超过计划结束时间未完成时通知
- **依赖完成通知**：依赖任务完成时，通知后续任务执行人

#### 4.4.3 通知方式
- 系统内通知（站内信）
- 飞书通知（集成飞书API）
- 邮件通知（可选）

---

## 五、技术实现方案

### 5.1 后端架构

#### 5.1.1 领域模型层

**WorkTask（工作任务聚合根）**
```java
public class WorkTask {
    private Long id;
    private String taskNumber;
    private Long iterationId;
    private String taskType;
    private String title;
    private String description;
    private String status;
    private Long assigneeId;
    private LocalDateTime plannedStartTime;
    private LocalDateTime plannedEndTime;
    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;
    private Integer estimatedDuration;
    private String priority;
    private Long relatedRequirementId;
    private Long relatedReviewId;
    
    // 领域行为
    public void assignTo(Long assigneeId);
    public void start();
    public void complete();
    public boolean canStart(); // 检查依赖任务是否完成
    public List<Long> getDependencyTaskIds();
}
```

**WorkSubtask（子任务值对象）**
```java
public class WorkSubtask {
    private Long id;
    private String subtaskNumber;
    private Long workTaskId;
    private String title;
    private String description;
    private String status;
    private Long assigneeId;
    private LocalDateTime plannedStartTime;
    private LocalDateTime plannedEndTime;
    // ...
}
```

#### 5.1.2 应用服务层

**WorkTaskService**
- `generateWorkflowDAG(Long iterationId)`：生成工作任务流DAG图
- `assignTask(Long taskId, Long assigneeId)`：分配任务
- `createSubtask(Long taskId, CreateSubtaskRequest)`：创建子任务
- `startTask(Long taskId)`：开始任务
- `completeTask(Long taskId)`：完成任务
- `calculateTaskTimeline(Long iterationId)`：计算任务时间线

**WorkTaskNotificationService**
- `scheduleNotifications(Long taskId)`：调度任务通知
- `sendReminderNotifications()`：发送提醒通知（定时任务）
- `sendStartNotifications()`：发送开始通知（定时任务）
- `sendOverdueNotifications()`：发送逾期通知（定时任务）

**WorkTaskDAGService**
- `buildDAG(Long iterationId)`：构建DAG图
- `calculateCriticalPath(Long iterationId)`：计算关键路径
- `validateDAG(Long iterationId)`：验证DAG图有效性（检查是否有环）

#### 5.1.3 定时任务

**TaskNotificationScheduler**
- 定时扫描待发送的通知
- 发送提醒通知（每小时执行一次）
- 发送开始通知（每分钟执行一次）
- 发送逾期通知（每天执行一次）

### 5.2 前端架构

#### 5.2.1 页面组件

**迭代详情页增强**
- 显示迭代负责人
- 显示关联的需求列表
- 显示工作任务流DAG图
- 支持生成工作任务流

**工作任务流页面**
- DAG图可视化（使用react-flow或类似库）
- 任务列表视图
- 任务详情页
- 子任务管理

**我的任务页面**
- 显示分配给当前用户的任务
- 支持开始任务、完成任务
- 支持创建子任务

#### 5.2.2 可视化组件

**DAG图组件**
- 使用react-flow或vis.js
- 节点显示任务信息（类型、状态、执行人、时间）
- 边显示依赖关系
- 支持拖拽、缩放
- 支持点击节点查看详情

---

## 六、API接口设计

### 6.1 迭代接口（更新）

**PUT /iterations/{id}/generate-workflow**
- 功能：基于迭代需求生成工作任务流DAG图
- 请求体：无
- 响应：工作任务列表

### 6.2 工作任务接口（新建）

**GET /work-tasks**
- 查询参数：`iterationId`, `taskType`, `status`, `assigneeId`, `page`, `size`

**POST /work-tasks**
- 功能：手动创建工作任务（可选）

**PUT /work-tasks/{id}/assign**
- 功能：分配任务给执行人

**PUT /work-tasks/{id}/start**
- 功能：开始任务

**PUT /work-tasks/{id}/complete**
- 功能：完成任务

**GET /work-tasks/{id}/dag**
- 功能：获取任务的DAG图数据（包含依赖关系）

**GET /iterations/{id}/workflow-dag**
- 功能：获取迭代的工作任务流DAG图

### 6.3 子任务接口（新建）

**GET /work-tasks/{taskId}/subtasks**
- 功能：查询任务的子任务列表

**POST /work-tasks/{taskId}/subtasks**
- 功能：创建子任务

**PUT /work-subtasks/{id}/start**
- 功能：开始子任务

**PUT /work-subtasks/{id}/complete**
- 功能：完成子任务

### 6.4 通知接口（新建）

**GET /work-tasks/notifications**
- 功能：查询当前用户的任务通知

**PUT /work-task-notifications/{id}/read**
- 功能：标记通知为已读

---

## 七、实现流程规划

### 阶段一：数据库设计与基础模型（1-2天）

1. **数据库设计**
   - 更新迭代表（确认owner_id字段）
   - 创建工作任务表
   - 创建任务依赖关系表
   - 创建子任务表
   - 创建任务通知记录表
   - 创建数据库迁移脚本

2. **领域模型设计**
   - 创建WorkTask领域模型
   - 创建WorkSubtask领域模型
   - 创建WorkTaskDependency值对象
   - 更新Iteration模型（确认ownerId用途）

### 阶段二：DAG图生成服务（2-3天）

1. **DAG配置管理**
   - 创建DAG配置类/表
   - 定义任务类型和依赖关系
   - 实现DAG图构建算法

2. **任务生成服务**
   - 实现基于迭代需求生成工作任务流
   - 实现任务时间计算逻辑
   - 实现依赖关系设置

3. **DAG验证服务**
   - 实现DAG图验证（检查是否有环）
   - 实现关键路径计算
   - 实现时间线计算

### 阶段三：任务管理服务（2-3天）

1. **任务CRUD服务**
   - 实现任务创建、查询、更新
   - 实现任务分配功能
   - 实现任务状态流转

2. **子任务管理服务**
   - 实现子任务CRUD
   - 实现子任务分配
   - 实现子任务状态管理

3. **依赖关系管理**
   - 实现依赖关系查询
   - 实现依赖任务完成检查
   - 实现自动触发后续任务

### 阶段四：通知服务（1-2天）

1. **通知调度服务**
   - 实现通知记录创建
   - 实现通知时间计算
   - 实现通知发送逻辑

2. **定时任务**
   - 实现提醒通知定时任务
   - 实现开始通知定时任务
   - 实现逾期通知定时任务

3. **通知集成**
   - 集成飞书通知API
   - 实现站内通知
   - 实现邮件通知（可选）

### 阶段五：前端实现（3-4天）

1. **类型定义和API**
   - 创建WorkTask类型定义
   - 创建WorkSubtask类型定义
   - 创建API客户端

2. **迭代管理页面更新**
   - 更新迭代创建/编辑页面，添加负责人字段
   - 添加生成工作任务流功能
   - 显示工作任务流概览

3. **工作任务流页面**
   - 创建DAG图可视化组件
   - 创建任务列表页面
   - 创建任务详情页面
   - 创建子任务管理页面

4. **我的任务页面**
   - 创建我的任务列表
   - 实现任务操作（开始、完成）
   - 实现子任务创建和管理

### 阶段六：测试与优化（1-2天）

1. **功能测试**
   - 测试DAG图生成
   - 测试任务分配和执行
   - 测试通知功能

2. **性能优化**
   - DAG图查询优化
   - 通知批量发送优化

3. **用户体验优化**
   - DAG图交互优化
   - 通知提醒优化

---

## 八、关键技术点

### 8.1 DAG图算法

**拓扑排序**
- 用于验证DAG图是否有环
- 用于计算任务执行顺序

**关键路径算法（CPM）**
- 计算项目最长路径
- 识别关键任务

**时间计算**
- 基于依赖关系计算最早开始时间（ES）
- 基于依赖关系计算最晚开始时间（LS）
- 计算浮动时间（Float = LS - ES）

### 8.2 通知调度

**通知时间计算**
- 提前通知：`planned_start_time - 24小时`
- 开始通知：`planned_start_time`
- 逾期通知：`planned_end_time + 1天`

**定时任务设计**
- 使用Spring的@Scheduled注解
- 使用Quartz（如果需要更复杂的调度）

### 8.3 前端可视化

**DAG图库选择**
- react-flow：React专用，功能强大
- vis.js：通用JavaScript库
- cytoscape.js：专业的图可视化库

**推荐：react-flow**
- React生态
- 支持自定义节点和边
- 支持交互操作
- 性能良好

---

## 九、数据示例

### 9.1 工作任务流示例

**迭代：** ITER-2024-01-15-001
**关联需求：** REQ-2024-01-15-001, REQ-2024-01-15-002

**生成的任务：**
1. 交互评审（interaction_review）
2. UI评审（ui_review）
3. 概要设计评审（outline_design_review）
4. 详细技术评审（detailed_tech_review）
5. 开发任务（development_task）
6. 联调任务（integration_task）
7. 提测任务（test_submission_task）
8. 测试任务（testing_task）
9. 测试分析评审（test_analysis_review）
10. 发布评审任务（release_review_task）
11. 发布任务（release_task）

**依赖关系：**
- 2依赖1
- 3依赖2
- 4依赖3
- 5依赖4
- 6依赖5
- 7依赖6
- 8依赖7
- 9依赖8
- 10依赖9
- 11依赖10

---

## 十、后续扩展

### 10.1 高级功能

1. **并行任务支持**
   - 支持同一阶段多个任务并行执行
   - 支持任务分组

2. **资源管理**
   - 任务资源分配
   - 资源冲突检测

3. **风险管理**
   - 任务风险标识
   - 风险预警

4. **数据分析**
   - 任务完成率统计
   - 任务耗时分析
   - 瓶颈识别

### 10.2 集成功能

1. **Git集成**
   - 任务关联代码分支
   - 代码提交自动更新任务进度

2. **CI/CD集成**
   - 任务关联构建任务
   - 构建结果自动更新任务状态

3. **文档集成**
   - 任务关联设计文档
   - 任务关联评审文档

---

## 十一、实施优先级

### P0（核心功能）
1. ✅ 迭代负责人字段
2. ✅ 工作任务表设计
3. ✅ DAG图生成服务
4. ✅ 任务分配功能
5. ✅ 基础通知功能

### P1（重要功能）
1. ✅ 子任务管理
2. ✅ DAG图可视化
3. ✅ 时间计算
4. ✅ 任务状态流转

### P2（增强功能）
1. ⏳ 关键路径分析
2. ⏳ 高级通知（飞书集成）
3. ⏳ 任务看板
4. ⏳ 数据分析

---

**设计完成时间：** 2024-01-XX
**设计人员：** AI Assistant
**审核状态：** 待审核

