# 迭代工作任务流DAG图功能 - 快速参考指南

## 一、核心概念速查

### 1.1 任务类型（11种）

| 代码 | 名称 | 时长 | 角色 |
|------|------|------|------|
| `interaction_review` | 交互评审 | 2h | 产品经理 |
| `ui_review` | UI评审 | 2h | UI设计师 |
| `outline_design_review` | 概要设计评审 | 4h | 研发经理 |
| `detailed_tech_review` | 详细技术评审 | 4h | 架构师 |
| `development_task` | 开发任务 | 40h | 研发人员 |
| `integration_task` | 联调任务 | 8h | 研发人员 |
| `test_submission_task` | 提测任务 | 2h | 研发人员 |
| `testing_task` | 测试任务 | 16h | 测试人员 |
| `test_analysis_review` | 测试分析评审 | 2h | 测试负责人 |
| `release_review_task` | 发布评审任务 | 2h | 发布经理 |
| `release_task` | 发布任务 | 4h | 发布经理 |

### 1.2 任务状态（6种）

| 状态 | 说明 | 可执行操作 |
|------|------|-----------|
| `pending` | 待分配 | 分配任务 |
| `assigned` | 已分配 | 开始任务 |
| `in_progress` | 进行中 | 完成任务、创建子任务 |
| `blocked` | 阻塞中 | 等待依赖任务完成 |
| `completed` | 已完成 | - |
| `cancelled` | 已取消 | - |

### 1.3 依赖类型（2种）

| 类型 | 说明 |
|------|------|
| `finish_to_start` | 前置任务完成后才能开始（默认） |
| `start_to_start` | 前置任务开始后才能开始 |

---

## 二、数据库表结构速查

### 2.1 work_tasks（工作任务表）

**主键：** `id`
**唯一键：** `task_number`
**外键：** `iteration_id`, `assignee_id`, `related_requirement_id`, `related_review_id`

**关键字段：**
- `task_type`：任务类型（11种）
- `status`：状态（6种）
- `planned_start_time`：计划开始时间
- `planned_end_time`：计划结束时间
- `estimated_duration`：预估时长（小时）

### 2.2 work_task_dependencies（任务依赖关系表）

**主键：** `id`
**唯一键：** `(task_id, depends_on_task_id)`

**关键字段：**
- `task_id`：任务ID
- `depends_on_task_id`：依赖的任务ID
- `dependency_type`：依赖类型

### 2.3 work_subtasks（子任务表）

**主键：** `id`
**唯一键：** `subtask_number`
**外键：** `work_task_id`, `assignee_id`

### 2.4 work_task_notifications（任务通知记录表）

**主键：** `id`
**外键：** `work_task_id`, `recipient_id`

**关键字段：**
- `notification_type`：通知类型（reminder/start/overdue）
- `notification_time`：通知时间
- `sent`：是否已发送

---

## 三、API接口速查

### 3.1 迭代接口

**PUT /iterations/{id}/generate-workflow**
- 生成工作任务流DAG图

**GET /iterations/{id}/workflow-dag**
- 获取迭代的工作流DAG图数据

### 3.2 工作任务接口

**GET /work-tasks**
- 查询任务列表

**POST /work-tasks**
- 创建任务（可选）

**PUT /work-tasks/{id}**
- 更新任务

**PUT /work-tasks/{id}/assign**
- 分配任务

**PUT /work-tasks/{id}/start**
- 开始任务

**PUT /work-tasks/{id}/complete**
- 完成任务

**GET /work-tasks/{id}**
- 查询任务详情

**GET /work-tasks/{id}/dag**
- 获取任务的DAG数据

### 3.3 子任务接口

**GET /work-tasks/{taskId}/subtasks**
- 查询子任务列表

**POST /work-tasks/{taskId}/subtasks**
- 创建子任务

**PUT /work-subtasks/{id}**
- 更新子任务

**PUT /work-subtasks/{id}/start**
- 开始子任务

**PUT /work-subtasks/{id}/complete**
- 完成子任务

---

## 四、关键算法速查

### 4.1 DAG图生成流程

```
1. 获取迭代信息
2. 获取迭代关联的需求
3. 为每个需求生成标准任务流（11个任务）
4. 设置任务依赖关系
5. 计算任务时间线
6. 验证DAG图（检查是否有环）
7. 保存任务和依赖关系
```

### 4.2 时间计算流程

```
1. 拓扑排序（确定任务执行顺序）
2. 计算ES（最早开始时间）：从前往后
3. 计算LS（最晚开始时间）：从后往前
4. 计算浮动时间：LS - ES
5. 识别关键路径：浮动时间 = 0的任务
```

### 4.3 依赖检查流程

```
1. 查询任务的所有依赖任务
2. 检查所有依赖任务的状态
3. 如果所有依赖任务都完成，任务可以开始
4. 如果任务可以开始，自动更新状态为"assigned"
```

### 4.4 通知调度流程

```
1. 任务创建时，创建通知记录
2. 计算通知时间：
   - 提醒：planned_start_time - 24h
   - 开始：planned_start_time
   - 逾期：planned_end_time + 1d
3. 定时任务扫描待发送的通知
4. 发送通知并更新sent状态
```

---

## 五、文件结构速查

### 5.1 后端文件结构

```
backend/src/main/java/com/company/pm/
├── domain/
│   └── worktask/
│       ├── model/
│       │   ├── WorkTask.java
│       │   ├── WorkSubtask.java
│       │   ├── WorkTaskDependency.java
│       │   └── TaskType.java
│       └── repository/
│           ├── WorkTaskRepository.java
│           └── WorkSubtaskRepository.java
├── infrastructure/
│   └── persistence/
│       ├── entity/
│       │   ├── WorkTaskEntity.java
│       │   ├── WorkSubtaskEntity.java
│       │   ├── WorkTaskDependencyEntity.java
│       │   └── WorkTaskNotificationEntity.java
│       ├── mapper/
│       │   ├── WorkTaskMapper.java
│       │   ├── WorkSubtaskMapper.java
│       │   ├── WorkTaskDependencyMapper.java
│       │   └── WorkTaskNotificationMapper.java
│       └── repository/
│           ├── MybatisWorkTaskRepository.java
│           └── MybatisWorkSubtaskRepository.java
├── application/
│   └── worktask/
│       ├── config/
│       │   └── WorkTaskDAGConfig.java
│       ├── WorkTaskDAGService.java
│       ├── TaskTimelineCalculator.java
│       ├── WorkTaskService.java
│       ├── WorkTaskQueryService.java
│       ├── WorkSubtaskService.java
│       ├── WorkTaskNotificationService.java
│       └── TaskNotificationScheduler.java
└── interfaces/
    └── rest/
        └── controller/
            ├── WorkTaskController.java
            └── WorkSubtaskController.java
```

### 5.2 前端文件结构

```
frontend/src/
├── types/
│   └── workTask.ts
├── api/
│   ├── workTask.ts
│   └── workSubtask.ts
├── hooks/
│   └── useWorkTasks.ts
├── components/
│   └── WorkflowDAG/
│       ├── index.tsx
│       ├── types.ts
│       └── utils.ts
└── pages/
    ├── WorkTasks/
    │   ├── List.tsx
    │   ├── Detail.tsx
    │   └── MyTasks.tsx
    └── Iterations/
        └── Detail.tsx（更新）
```

---

## 六、实施检查点

### 6.1 阶段一检查点

- [ ] 数据库表创建成功
- [ ] 领域模型创建完成
- [ ] Repository实现完成
- [ ] 单元测试通过

### 6.2 阶段二检查点

- [ ] DAG配置定义完成
- [ ] DAG图生成功能正常
- [ ] 时间计算准确
- [ ] 依赖关系设置正确

### 6.3 阶段三检查点

- [ ] 任务CRUD功能正常
- [ ] 任务分配功能正常
- [ ] 依赖检查功能正常
- [ ] 子任务管理功能正常

### 6.4 阶段四检查点

- [ ] 通知记录创建正确
- [ ] 定时任务执行正常
- [ ] 通知发送成功

### 6.5 阶段五检查点

- [ ] 所有API接口正常
- [ ] 参数验证完整
- [ ] 错误处理正确

### 6.6 阶段六检查点

- [ ] DAG图可视化正确
- [ ] 任务列表功能完整
- [ ] 任务操作流畅
- [ ] 用户体验良好

---

## 七、常见问题

### Q1: 如何为多个需求生成工作任务流？

**A:** 为每个需求生成一套完整的任务流，但相同类型的任务可以合并或并行执行。

### Q2: 任务时间如何计算？

**A:** 基于迭代开始时间，按DAG依赖关系顺序计算。考虑任务预估时长和依赖关系。

### Q3: 如何处理任务依赖？

**A:** 使用拓扑排序确定执行顺序，检查依赖任务状态，自动触发后续任务。

### Q4: 通知如何发送？

**A:** 任务创建时创建通知记录，定时任务扫描待发送的通知，发送后更新状态。

### Q5: DAG图如何可视化？

**A:** 使用react-flow库，自定义节点和边组件，显示任务信息和依赖关系。

---

**快速参考指南创建时间：** 2024-01-XX
**适用人员：** 开发人员

