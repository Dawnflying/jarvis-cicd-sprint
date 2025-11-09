# 研发项目管理工具 · 前端项目

本目录包含研发项目管理工具的前端代码，使用 **React 18 + TypeScript + Ant Design + Zustand + React Query + Vite** 实现。

## 📦 目录结构

```
frontend/
├── public/                  # 静态资源
├── src/
│   ├── api/                 # API 封装（与后端领域模型保持一致）
│   ├── assets/              # 全局样式与资源
│   ├── components/          # 布局组件、通用组件
│   ├── hooks/               # 自定义数据 Hooks（React Query）
│   ├── pages/               # 业务页面（工作台、迭代、需求、评审、发布、统计）
│   ├── router/              # 路由配置（含权限校验）
│   ├── store/               # Zustand 状态管理（认证、迭代等）
│   ├── types/               # 领域模型类型定义（User、Iteration、Requirement…）
│   └── utils/               # 工具函数、常量
├── index.html               # Vite 入口模版
├── package.json             # 项目依赖与脚本
├── tsconfig*.json           # TypeScript 配置
└── vite.config.ts           # Vite 配置
```

## 🚀 快速开始

> ⚠️ 如网络受限，`npm` 安装步骤可能无法执行，请在可联网环境中安装依赖后再执行脚本。

```bash
# 进入前端目录
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产包
npm run build
```

启动成功后访问：http://localhost:5173

## 🔐 认证流程

- 登录接口：`POST /auth/login`
- 当前用户：`GET /auth/current`
- 前端使用 `Zustand` 持久化 token，并在 `axios` 拦截器中自动携带 `Authorization` 头
- 未认证访问受保护路由时自动跳转登录页

## 🌐 API 模块

- `src/api/auth.ts`：登录、当前用户
- `src/api/iteration.ts`：迭代列表、详情、状态更新
- `src/api/requirement.ts`：需求列表、详情、状态流转
- `src/api/review.ts`：评审列表
- `src/api/release.ts`：发布计划列表

所有接口响应类型遵循后端 `Result` 规范。

## 🧱 领域模型映射

前端 `src/types` 下的类型严格对齐后端领域模型：

- `types/user.ts` ↔ `domain.user.model.User`
- `types/iteration.ts` ↔ `domain.iteration.model.Iteration`
- `types/requirement.ts` ↔ `domain.requirement.model.Requirement`
- `types/review.ts` ↔ 评审领域实体

枚举/状态常量集中在 `utils/constants.ts`，确保前后端状态一致。

## 🗺️ 页面说明

| 页面                     | 路由              | 功能概述                         |
|--------------------------|-------------------|----------------------------------|
| 登录页                   | `/login`          | 账号登录                         |
| 工作台（Dashboard）      | `/dashboard`      | 迭代/需求统计、待办列表          |
| 迭代列表/详情            | `/iterations`     | 迭代跟踪、状态、需求关联         |
| 需求列表/详情            | `/requirements`   | 需求筛选、查看详情               |
| 评审列表                 | `/reviews`        | 查看评审计划与状态               |
| 发布计划                 | `/release`        | Week1/Week2 发布计划             |
| 数据统计                 | `/statistics`     | 关键业务指标（占位示例）         |

## ⚙️ 环境变量

- `VITE_API_BASE_URL`：后端 API 地址（默认 /api，走同域代理）
- `VITE_WS_URL`：WebSocket 地址（默认 /api/ws）
- `VITE_BACKEND_ORIGIN`：Vite 开发代理目标（默认 http://localhost:8080）

### 同时启动前后端

```bash
./start.sh
```

开发模式下，Vite 会将 `/api` 请求代理到 `VITE_BACKEND_ORIGIN` 指定的地址，避免本地 CORS 问题。

> 可在 `.env.development`