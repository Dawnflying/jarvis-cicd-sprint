# 研发项目管理工具 - API接口设计

## 目录
1. [接口规范](#接口规范)
2. [用户与权限](#用户与权限)
3. [迭代管理](#迭代管理)
4. [需求管理](#需求管理)
5. [评审管理](#评审管理)
6. [设计管理](#设计管理)
7. [测试管理](#测试管理)
8. [代码分支管理](#代码分支管理)
9. [发布管理](#发布管理)
10. [复盘管理](#复盘管理)
11. [通知管理](#通知管理)
12. [数据统计](#数据统计)

---

## 接口规范

### 基础信息
- **Base URL**: `https://api.pm.company.com/v1`
- **认证方式**: JWT Token (Bearer Authentication)
- **请求格式**: JSON
- **响应格式**: JSON
- **字符编码**: UTF-8

### 通用响应格式

```json
{
  "code": 0,                    // 0表示成功，其他表示错误
  "message": "success",         // 提示信息
  "data": {},                   // 响应数据
  "timestamp": 1704096000000    // 时间戳
}
```

### 错误码定义

| 错误码 | 说明 |
|-------|------|
| 0 | 成功 |
| 1000 | 参数错误 |
| 1001 | 认证失败 |
| 1002 | 权限不足 |
| 2000 | 业务逻辑错误 |
| 3000 | 数据不存在 |
| 5000 | 服务器错误 |

### 分页参数

```
GET /api/resource?page=1&size=20&sort=created_at&order=desc
```

### 分页响应格式

```json
{
  "code": 0,
  "data": {
    "items": [],
    "pagination": {
      "page": 1,
      "size": 20,
      "total": 100,
      "totalPages": 5
    }
  }
}
```

---

## 1. 用户与权限

### 1.1 用户登录

**接口**: `POST /auth/login`

**请求参数**:
```json
{
  "username": "zhangsan",
  "password": "password123"
}
```

**响应**:
```json
{
  "code": 0,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "id": 1,
      "username": "zhangsan",
      "realName": "张三",
      "email": "zhangsan@company.com",
      "roles": ["DEVELOPER"],
      "avatar": "https://..."
    }
  }
}
```

### 1.2 获取当前用户信息

**接口**: `GET /auth/current`

**响应**:
```json
{
  "code": 0,
  "data": {
    "id": 1,
    "username": "zhangsan",
    "realName": "张三",
    "department": "研发部",
    "roles": ["DEVELOPER"],
    "permissions": ["requirement:view", "requirement:create"]
  }
}
```

### 1.3 获取用户列表

**接口**: `GET /users`

**查询参数**:
- `department`: 部门筛选
- `role`: 角色筛选
- `keyword`: 关键词搜索（姓名、用户名）

**响应**: 分页数据

---

## 2. 迭代管理

### 2.1 创建迭代

**接口**: `POST /iterations`

**请求参数**:
```json
{
  "iterationName": "2024年第1个迭代",
  "startDate": "2024-01-01",
  "endDate": "2024-01-14",
  "week1ReleaseDate": "2024-01-07",
  "week2ReleaseDate": "2024-01-14",
  "ownerId": 1,
  "description": "新年第一个迭代",
  "goals": "完成核心功能开发"
}
```

**响应**:
```json
{
  "code": 0,
  "data": {
    "id": 1,
    "iterationNumber": "SPRINT-2024-01",
    "iterationName": "2024年第1个迭代",
    "status": "planning",
    "startDate": "2024-01-01",
    "endDate": "2024-01-14"
  }
}
```

### 2.2 获取迭代列表

**接口**: `GET /iterations`

**查询参数**:
- `status`: 状态筛选 (planning/active/released/retrospective)
- `year`: 年份筛选
- `page`: 页码
- `size`: 每页数量

### 2.3 获取迭代详情

**接口**: `GET /iterations/:id`

**响应**:
```json
{
  "code": 0,
  "data": {
    "id": 1,
    "iterationNumber": "SPRINT-2024-01",
    "iterationName": "2024年第1个迭代",
    "startDate": "2024-01-01",
    "endDate": "2024-01-14",
    "status": "active",
    "owner": {
      "id": 1,
      "realName": "张三"
    },
    "statistics": {
      "totalRequirements": 15,
      "completedRequirements": 8,
      "progress": 53.33
    }
  }
}
```

### 2.4 更新迭代状态

**接口**: `PUT /iterations/:id/status`

**请求参数**:
```json
{
  "status": "active",
  "comment": "开始迭代"
}
```

---

## 3. 需求管理

### 3.1 创建需求

**接口**: `POST /requirements`

**请求参数**:
```json
{
  "title": "用户登录功能优化",
  "description": "优化用户登录体验，支持手机号登录",
  "type": "feature",              // feature/hotfix/small_feature
  "priority": "P1",
  "iterationId": 1,
  "productManagerId": 2,
  "devLeaderId": 3,
  "testerId": 4,
  "estimatedWorkload": 5.0,
  "prdUrl": "https://docs.company.com/prd/001",
  "acceptanceCriteria": "1. 支持手机号登录\n2. 验证码功能正常",
  "businessValue": "high",
  "technicalComplexity": "medium",
  "tags": ["登录", "优化"]
}
```

**响应**:
```json
{
  "code": 0,
  "data": {
    "id": 1,
    "reqNumber": "REQ-2024-001",
    "title": "用户登录功能优化",
    "status": "draft",
    "createdAt": "2024-01-01T10:00:00Z"
  }
}
```

### 3.2 获取需求列表

**接口**: `GET /requirements`

**查询参数**:
- `iterationId`: 迭代ID
- `status`: 状态筛选
- `type`: 类型筛选
- `priority`: 优先级筛选
- `productManagerId`: 产品经理筛选
- `devLeaderId`: 开发负责人筛选
- `keyword`: 关键词搜索
- `page`: 页码
- `size`: 每页数量

**响应**: 分页数据

### 3.3 获取需求详情

**接口**: `GET /requirements/:id`

**响应**:
```json
{
  "code": 0,
  "data": {
    "id": 1,
    "reqNumber": "REQ-2024-001",
    "title": "用户登录功能优化",
    "description": "...",
    "type": "feature",
    "priority": "P1",
    "status": "ui_design",
    "iteration": {
      "id": 1,
      "iterationName": "2024年第1个迭代"
    },
    "productManager": {
      "id": 2,
      "realName": "李四"
    },
    "devLeader": {
      "id": 3,
      "realName": "王五"
    },
    "tester": {
      "id": 4,
      "realName": "赵六"
    },
    "estimatedWorkload": 5.0,
    "actualWorkload": null,
    "statusHistory": [
      {
        "fromStatus": "draft",
        "toStatus": "pending_review",
        "operator": "张三",
        "createdAt": "2024-01-02T09:00:00Z"
      }
    ],
    "attachments": [],
    "comments": [],
    "relatedBranch": {
      "id": 1,
      "branchName": "feature/REQ-2024-001"
    },
    "createdAt": "2024-01-01T10:00:00Z",
    "updatedAt": "2024-01-02T09:00:00Z"
  }
}
```

### 3.4 更新需求

**接口**: `PUT /requirements/:id`

### 3.5 更新需求状态

**接口**: `PUT /requirements/:id/status`

**请求参数**:
```json
{
  "status": "pending_review",
  "comment": "需求已完善，提交评审"
}
```

### 3.6 添加需求评论

**接口**: `POST /requirements/:id/comments`

**请求参数**:
```json
{
  "content": "这个需求是否考虑了移动端适配？",
  "parentCommentId": null        // 如果是回复，填写父评论ID
}
```

### 3.7 上传需求附件

**接口**: `POST /requirements/:id/attachments`

**请求**: multipart/form-data

### 3.8 关注/取消关注需求

**接口**: `POST /requirements/:id/follow`

**请求参数**:
```json
{
  "action": "follow"             // follow/unfollow
}
```

---

## 4. 评审管理

### 4.1 创建评审

**接口**: `POST /reviews`

**请求参数**:
```json
{
  "reviewType": "requirement",    // requirement/ui/outline_design/tech_design/test/release
  "reviewName": "登录功能需求评审",
  "relatedType": "requirement",
  "relatedId": 1,
  "scheduledDate": "2024-01-03T14:00:00Z",
  "meetingRoom": "3楼会议室A",
  "participants": [
    {
      "userId": 2,
      "role": "reviewer",          // reviewer/approver/observer/presenter
      "isRequired": true
    },
    {
      "userId": 3,
      "role": "approver",
      "isRequired": true
    }
  ],
  "reviewMaterials": [
    {
      "name": "PRD文档",
      "url": "https://docs.company.com/prd/001"
    }
  ]
}
```

**响应**:
```json
{
  "code": 0,
  "data": {
    "id": 1,
    "reviewNumber": "REV-2024-001",
    "reviewType": "requirement",
    "reviewName": "登录功能需求评审",
    "status": "scheduled",
    "scheduledDate": "2024-01-03T14:00:00Z",
    "meetingUrl": "https://feishu.cn/meetings/xxx",
    "feishuEventId": "evt_xxx"
  }
}
```

### 4.2 获取评审列表

**接口**: `GET /reviews`

**查询参数**:
- `reviewType`: 评审类型
- `status`: 状态筛选
- `startDate`: 开始日期
- `endDate`: 结束日期
- `participantId`: 参与人ID

### 4.3 获取评审详情

**接口**: `GET /reviews/:id`

**响应**:
```json
{
  "code": 0,
  "data": {
    "id": 1,
    "reviewNumber": "REV-2024-001",
    "reviewType": "requirement",
    "reviewName": "登录功能需求评审",
    "status": "in_progress",
    "scheduledDate": "2024-01-03T14:00:00Z",
    "actualStartTime": "2024-01-03T14:05:00Z",
    "meetingRoom": "3楼会议室A",
    "meetingUrl": "https://feishu.cn/meetings/xxx",
    "reviewMaterials": [...],
    "participants": [
      {
        "user": {
          "id": 2,
          "realName": "李四"
        },
        "role": "reviewer",
        "attendanceStatus": "confirmed",
        "vote": "approve",
        "comment": "需求清晰，同意通过"
      }
    ],
    "comments": [
      {
        "id": 1,
        "user": {
          "realName": "张三"
        },
        "commentType": "question",
        "severity": "minor",
        "content": "是否需要考虑国际化？",
        "status": "open",
        "createdAt": "2024-01-03T14:15:00Z"
      }
    ],
    "conclusion": "评审通过，需补充国际化方案",
    "decision": "approve"
  }
}
```

### 4.4 提交评审意见

**接口**: `POST /reviews/:id/vote`

**请求参数**:
```json
{
  "vote": "approve",             // approve/reject/abstain/conditional
  "comment": "需求清晰，同意通过"
}
```

### 4.5 添加评审意见

**接口**: `POST /reviews/:id/comments`

**请求参数**:
```json
{
  "commentType": "question",     // question/suggestion/issue/risk
  "severity": "minor",           // critical/major/minor/trivial
  "content": "是否需要考虑国际化？"
}
```

### 4.6 解决评审意见

**接口**: `PUT /reviews/:reviewId/comments/:commentId/resolve`

**请求参数**:
```json
{
  "resolution": "已补充国际化方案"
}
```

### 4.7 完成评审

**接口**: `POST /reviews/:id/complete`

**请求参数**:
```json
{
  "decision": "approve",         // approve/reject/revision
  "conclusion": "评审通过，需补充国际化方案",
  "nextSteps": "1. 补充国际化方案\n2. 进入UI设计阶段"
}
```

---

## 5. 设计管理

### 5.1 创建UI设计

**接口**: `POST /ui-designs`

**请求参数**:
```json
{
  "requirementId": 1,
  "designTool": "figma",
  "designUrl": "https://figma.com/file/xxx",
  "prototypeUrl": "https://figma.com/proto/xxx",
  "description": "登录页面设计"
}
```

### 5.2 创建技术设计

**接口**: `POST /technical-designs`

**请求参数**:
```json
{
  "requirementId": 1,
  "designType": "outline",       // outline/technical
  "documentUrl": "https://docs.company.com/design/001",
  "architectureDiagramUrl": "https://...",
  "databaseDesignUrl": "https://...",
  "apiDesignUrl": "https://...",
  "techStack": {
    "frontend": ["React", "TypeScript"],
    "backend": ["Spring Boot", "PostgreSQL"]
  },
  "risks": "数据库性能可能成为瓶颈"
}
```

### 5.3 获取设计列表

**接口**: `GET /ui-designs` 或 `GET /technical-designs`

### 5.4 更新设计状态

**接口**: `PUT /ui-designs/:id/status`

---

## 6. 测试管理

### 6.1 创建测试计划

**接口**: `POST /test-plans`

**请求参数**:
```json
{
  "requirementId": 1,
  "testAnalystId": 4,
  "testExecutorId": 4,
  "analysisDocUrl": "https://docs.company.com/test/001",
  "testType": "functional",
  "testEnvironment": "test",
  "startDate": "2024-01-10",
  "endDate": "2024-01-12"
}
```

### 6.2 创建测试用例

**接口**: `POST /test-cases`

**请求参数**:
```json
{
  "testPlanId": 1,
  "caseName": "用户手机号登录-正常流程",
  "caseType": "positive",
  "priority": "P1",
  "preconditions": "1. 用户已注册\n2. 手机号已验证",
  "testSteps": "1. 打开登录页面\n2. 输入手机号\n3. 输入验证码\n4. 点击登录",
  "expectedResult": "成功登录，跳转到首页"
}
```

### 6.3 执行测试用例

**接口**: `PUT /test-cases/:id/execute`

**请求参数**:
```json
{
  "status": "passed",            // passed/failed/blocked
  "executionResult": "测试通过，功能正常",
  "attachments": [...]           // 可选：截图等
}
```

### 6.4 创建Bug

**接口**: `POST /bugs`

**请求参数**:
```json
{
  "requirementId": 1,
  "testCaseId": 5,
  "title": "验证码输入框无法输入",
  "description": "在iOS设备上，验证码输入框无法唤起键盘",
  "severity": "major",
  "priority": "P1",
  "bugType": "functional",
  "environment": "test",
  "stepsToReproduce": "1. 使用iPhone打开登录页\n2. 点击验证码输入框",
  "assigneeId": 3
}
```

### 6.5 更新Bug状态

**接口**: `PUT /bugs/:id/status`

**请求参数**:
```json
{
  "status": "resolved",
  "resolution": "fixed",
  "rootCause": "CSS样式冲突导致输入框被遮挡",
  "fixedInVersion": "1.0.1"
}
```

---

## 7. 代码分支管理

### 7.1 创建分支

**接口**: `POST /code-branches`

**请求参数**:
```json
{
  "branchName": "feature/REQ-2024-001",
  "branchType": "feature",
  "requirementId": 1,
  "repositoryName": "frontend-app",
  "repositoryUrl": "https://gitlab.company.com/frontend/app",
  "baseBranch": "develop"
}
```

### 7.2 创建合并请求

**接口**: `POST /merge-requests`

**请求参数**:
```json
{
  "branchId": 1,
  "sourceBranch": "feature/REQ-2024-001",
  "targetBranch": "develop",
  "title": "用户登录功能优化",
  "description": "# 变更说明\n\n- 新增手机号登录\n- 优化验证码功能",
  "reviewerIds": [5, 6],
  "requiredApprovals": 2
}
```

### 7.3 审查合并请求

**接口**: `POST /merge-requests/:id/review`

**请求参数**:
```json
{
  "action": "approve",           // approve/reject/request_changes
  "comment": "代码质量良好，同意合并"
}
```

### 7.4 添加代码审查意见

**接口**: `POST /merge-requests/:id/comments`

**请求参数**:
```json
{
  "commentType": "suggestion",
  "filePath": "src/components/Login.tsx",
  "lineNumber": 45,
  "content": "建议使用useCallback优化性能"
}
```

### 7.5 合并MR

**接口**: `POST /merge-requests/:id/merge`

**请求参数**:
```json
{
  "deleteSourceBranch": true
}
```

---

## 8. 发布管理

### 8.1 创建发布计划

**接口**: `POST /release-plans`

**请求参数**:
```json
{
  "iterationId": 1,
  "releaseName": "2024-Sprint-01-Week1",
  "releaseType": "week1",
  "plannedDate": "2024-01-07",
  "releaseWindowStart": "2024-01-07T18:00:00Z",
  "releaseWindowEnd": "2024-01-07T22:00:00Z",
  "releaseManagerId": 7,
  "environment": "production",
  "version": "1.0.0",
  "rollbackPlan": "使用上一个稳定版本回滚",
  "riskAssessment": "风险较低，已完成充分测试"
}
```

### 8.2 添加发布项

**接口**: `POST /release-plans/:id/items`

**请求参数**:
```json
{
  "requirementId": 2,
  "branchId": 3,
  "mergeRequestId": 5,
  "itemType": "hotfix",
  "deploymentOrder": 1,
  "notes": "紧急修复登录问题"
}
```

### 8.3 获取发布清单

**接口**: `GET /release-plans/:id/items`

**响应**:
```json
{
  "code": 0,
  "data": {
    "items": [
      {
        "id": 1,
        "requirement": {
          "reqNumber": "REQ-2024-002",
          "title": "修复登录验证码问题"
        },
        "itemType": "hotfix",
        "itemStatus": "ready",
        "deploymentOrder": 1,
        "branch": {
          "branchName": "hotfix/REQ-2024-002",
          "status": "merged"
        },
        "mergeRequest": {
          "mrNumber": "MR-2024-005",
          "status": "merged"
        }
      }
    ]
  }
}
```

### 8.4 检查发布清单

**接口**: `POST /release-plans/:id/checklist/check`

**请求参数**:
```json
{
  "checklistId": 1,
  "isChecked": true,
  "comment": "代码审查已完成"
}
```

### 8.5 发起发布方案评审

**接口**: `POST /release-plans/:id/review`

**请求参数**:
```json
{
  "reviewName": "2024-Sprint-01-Week1发布方案评审",
  "scheduledDate": "2024-01-06T15:00:00Z",
  "participants": [...]
}
```

### 8.6 执行发布

**接口**: `POST /release-plans/:id/execute`

**请求参数**:
```json
{
  "actualDate": "2024-01-07",
  "buildNumber": "20240107.1"
}
```

### 8.7 更新发布状态

**接口**: `PUT /release-plans/:id/status`

**请求参数**:
```json
{
  "status": "completed",         // releasing/completed/failed/rollback
  "releaseNotes": "# 发布内容\n\n- 修复登录验证码问题\n- 优化页面加载速度"
}
```

### 8.8 添加发布日志

**接口**: `POST /release-plans/:id/logs`

**请求参数**:
```json
{
  "logType": "info",
  "operation": "数据库脚本执行",
  "message": "成功执行5个数据库升级脚本"
}
```

---

## 9. 复盘管理

### 9.1 创建复盘

**接口**: `POST /retrospectives`

**请求参数**:
```json
{
  "iterationId": 1,
  "meetingDate": "2024-01-15T14:00:00Z",
  "facilitatorId": 1,
  "participantIds": [1, 2, 3, 4, 5]
}
```

### 9.2 添加复盘项

**接口**: `POST /retrospectives/:id/items`

**请求参数**:
```json
{
  "itemType": "good",            // good/improve/action
  "category": "collaboration",
  "content": "团队协作效率明显提升",
  "ownerId": null                // 仅行动项需要
}
```

或者添加行动项:
```json
{
  "itemType": "action",
  "category": "process",
  "content": "优化需求评审流程，减少评审时间",
  "ownerId": 2,
  "priority": "P1",
  "dueDate": "2024-01-22"
}
```

### 9.3 为复盘项投票

**接口**: `POST /retrospectives/:id/items/:itemId/vote`

### 9.4 更新行动项状态

**接口**: `PUT /retrospectives/:id/items/:itemId/status`

**请求参数**:
```json
{
  "status": "done"
}
```

### 9.5 完成复盘

**接口**: `POST /retrospectives/:id/complete`

**请求参数**:
```json
{
  "summary": "本迭代整体表现良好，需求完成率达80%...",
  "metricsData": {
    "requirementCompletionRate": 0.8,
    "bugDensity": 0.5,
    "releaseSuccessRate": 1.0
  }
}
```

---

## 10. 通知管理

### 10.1 获取通知列表

**接口**: `GET /notifications`

**查询参数**:
- `status`: 状态筛选 (unread/read)
- `startDate`: 开始日期
- `endDate`: 结束日期

**响应**:
```json
{
  "code": 0,
  "data": {
    "items": [
      {
        "id": 1,
        "eventType": "review.scheduled",
        "title": "评审提醒",
        "content": "您有一个评审会议将在1小时后开始",
        "relatedType": "review",
        "relatedId": 1,
        "status": "unread",
        "createdAt": "2024-01-03T13:00:00Z"
      }
    ]
  }
}
```

### 10.2 标记通知为已读

**接口**: `PUT /notifications/:id/read`

### 10.3 批量标记为已读

**接口**: `POST /notifications/read-all`

### 10.4 获取通知偏好设置

**接口**: `GET /notification-preferences`

**响应**:
```json
{
  "code": 0,
  "data": [
    {
      "eventType": "requirement.created",
      "channel": "feishu",
      "isEnabled": true,
      "quietHoursStart": "22:00:00",
      "quietHoursEnd": "08:00:00"
    }
  ]
}
```

### 10.5 更新通知偏好

**接口**: `PUT /notification-preferences`

**请求参数**:
```json
{
  "preferences": [
    {
      "eventType": "review.reminder",
      "channel": "feishu",
      "isEnabled": true
    }
  ]
}
```

---

## 11. 数据统计

### 11.1 获取迭代统计数据

**接口**: `GET /statistics/iterations/:id`

**响应**:
```json
{
  "code": 0,
  "data": {
    "iterationId": 1,
    "iterationName": "2024年第1个迭代",
    "requirements": {
      "total": 15,
      "byType": {
        "feature": 10,
        "hotfix": 3,
        "smallFeature": 2
      },
      "byStatus": {
        "released": 8,
        "testing": 4,
        "developing": 3
      },
      "completionRate": 0.53
    },
    "workload": {
      "estimated": 75.0,
      "actual": 82.5,
      "variance": 7.5
    },
    "quality": {
      "totalBugs": 12,
      "criticalBugs": 1,
      "bugDensity": 0.8,
      "resolvedBugs": 10
    },
    "velocity": {
      "storyPoints": 45,
      "completedPoints": 38
    }
  }
}
```

### 11.2 获取团队统计数据

**接口**: `GET /statistics/team`

**查询参数**:
- `startDate`: 开始日期
- `endDate`: 结束日期

**响应**:
```json
{
  "code": 0,
  "data": {
    "totalMembers": 60,
    "activeMembers": 58,
    "workloadDistribution": [
      {
        "userId": 1,
        "realName": "张三",
        "role": "DEVELOPER",
        "totalWorkload": 25.5,
        "completedTasks": 12
      }
    ],
    "efficiency": {
      "averageCompletionTime": 3.5,
      "onTimeDeliveryRate": 0.85
    }
  }
}
```

### 11.3 获取发布统计数据

**接口**: `GET /statistics/releases`

**查询参数**:
- `year`: 年份
- `quarter`: 季度

**响应**:
```json
{
  "code": 0,
  "data": {
    "totalReleases": 24,
    "successfulReleases": 23,
    "failedReleases": 1,
    "successRate": 0.96,
    "averageReleaseTime": "45分钟",
    "rollbackCount": 1,
    "releaseFrequency": {
      "week1": 12,
      "week2": 12
    },
    "timeline": [
      {
        "date": "2024-01-07",
        "releaseName": "2024-Sprint-01-Week1",
        "status": "completed",
        "itemsCount": 5
      }
    ]
  }
}
```

### 11.4 获取质量统计数据

**接口**: `GET /statistics/quality`

**响应**:
```json
{
  "code": 0,
  "data": {
    "bugs": {
      "total": 145,
      "bySeverity": {
        "critical": 5,
        "major": 25,
        "minor": 80,
        "trivial": 35
      },
      "byStatus": {
        "open": 12,
        "resolved": 120,
        "closed": 13
      },
      "averageResolutionTime": "2.3天"
    },
    "testCoverage": {
      "unitTest": 0.75,
      "integrationTest": 0.60,
      "e2eTest": 0.40
    },
    "codeReview": {
      "totalMRs": 150,
      "averageReviewTime": "4小时",
      "approvalRate": 0.92
    }
  }
}
```

### 11.5 获取个人工作台数据

**接口**: `GET /statistics/my-workspace`

**响应**:
```json
{
  "code": 0,
  "data": {
    "pendingTasks": {
      "requirementsToReview": 3,
      "reviewsToAttend": 2,
      "bugsToFix": 5,
      "mrToReview": 4
    },
    "myRequirements": {
      "total": 8,
      "inProgress": 5,
      "completed": 3
    },
    "upcomingEvents": [
      {
        "type": "review",
        "title": "登录功能技术评审",
        "scheduledDate": "2024-01-03T14:00:00Z"
      }
    ],
    "recentActivities": [
      {
        "type": "requirement.status_changed",
        "title": "REQ-2024-001状态变更",
        "description": "从开发中变更为测试中",
        "createdAt": "2024-01-03T10:30:00Z"
      }
    ]
  }
}
```

---

## 12. WebSocket实时通知

### 12.1 连接

**Endpoint**: `wss://api.pm.company.com/v1/ws`

**连接参数**: 
```
token=<JWT_TOKEN>
```

### 12.2 消息格式

**服务端推送**:
```json
{
  "type": "notification",
  "data": {
    "eventType": "requirement.status_changed",
    "title": "需求状态变更",
    "content": "REQ-2024-001已进入测试阶段",
    "relatedType": "requirement",
    "relatedId": 1,
    "timestamp": 1704096000000
  }
}
```

**客户端心跳**:
```json
{
  "type": "ping",
  "timestamp": 1704096000000
}
```

**服务端心跳响应**:
```json
{
  "type": "pong",
  "timestamp": 1704096000000
}
```

---

## 13. 文件上传

### 13.1 上传文件

**接口**: `POST /files/upload`

**请求**: multipart/form-data

**响应**:
```json
{
  "code": 0,
  "data": {
    "fileUrl": "https://cdn.company.com/files/xxx.pdf",
    "fileName": "PRD文档.pdf",
    "fileSize": 1024000,
    "fileType": "application/pdf"
  }
}
```

---

## 附录：飞书回调接口

### A.1 飞书事件回调

**接口**: `POST /webhooks/feishu/events`

**请求头**:
```
X-Lark-Request-Timestamp
X-Lark-Request-Nonce
X-Lark-Signature
```

**请求体**:
```json
{
  "schema": "2.0",
  "header": {
    "event_id": "xxx",
    "event_type": "meeting.meeting.ended_v1",
    "app_id": "xxx",
    "tenant_key": "xxx"
  },
  "event": {
    "meeting": {
      "id": "xxx",
      "end_time": "1704096000"
    }
  }
}
```

**处理逻辑**:
- 会议结束事件：自动更新评审状态
- 日历事件变更：同步评审时间
- 用户信息变更：同步用户数据

---

## 总结

本API设计涵盖了研发项目管理工具的核心功能模块，采用RESTful风格设计，支持JWT认证，提供了完整的CRUD操作接口。

**关键特性**：
- 统一的响应格式
- 完善的错误处理
- 支持分页和筛选
- WebSocket实时通知
- 飞书深度集成
- 丰富的统计分析接口
