# 迭代工作任务流DAG图功能 - 代码实现流程规划

## 一、实施阶段划分

### 阶段一：数据库设计与基础模型（预计1-2天）

#### 1.1 数据库设计

**任务清单：**
- [ ] 更新迭代表（确认owner_id字段用途，添加注释说明为迭代负责人）
- [ ] 创建工作任务表（work_tasks）
- [ ] 创建任务依赖关系表（work_task_dependencies）
- [ ] 创建子任务表（work_subtasks）
- [ ] 创建任务通知记录表（work_task_notifications）
- [ ] 创建DAG配置表（work_task_dag_config，可选，也可以硬编码）
- [ ] 创建数据库迁移脚本

**文件：**
- `数据库设计-MySQL.sql`
- `数据库迁移-添加工作任务流表.sql`

#### 1.2 领域模型设计

**任务清单：**
- [ ] 创建WorkTask领域模型（domain/worktask/model/WorkTask.java）
- [ ] 创建WorkSubtask领域模型（domain/worktask/model/WorkSubtask.java）
- [ ] 创建WorkTaskDependency值对象（domain/worktask/model/WorkTaskDependency.java）
- [ ] 创建TaskType枚举（domain/worktask/model/TaskType.java）
- [ ] 更新Iteration模型（确认ownerId为迭代负责人）

**文件：**
- `backend/src/main/java/com/company/pm/domain/worktask/model/WorkTask.java`
- `backend/src/main/java/com/company/pm/domain/worktask/model/WorkSubtask.java`
- `backend/src/main/java/com/company/pm/domain/worktask/model/WorkTaskDependency.java`
- `backend/src/main/java/com/company/pm/domain/worktask/model/TaskType.java`

---

### 阶段二：基础设施层实现（预计1-2天）

#### 2.1 实体类

**任务清单：**
- [ ] 创建WorkTaskEntity
- [ ] 创建WorkSubtaskEntity
- [ ] 创建WorkTaskDependencyEntity
- [ ] 创建WorkTaskNotificationEntity

**文件：**
- `backend/src/main/java/com/company/pm/infrastructure/persistence/entity/WorkTaskEntity.java`
- `backend/src/main/java/com/company/pm/infrastructure/persistence/entity/WorkSubtaskEntity.java`
- `backend/src/main/java/com/company/pm/infrastructure/persistence/entity/WorkTaskDependencyEntity.java`
- `backend/src/main/java/com/company/pm/infrastructure/persistence/entity/WorkTaskNotificationEntity.java`

#### 2.2 Mapper接口

**任务清单：**
- [ ] 创建WorkTaskMapper
- [ ] 创建WorkSubtaskMapper
- [ ] 创建WorkTaskDependencyMapper
- [ ] 创建WorkTaskNotificationMapper

**文件：**
- `backend/src/main/java/com/company/pm/infrastructure/persistence/mapper/WorkTaskMapper.java`
- `backend/src/main/java/com/company/pm/infrastructure/persistence/mapper/WorkSubtaskMapper.java`
- `backend/src/main/java/com/company/pm/infrastructure/persistence/mapper/WorkTaskDependencyMapper.java`
- `backend/src/main/java/com/company/pm/infrastructure/persistence/mapper/WorkTaskNotificationMapper.java`

#### 2.3 Repository实现

**任务清单：**
- [ ] 创建WorkTaskRepository接口
- [ ] 创建MybatisWorkTaskRepository实现
- [ ] 创建WorkSubtaskRepository接口
- [ ] 创建MybatisWorkSubtaskRepository实现

**文件：**
- `backend/src/main/java/com/company/pm/domain/worktask/repository/WorkTaskRepository.java`
- `backend/src/main/java/com/company/pm/infrastructure/persistence/repository/MybatisWorkTaskRepository.java`
- `backend/src/main/java/com/company/pm/domain/worktask/repository/WorkSubtaskRepository.java`
- `backend/src/main/java/com/company/pm/infrastructure/persistence/repository/MybatisWorkSubtaskRepository.java`

---

### 阶段三：DAG图生成服务（预计2-3天）

#### 3.1 DAG配置管理

**任务清单：**
- [ ] 创建WorkTaskDAGConfig配置类
- [ ] 定义任务类型配置（类型、默认时长、默认角色）
- [ ] 定义任务依赖关系配置
- [ ] 实现配置加载逻辑

**文件：**
- `backend/src/main/java/com/company/pm/application/worktask/config/WorkTaskDAGConfig.java`

#### 3.2 DAG图构建服务

**任务清单：**
- [ ] 创建WorkTaskDAGService
- [ ] 实现buildDAG()方法：构建DAG图
- [ ] 实现generateWorkflow()方法：基于迭代生成工作任务流
- [ ] 实现calculateTimeline()方法：计算任务时间线
- [ ] 实现validateDAG()方法：验证DAG图（检查是否有环）

**文件：**
- `backend/src/main/java/com/company/pm/application/worktask/WorkTaskDAGService.java`

#### 3.3 时间计算服务

**任务清单：**
- [ ] 创建TaskTimelineCalculator服务
- [ ] 实现计算最早开始时间（ES）
- [ ] 实现计算最晚开始时间（LS）
- [ ] 实现计算浮动时间
- [ ] 考虑工作日/节假日（可选）

**文件：**
- `backend/src/main/java/com/company/pm/application/worktask/TaskTimelineCalculator.java`

---

### 阶段四：任务管理服务（预计2-3天）

#### 4.1 任务CRUD服务

**任务清单：**
- [ ] 创建WorkTaskService
- [ ] 实现createTask()：创建任务
- [ ] 实现updateTask()：更新任务
- [ ] 实现assignTask()：分配任务
- [ ] 实现startTask()：开始任务
- [ ] 实现completeTask()：完成任务
- [ ] 实现cancelTask()：取消任务

**文件：**
- `backend/src/main/java/com/company/pm/application/worktask/WorkTaskService.java`

#### 4.2 任务查询服务

**任务清单：**
- [ ] 创建WorkTaskQueryService
- [ ] 实现listTasks()：查询任务列表
- [ ] 实现getTaskDetail()：查询任务详情
- [ ] 实现getTaskDAG()：查询任务的DAG图数据
- [ ] 实现getIterationWorkflowDAG()：查询迭代的工作流DAG图

**文件：**
- `backend/src/main/java/com/company/pm/application/worktask/WorkTaskQueryService.java`

#### 4.3 子任务管理服务

**任务清单：**
- [ ] 创建WorkSubtaskService
- [ ] 实现createSubtask()：创建子任务
- [ ] 实现updateSubtask()：更新子任务
- [ ] 实现assignSubtask()：分配子任务
- [ ] 实现startSubtask()：开始子任务
- [ ] 实现completeSubtask()：完成子任务
- [ ] 实现checkParentTaskCompletion()：检查父任务是否可以完成

**文件：**
- `backend/src/main/java/com/company/pm/application/worktask/WorkSubtaskService.java`

#### 4.4 依赖关系管理

**任务清单：**
- [ ] 在WorkTaskService中实现依赖关系检查
- [ ] 实现canStart()方法：检查任务是否可以开始
- [ ] 实现checkDependencies()方法：检查依赖任务状态
- [ ] 实现triggerDependentTasks()方法：触发后续任务

**文件：**
- 集成到 `WorkTaskService.java`

---

### 阶段五：通知服务（预计1-2天）

#### 5.1 通知调度服务

**任务清单：**
- [ ] 创建WorkTaskNotificationService
- [ ] 实现scheduleNotifications()：调度任务通知
- [ ] 实现createNotificationRecords()：创建通知记录
- [ ] 实现sendNotification()：发送通知
- [ ] 实现sendReminderNotifications()：发送提醒通知
- [ ] 实现sendStartNotifications()：发送开始通知
- [ ] 实现sendOverdueNotifications()：发送逾期通知

**文件：**
- `backend/src/main/java/com/company/pm/application/worktask/WorkTaskNotificationService.java`

#### 5.2 定时任务

**任务清单：**
- [ ] 创建TaskNotificationScheduler
- [ ] 实现@Scheduled方法：每小时扫描提醒通知
- [ ] 实现@Scheduled方法：每分钟扫描开始通知
- [ ] 实现@Scheduled方法：每天扫描逾期通知
- [ ] 配置定时任务开关

**文件：**
- `backend/src/main/java/com/company/pm/application/worktask/TaskNotificationScheduler.java`

#### 5.3 通知集成

**任务清单：**
- [ ] 集成飞书通知API（如果已有）
- [ ] 实现站内通知
- [ ] 实现通知记录查询接口

**文件：**
- 集成到现有的通知服务或创建新的通知适配器

---

### 阶段六：REST接口层（预计1-2天）

#### 6.1 工作任务Controller

**任务清单：**
- [ ] 创建WorkTaskController
- [ ] 实现GET /work-tasks：查询任务列表
- [ ] 实现POST /work-tasks：创建任务（可选）
- [ ] 实现PUT /work-tasks/{id}：更新任务
- [ ] 实现PUT /work-tasks/{id}/assign：分配任务
- [ ] 实现PUT /work-tasks/{id}/start：开始任务
- [ ] 实现PUT /work-tasks/{id}/complete：完成任务
- [ ] 实现GET /work-tasks/{id}：查询任务详情
- [ ] 实现GET /work-tasks/{id}/dag：查询任务的DAG数据

**文件：**
- `backend/src/main/java/com/company/pm/interfaces/rest/controller/WorkTaskController.java`

#### 6.2 子任务Controller

**任务清单：**
- [ ] 创建WorkSubtaskController
- [ ] 实现GET /work-tasks/{taskId}/subtasks：查询子任务列表
- [ ] 实现POST /work-tasks/{taskId}/subtasks：创建子任务
- [ ] 实现PUT /work-subtasks/{id}：更新子任务
- [ ] 实现PUT /work-subtasks/{id}/start：开始子任务
- [ ] 实现PUT /work-subtasks/{id}/complete：完成子任务

**文件：**
- `backend/src/main/java/com/company/pm/interfaces/rest/controller/WorkSubtaskController.java`

#### 6.3 迭代Controller更新

**任务清单：**
- [ ] 更新IterationController
- [ ] 添加PUT /iterations/{id}/generate-workflow：生成工作任务流
- [ ] 添加GET /iterations/{id}/workflow-dag：获取迭代的工作流DAG图

**文件：**
- `backend/src/main/java/com/company/pm/interfaces/rest/controller/IterationController.java`

---

### 阶段七：前端类型定义和API（预计1天）

#### 7.1 类型定义

**任务清单：**
- [ ] 创建WorkTask类型定义
- [ ] 创建WorkSubtask类型定义
- [ ] 创建TaskType类型定义
- [ ] 创建DAG图相关类型定义

**文件：**
- `frontend/src/types/workTask.ts`

#### 7.2 API客户端

**任务清单：**
- [ ] 创建WorkTask API客户端
- [ ] 创建WorkSubtask API客户端
- [ ] 更新Iteration API客户端

**文件：**
- `frontend/src/api/workTask.ts`
- `frontend/src/api/workSubtask.ts`
- `frontend/src/api/iteration.ts`（更新）

#### 7.3 Hooks

**任务清单：**
- [ ] 创建useWorkTaskList Hook
- [ ] 创建useWorkTaskDetail Hook
- [ ] 创建useWorkflowDAG Hook

**文件：**
- `frontend/src/hooks/useWorkTasks.ts`

---

### 阶段八：前端页面实现（预计3-4天）

#### 8.1 迭代管理页面更新

**任务清单：**
- [ ] 更新迭代创建/编辑页面，显示负责人字段
- [ ] 添加"生成工作任务流"按钮
- [ ] 实现生成工作任务流功能
- [ ] 添加工作任务流概览显示

**文件：**
- `frontend/src/pages/Iterations/List.tsx`（更新）
- `frontend/src/pages/Iterations/Detail.tsx`（更新或新建）

#### 8.2 DAG图可视化组件

**任务清单：**
- [ ] 安装react-flow依赖
- [ ] 创建WorkflowDAG组件
- [ ] 实现节点渲染（显示任务信息）
- [ ] 实现边渲染（显示依赖关系）
- [ ] 实现节点点击事件
- [ ] 实现拖拽、缩放功能

**文件：**
- `frontend/src/components/WorkflowDAG/index.tsx`
- `frontend/src/components/WorkflowDAG/types.ts`
- `frontend/src/components/WorkflowDAG/utils.ts`

#### 8.3 工作任务列表页面

**任务清单：**
- [ ] 创建工作任务列表页面
- [ ] 实现任务列表展示
- [ ] 实现任务筛选（按迭代、类型、状态、执行人）
- [ ] 实现任务分配功能
- [ ] 实现任务操作（开始、完成）

**文件：**
- `frontend/src/pages/WorkTasks/List.tsx`

#### 8.4 任务详情页面

**任务清单：**
- [ ] 创建任务详情页面
- [ ] 显示任务基本信息
- [ ] 显示任务依赖关系
- [ ] 显示子任务列表
- [ ] 实现子任务创建和管理

**文件：**
- `frontend/src/pages/WorkTasks/Detail.tsx`

#### 8.5 我的任务页面

**任务清单：**
- [ ] 创建我的任务页面
- [ ] 显示分配给当前用户的任务
- [ ] 实现任务操作（开始、完成）
- [ ] 实现子任务创建和管理
- [ ] 显示任务通知

**文件：**
- `frontend/src/pages/WorkTasks/MyTasks.tsx`

---

### 阶段九：测试与优化（预计1-2天）

#### 9.1 功能测试

**任务清单：**
- [ ] 测试DAG图生成
- [ ] 测试任务分配和执行
- [ ] 测试依赖关系检查
- [ ] 测试子任务管理
- [ ] 测试通知功能

#### 9.2 性能优化

**任务清单：**
- [ ] DAG图查询优化
- [ ] 通知批量发送优化
- [ ] 前端DAG图渲染优化

#### 9.3 用户体验优化

**任务清单：**
- [ ] DAG图交互优化
- [ ] 通知提醒优化
- [ ] 错误提示优化

---

## 二、详细实现步骤

### 步骤1：数据库设计（优先级：P0）

**时间估算：** 2-3小时

**具体任务：**
1. 设计work_tasks表结构
2. 设计work_task_dependencies表结构
3. 设计work_subtasks表结构
4. 设计work_task_notifications表结构
5. 编写SQL创建脚本
6. 编写数据库迁移脚本

**验收标准：**
- 所有表结构设计合理
- 索引设计合理
- 外键关系正确
- 迁移脚本可执行

---

### 步骤2：领域模型实现（优先级：P0）

**时间估算：** 3-4小时

**具体任务：**
1. 创建WorkTask聚合根
   - 定义字段
   - 实现领域行为（assignTo, start, complete, canStart）
2. 创建WorkSubtask值对象
3. 创建TaskType枚举
4. 创建WorkTaskDependency值对象

**验收标准：**
- 领域模型符合DDD原则
- 领域行为封装完整
- 业务规则验证正确

---

### 步骤3：基础设施层实现（优先级：P0）

**时间估算：** 4-5小时

**具体任务：**
1. 创建实体类（Entity）
2. 创建Mapper接口
3. 创建Repository接口和实现
4. 实现Entity到Domain的转换

**验收标准：**
- 实体类字段完整
- Repository方法完整
- 转换逻辑正确

---

### 步骤4：DAG配置和生成服务（优先级：P0）

**时间估算：** 6-8小时

**具体任务：**
1. 创建WorkTaskDAGConfig配置类
   - 定义任务类型配置
   - 定义依赖关系配置
2. 创建WorkTaskDAGService
   - 实现buildDAG()：构建DAG图
   - 实现generateWorkflow()：生成工作任务流
   - 实现validateDAG()：验证DAG图
3. 创建TaskTimelineCalculator
   - 实现时间计算逻辑
   - 实现关键路径计算

**验收标准：**
- DAG图生成正确
- 依赖关系设置正确
- 时间计算准确
- 无环验证通过

---

### 步骤5：任务管理服务（优先级：P0）

**时间估算：** 6-8小时

**具体任务：**
1. 创建WorkTaskService
   - 实现任务CRUD
   - 实现任务分配
   - 实现任务状态流转
   - 实现依赖检查
2. 创建WorkTaskQueryService
   - 实现任务查询
   - 实现DAG图数据查询
3. 创建WorkSubtaskService
   - 实现子任务CRUD
   - 实现子任务状态管理

**验收标准：**
- 任务创建、分配、执行功能正常
- 依赖关系检查正确
- 子任务管理功能完整

---

### 步骤6：通知服务（优先级：P1）

**时间估算：** 4-5小时

**具体任务：**
1. 创建WorkTaskNotificationService
   - 实现通知调度
   - 实现通知发送
2. 创建TaskNotificationScheduler
   - 实现定时任务
   - 实现通知扫描和发送

**验收标准：**
- 通知记录创建正确
- 定时任务执行正常
- 通知发送成功

---

### 步骤7：REST接口实现（优先级：P0）

**时间估算：** 4-5小时

**具体任务：**
1. 创建WorkTaskController
2. 创建WorkSubtaskController
3. 更新IterationController

**验收标准：**
- 所有接口定义正确
- 请求/响应格式正确
- 参数验证完整

---

### 步骤8：前端类型和API（优先级：P0）

**时间估算：** 2-3小时

**具体任务：**
1. 创建类型定义
2. 创建API客户端
3. 创建Hooks

**验收标准：**
- 类型定义完整
- API调用正确
- Hooks功能正常

---

### 步骤9：前端页面实现（优先级：P0）

**时间估算：** 12-16小时

**具体任务：**
1. 更新迭代管理页面
2. 创建DAG图可视化组件
3. 创建工作任务列表页面
4. 创建任务详情页面
5. 创建我的任务页面

**验收标准：**
- 页面功能完整
- DAG图可视化正确
- 交互流畅
- 用户体验良好

---

## 三、关键技术实现细节

### 3.1 DAG图生成算法

**算法步骤：**
1. 获取迭代关联的所有需求
2. 根据DAG配置，为每个需求生成一套标准任务
3. 设置任务依赖关系
4. 计算任务时间线（基于迭代开始时间和任务预估时长）
5. 验证DAG图（检查是否有环）

**伪代码：**
```java
public List<WorkTask> generateWorkflow(Long iterationId) {
    // 1. 获取迭代信息
    Iteration iteration = iterationRepository.findById(iterationId);
    
    // 2. 获取迭代关联的需求
    List<Requirement> requirements = requirementRepository.findByIterationId(iterationId);
    
    // 3. 生成任务列表
    List<WorkTask> tasks = new ArrayList<>();
    for (Requirement req : requirements) {
        // 为每个需求生成标准任务流
        List<WorkTask> reqTasks = generateStandardTaskFlow(req, iteration);
        tasks.addAll(reqTasks);
    }
    
    // 4. 设置依赖关系
    setDependencies(tasks);
    
    // 5. 计算时间线
    calculateTimeline(tasks, iteration.getStartDate());
    
    // 6. 保存任务
    tasks.forEach(task -> workTaskRepository.save(task));
    
    return tasks;
}
```

### 3.2 时间计算算法

**算法步骤：**
1. 拓扑排序，确定任务执行顺序
2. 计算最早开始时间（ES）：从前往后计算
3. 计算最晚开始时间（LS）：从后往前计算
4. 计算浮动时间：LS - ES

**伪代码：**
```java
public void calculateTimeline(List<WorkTask> tasks, LocalDate iterationStartDate) {
    // 1. 拓扑排序
    List<WorkTask> sortedTasks = topologicalSort(tasks);
    
    // 2. 计算最早开始时间（ES）
    LocalDateTime currentTime = iterationStartDate.atStartOfDay();
    for (WorkTask task : sortedTasks) {
        LocalDateTime earliestStart = getEarliestStartTime(task, currentTime);
        task.setPlannedStartTime(earliestStart);
        task.setPlannedEndTime(earliestStart.plusHours(task.getEstimatedDuration()));
        currentTime = task.getPlannedEndTime();
    }
    
    // 3. 计算最晚开始时间（LS）和浮动时间
    // 从后往前计算
    LocalDateTime projectEndTime = getProjectEndTime(tasks);
    for (int i = sortedTasks.size() - 1; i >= 0; i--) {
        WorkTask task = sortedTasks.get(i);
        LocalDateTime latestStart = getLatestStartTime(task, projectEndTime);
        // 浮动时间 = latestStart - earliestStart
    }
}
```

### 3.3 依赖检查算法

**算法步骤：**
1. 查询任务的所有依赖任务
2. 检查所有依赖任务是否已完成
3. 如果所有依赖任务都完成，任务可以开始
4. 如果任务可以开始，自动更新状态为"assigned"

**伪代码：**
```java
public boolean canStart(Long taskId) {
    WorkTask task = workTaskRepository.findById(taskId);
    List<Long> dependencyTaskIds = getDependencyTaskIds(taskId);
    
    for (Long depTaskId : dependencyTaskIds) {
        WorkTask depTask = workTaskRepository.findById(depTaskId);
        if (!"completed".equals(depTask.getStatus())) {
            return false;
        }
    }
    
    return true;
}
```

### 3.4 通知调度算法

**算法步骤：**
1. 任务创建时，创建通知记录
2. 计算通知时间：
   - 提醒通知：planned_start_time - 24小时
   - 开始通知：planned_start_time
   - 逾期通知：planned_end_time + 1天
3. 定时任务扫描待发送的通知
4. 发送通知并更新通知记录状态

**伪代码：**
```java
public void scheduleNotifications(Long taskId) {
    WorkTask task = workTaskRepository.findById(taskId);
    
    // 创建提醒通知
    WorkTaskNotification reminder = new WorkTaskNotification();
    reminder.setTaskId(taskId);
    reminder.setNotificationType("reminder");
    reminder.setNotificationTime(task.getPlannedStartTime().minusHours(24));
    reminder.setRecipientId(task.getAssigneeId());
    notificationRepository.save(reminder);
    
    // 创建开始通知
    WorkTaskNotification start = new WorkTaskNotification();
    start.setTaskId(taskId);
    start.setNotificationType("start");
    start.setNotificationTime(task.getPlannedStartTime());
    start.setRecipientId(task.getAssigneeId());
    notificationRepository.save(start);
    
    // 创建逾期通知
    WorkTaskNotification overdue = new WorkTaskNotification();
    overdue.setTaskId(taskId);
    overdue.setNotificationType("overdue");
    overdue.setNotificationTime(task.getPlannedEndTime().plusDays(1));
    overdue.setRecipientId(task.getAssigneeId());
    notificationRepository.save(overdue);
}
```

---

## 四、前端DAG图可视化实现

### 4.1 技术选型

**推荐：react-flow**
- React专用，与项目技术栈匹配
- 功能强大，支持自定义节点和边
- 性能良好，支持大量节点
- 社区活跃，文档完善

**安装：**
```bash
npm install reactflow
```

### 4.2 组件设计

**WorkflowDAG组件结构：**
```typescript
<WorkflowDAG>
  <ReactFlow>
    <Nodes>
      <TaskNode /> // 自定义任务节点
    </Nodes>
    <Edges>
      <TaskEdge /> // 自定义依赖边
    </Edges>
  </ReactFlow>
  <TaskDetailPanel /> // 任务详情面板
</WorkflowDAG>
```

**节点设计：**
- 显示任务类型图标
- 显示任务标题
- 显示执行人
- 显示时间范围
- 显示状态（颜色区分）
- 支持点击查看详情

**边设计：**
- 显示依赖类型
- 支持hover显示依赖信息

---

## 五、实施时间表

### Week 1

**Day 1-2：数据库和领域模型**
- 完成数据库设计
- 完成领域模型实现
- 完成基础设施层实现

**Day 3-4：DAG图生成服务**
- 完成DAG配置
- 完成DAG图生成服务
- 完成时间计算服务

**Day 5：任务管理服务**
- 完成任务CRUD服务
- 完成依赖关系管理

### Week 2

**Day 1-2：通知服务和接口**
- 完成通知服务
- 完成定时任务
- 完成REST接口

**Day 3-4：前端实现**
- 完成类型定义和API
- 完成DAG图可视化组件
- 完成工作任务列表页面

**Day 5：测试和优化**
- 功能测试
- 性能优化
- 用户体验优化

---

## 六、风险与应对

### 6.1 技术风险

| 风险 | 影响 | 应对措施 |
|------|------|---------|
| DAG图复杂度高 | 中 | 使用成熟的图算法库，充分测试 |
| 时间计算复杂 | 中 | 简化时间计算逻辑，先实现基础版本 |
| 前端DAG图性能 | 低 | 使用react-flow，支持大量节点优化 |

### 6.2 业务风险

| 风险 | 影响 | 应对措施 |
|------|------|---------|
| DAG图配置不灵活 | 中 | 支持配置化，后续可扩展 |
| 通知过多 | 低 | 支持通知开关，用户可配置 |

---

## 七、验收标准

### 7.1 功能验收

- [ ] 迭代可以指定负责人
- [ ] 迭代可以关联需求
- [ ] 可以基于迭代需求生成工作任务流DAG图
- [ ] 任务可以分配给执行人
- [ ] 执行人可以创建子任务
- [ ] 任务依赖关系正确
- [ ] 任务时间计算正确
- [ ] 通知功能正常

### 7.2 性能验收

- [ ] DAG图生成时间 < 2秒（100个任务以内）
- [ ] 任务查询响应时间 < 500ms
- [ ] 前端DAG图渲染流畅（100个节点以内）

### 7.3 用户体验验收

- [ ] DAG图可视化清晰
- [ ] 任务操作便捷
- [ ] 通知及时准确

---

**规划完成时间：** 2024-01-XX
**规划人员：** AI Assistant
**审核状态：** 待审核

