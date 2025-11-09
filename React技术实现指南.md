# React技术实现指南

## 一、项目结构

```
project-root/
├── public/
│   ├── index.html
│   └── favicon.ico
├── src/
│   ├── api/                    # API接口封装
│   │   ├── request.ts         # Axios封装
│   │   ├── auth.ts            # 认证接口
│   │   ├── requirements.ts    # 需求接口
│   │   ├── reviews.ts         # 评审接口
│   │   └── ...
│   ├── assets/                # 静态资源
│   │   ├── images/
│   │   ├── icons/
│   │   └── styles/
│   ├── components/            # 通用组件
│   │   ├── Layout/
│   │   │   ├── Header.tsx
│   │   │   ├── Sidebar.tsx
│   │   │   └── MainLayout.tsx
│   │   ├── RequirementCard/
│   │   │   ├── index.tsx
│   │   │   └── index.module.css
│   │   ├── ReviewCard/
│   │   ├── StatusTag/
│   │   ├── PriorityBadge/
│   │   └── ...
│   ├── pages/                 # 页面组件
│   │   ├── Dashboard/         # 工作台
│   │   │   ├── index.tsx
│   │   │   ├── components/
│   │   │   └── hooks/
│   │   ├── Iterations/        # 迭代管理
│   │   │   ├── List.tsx
│   │   │   ├── Detail.tsx
│   │   │   ├── Board.tsx
│   │   │   └── components/
│   │   ├── Requirements/      # 需求管理
│   │   │   ├── List.tsx
│   │   │   ├── Detail.tsx
│   │   │   ├── Create.tsx
│   │   │   └── components/
│   │   ├── Reviews/           # 评审管理
│   │   ├── Release/           # 发布管理
│   │   ├── Statistics/        # 数据统计
│   │   └── ...
│   ├── hooks/                 # 自定义Hooks
│   │   ├── useAuth.ts
│   │   ├── useWebSocket.ts
│   │   ├── useNotification.ts
│   │   └── ...
│   ├── store/                 # 状态管理
│   │   ├── authStore.ts
│   │   ├── userStore.ts
│   │   ├── notificationStore.ts
│   │   └── ...
│   ├── types/                 # TypeScript类型定义
│   │   ├── requirement.ts
│   │   ├── review.ts
│   │   ├── user.ts
│   │   └── ...
│   ├── utils/                 # 工具函数
│   │   ├── format.ts
│   │   ├── validation.ts
│   │   ├── constants.ts
│   │   └── ...
│   ├── router/                # 路由配置
│   │   └── index.tsx
│   ├── App.tsx
│   ├── main.tsx
│   └── vite-env.d.ts
├── .env.development
├── .env.production
├── .eslintrc.js
├── .prettierrc
├── tsconfig.json
├── vite.config.ts
└── package.json
```

---

## 二、核心技术实现

### 2.1 状态管理 (Zustand)

**优势**：轻量级、TypeScript友好、无需Provider包裹

```typescript
// src/store/authStore.ts
import { create } from 'zustand';
import { persist } from 'zustand/middleware';

interface User {
  id: number;
  username: string;
  realName: string;
  roles: string[];
  avatar?: string;
}

interface AuthState {
  token: string | null;
  user: User | null;
  isAuthenticated: boolean;
  login: (token: string, user: User) => void;
  logout: () => void;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      token: null,
      user: null,
      isAuthenticated: false,
      login: (token, user) => set({ token, user, isAuthenticated: true }),
      logout: () => set({ token: null, user: null, isAuthenticated: false }),
    }),
    {
      name: 'auth-storage',
    }
  )
);
```

```typescript
// src/store/requirementStore.ts
import { create } from 'zustand';

interface Requirement {
  id: number;
  reqNumber: string;
  title: string;
  status: string;
  // ...更多字段
}

interface RequirementState {
  requirements: Requirement[];
  selectedRequirement: Requirement | null;
  filters: {
    status?: string;
    type?: string;
    iterationId?: number;
  };
  setRequirements: (requirements: Requirement[]) => void;
  selectRequirement: (requirement: Requirement | null) => void;
  updateFilters: (filters: Partial<RequirementState['filters']>) => void;
}

export const useRequirementStore = create<RequirementState>((set) => ({
  requirements: [],
  selectedRequirement: null,
  filters: {},
  setRequirements: (requirements) => set({ requirements }),
  selectRequirement: (requirement) => set({ selectedRequirement: requirement }),
  updateFilters: (filters) =>
    set((state) => ({ filters: { ...state.filters, ...filters } })),
}));
```

### 2.2 数据请求 (React Query + Axios)

```typescript
// src/api/request.ts
import axios from 'axios';
import { useAuthStore } from '@/store/authStore';

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 30000,
});

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    const token = useAuthStore.getState().token;
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    return response.data;
  },
  (error) => {
    if (error.response?.status === 401) {
      useAuthStore.getState().logout();
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default request;
```

```typescript
// src/api/requirements.ts
import request from './request';

export interface RequirementListParams {
  page?: number;
  size?: number;
  status?: string;
  type?: string;
  iterationId?: number;
}

export const requirementAPI = {
  // 获取需求列表
  getList: (params: RequirementListParams) =>
    request.get('/requirements', { params }),

  // 获取需求详情
  getDetail: (id: number) => request.get(`/requirements/${id}`),

  // 创建需求
  create: (data: any) => request.post('/requirements', data),

  // 更新需求
  update: (id: number, data: any) => request.put(`/requirements/${id}`, data),

  // 更新需求状态
  updateStatus: (id: number, status: string, comment?: string) =>
    request.put(`/requirements/${id}/status`, { status, comment }),

  // 添加评论
  addComment: (id: number, content: string, parentCommentId?: number) =>
    request.post(`/requirements/${id}/comments`, { content, parentCommentId }),

  // 关注需求
  follow: (id: number) =>
    request.post(`/requirements/${id}/follow`, { action: 'follow' }),
};
```

```typescript
// src/hooks/useRequirements.ts
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { requirementAPI } from '@/api/requirements';
import { message } from 'antd';

// 获取需求列表
export function useRequirementList(params: any) {
  return useQuery({
    queryKey: ['requirements', params],
    queryFn: () => requirementAPI.getList(params),
  });
}

// 获取需求详情
export function useRequirementDetail(id: number) {
  return useQuery({
    queryKey: ['requirement', id],
    queryFn: () => requirementAPI.getDetail(id),
    enabled: !!id,
  });
}

// 创建需求
export function useCreateRequirement() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: requirementAPI.create,
    onSuccess: () => {
      message.success('需求创建成功');
      queryClient.invalidateQueries({ queryKey: ['requirements'] });
    },
    onError: (error: any) => {
      message.error(error.message || '创建失败');
    },
  });
}

// 更新需求状态
export function useUpdateRequirementStatus() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, status, comment }: any) =>
      requirementAPI.updateStatus(id, status, comment),
    onSuccess: () => {
      message.success('状态更新成功');
      queryClient.invalidateQueries({ queryKey: ['requirements'] });
      queryClient.invalidateQueries({ queryKey: ['requirement'] });
    },
  });
}
```

### 2.3 路由配置

```typescript
// src/router/index.tsx
import { createBrowserRouter, Navigate } from 'react-router-dom';
import MainLayout from '@/components/Layout/MainLayout';
import Dashboard from '@/pages/Dashboard';
import RequirementList from '@/pages/Requirements/List';
import RequirementDetail from '@/pages/Requirements/Detail';
import Login from '@/pages/Login';
import ProtectedRoute from './ProtectedRoute';

const router = createBrowserRouter([
  {
    path: '/login',
    element: <Login />,
  },
  {
    path: '/',
    element: (
      <ProtectedRoute>
        <MainLayout />
      </ProtectedRoute>
    ),
    children: [
      {
        index: true,
        element: <Navigate to="/dashboard" replace />,
      },
      {
        path: 'dashboard',
        element: <Dashboard />,
      },
      {
        path: 'iterations',
        children: [
          { index: true, element: <div>迭代列表</div> },
          { path: ':id', element: <div>迭代详情</div> },
        ],
      },
      {
        path: 'requirements',
        children: [
          { index: true, element: <RequirementList /> },
          { path: ':id', element: <RequirementDetail /> },
          { path: 'create', element: <div>创建需求</div> },
        ],
      },
      {
        path: 'reviews',
        children: [
          { index: true, element: <div>评审列表</div> },
          { path: ':id', element: <div>评审详情</div> },
        ],
      },
      {
        path: 'release',
        children: [
          { index: true, element: <div>发布列表</div> },
          { path: ':id', element: <div>发布详情</div> },
        ],
      },
      {
        path: 'statistics',
        element: <div>数据统计</div>,
      },
    ],
  },
]);

export default router;
```

```typescript
// src/router/ProtectedRoute.tsx
import { Navigate } from 'react-router-dom';
import { useAuthStore } from '@/store/authStore';

export default function ProtectedRoute({
  children,
}: {
  children: React.ReactNode;
}) {
  const isAuthenticated = useAuthStore((state) => state.isAuthenticated);

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  return <>{children}</>;
}
```

### 2.4 WebSocket实时通知

```typescript
// src/hooks/useWebSocket.ts
import { useEffect, useRef } from 'react';
import { useAuthStore } from '@/store/authStore';
import { message } from 'antd';

export function useWebSocket() {
  const wsRef = useRef<WebSocket | null>(null);
  const token = useAuthStore((state) => state.token);

  useEffect(() => {
    if (!token) return;

    const ws = new WebSocket(
      `${import.meta.env.VITE_WS_URL}?token=${token}`
    );

    ws.onopen = () => {
      console.log('WebSocket连接已建立');
    };

    ws.onmessage = (event) => {
      const data = JSON.parse(event.data);

      if (data.type === 'notification') {
        message.info(data.data.title);
        // 可以触发全局通知更新
      }
    };

    ws.onerror = (error) => {
      console.error('WebSocket错误:', error);
    };

    ws.onclose = () => {
      console.log('WebSocket连接已关闭');
    };

    wsRef.current = ws;

    // 心跳
    const heartbeat = setInterval(() => {
      if (ws.readyState === WebSocket.OPEN) {
        ws.send(JSON.stringify({ type: 'ping', timestamp: Date.now() }));
      }
    }, 30000);

    return () => {
      clearInterval(heartbeat);
      ws.close();
    };
  }, [token]);

  return wsRef;
}
```

### 2.5 通用组件示例

```typescript
// src/components/StatusTag/index.tsx
import { Tag } from 'antd';

interface StatusTagProps {
  status: string;
}

const STATUS_CONFIG: Record<
  string,
  { color: string; text: string }
> = {
  draft: { color: 'default', text: '草稿' },
  pending_review: { color: 'orange', text: '待评审' },
  approved: { color: 'green', text: '已通过' },
  ui_design: { color: 'blue', text: 'UI设计中' },
  developing: { color: 'processing', text: '开发中' },
  testing: { color: 'purple', text: '测试中' },
  released: { color: 'success', text: '已发布' },
};

export default function StatusTag({ status }: StatusTagProps) {
  const config = STATUS_CONFIG[status] || {
    color: 'default',
    text: status,
  };

  return <Tag color={config.color}>{config.text}</Tag>;
}
```

```typescript
// src/components/RequirementCard/index.tsx
import { Card, Space, Avatar } from 'antd';
import { useNavigate } from 'react-router-dom';
import StatusTag from '@/components/StatusTag';
import PriorityBadge from '@/components/PriorityBadge';

interface RequirementCardProps {
  requirement: {
    id: number;
    reqNumber: string;
    title: string;
    status: string;
    priority: string;
    type: string;
    assignee?: {
      id: number;
      realName: string;
      avatar?: string;
    };
  };
}

export default function RequirementCard({ requirement }: RequirementCardProps) {
  const navigate = useNavigate();

  return (
    <Card
      hoverable
      onClick={() => navigate(`/requirements/${requirement.id}`)}
      style={{ marginBottom: 16 }}
    >
      <Space direction="vertical" style={{ width: '100%' }} size="small">
        <div>
          <Space>
            <span style={{ fontWeight: 500 }}>{requirement.reqNumber}</span>
            <StatusTag status={requirement.status} />
            <PriorityBadge priority={requirement.priority} />
          </Space>
        </div>

        <div style={{ fontSize: 14 }}>{requirement.title}</div>

        {requirement.assignee && (
          <div>
            <Space>
              <Avatar size="small" src={requirement.assignee.avatar}>
                {requirement.assignee.realName[0]}
              </Avatar>
              <span style={{ fontSize: 12, color: '#666' }}>
                {requirement.assignee.realName}
              </span>
            </Space>
          </div>
        )}
      </Space>
    </Card>
  );
}
```

---

## 三、页面实现示例

### 3.1 需求列表页面

```typescript
// src/pages/Requirements/List.tsx
import { useState } from 'react';
import {
  Card,
  Table,
  Button,
  Space,
  Input,
  Select,
  Tag,
} from 'antd';
import { PlusOutlined, SearchOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { useRequirementList } from '@/hooks/useRequirements';
import StatusTag from '@/components/StatusTag';

export default function RequirementList() {
  const navigate = useNavigate();
  const [params, setParams] = useState({
    page: 1,
    size: 20,
    status: undefined,
    type: undefined,
  });

  const { data, isLoading } = useRequirementList(params);

  const columns = [
    {
      title: '需求编号',
      dataIndex: 'reqNumber',
      key: 'reqNumber',
      width: 150,
    },
    {
      title: '需求标题',
      dataIndex: 'title',
      key: 'title',
      render: (text: string, record: any) => (
        <a onClick={() => navigate(`/requirements/${record.id}`)}>{text}</a>
      ),
    },
    {
      title: '类型',
      dataIndex: 'type',
      key: 'type',
      width: 120,
      render: (type: string) => {
        const typeMap: Record<string, { color: string; text: string }> = {
          feature: { color: 'blue', text: 'Feature' },
          hotfix: { color: 'red', text: 'Hotfix' },
          small_feature: { color: 'green', text: '小功能' },
        };
        const config = typeMap[type];
        return <Tag color={config.color}>{config.text}</Tag>;
      },
    },
    {
      title: '优先级',
      dataIndex: 'priority',
      key: 'priority',
      width: 100,
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      width: 120,
      render: (status: string) => <StatusTag status={status} />,
    },
    {
      title: '产品经理',
      dataIndex: ['productManager', 'realName'],
      key: 'productManager',
      width: 120,
    },
    {
      title: '开发负责人',
      dataIndex: ['devLeader', 'realName'],
      key: 'devLeader',
      width: 120,
    },
    {
      title: '创建时间',
      dataIndex: 'createdAt',
      key: 'createdAt',
      width: 180,
    },
  ];

  return (
    <div>
      <Card>
        <Space style={{ marginBottom: 16 }}>
          <Input
            placeholder="搜索需求"
            prefix={<SearchOutlined />}
            style={{ width: 200 }}
          />
          <Select
            placeholder="状态筛选"
            style={{ width: 150 }}
            allowClear
            onChange={(value) => setParams({ ...params, status: value })}
          >
            <Select.Option value="draft">草稿</Select.Option>
            <Select.Option value="pending_review">待评审</Select.Option>
            <Select.Option value="developing">开发中</Select.Option>
            <Select.Option value="testing">测试中</Select.Option>
          </Select>
          <Select
            placeholder="类型筛选"
            style={{ width: 150 }}
            allowClear
            onChange={(value) => setParams({ ...params, type: value })}
          >
            <Select.Option value="feature">Feature</Select.Option>
            <Select.Option value="hotfix">Hotfix</Select.Option>
            <Select.Option value="small_feature">小功能</Select.Option>
          </Select>
          <Button
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => navigate('/requirements/create')}
          >
            创建需求
          </Button>
        </Space>

        <Table
          columns={columns}
          dataSource={data?.data?.items || []}
          loading={isLoading}
          rowKey="id"
          pagination={{
            current: params.page,
            pageSize: params.size,
            total: data?.data?.pagination?.total || 0,
            onChange: (page, size) => setParams({ ...params, page, size }),
          }}
        />
      </Card>
    </div>
  );
}
```

### 3.2 需求详情页面

```typescript
// src/pages/Requirements/Detail.tsx
import { useParams } from 'react-router-dom';
import {
  Card,
  Descriptions,
  Space,
  Button,
  Tag,
  Tabs,
  Timeline,
  Avatar,
  Input,
  List,
} from 'antd';
import { ArrowLeftOutlined } from '@ant-design/icons';
import { useRequirementDetail } from '@/hooks/useRequirements';
import StatusTag from '@/components/StatusTag';

const { TextArea } = Input;

export default function RequirementDetail() {
  const { id } = useParams<{ id: string }>();
  const { data: requirement, isLoading } = useRequirementDetail(Number(id));

  if (isLoading) {
    return <div>加载中...</div>;
  }

  return (
    <div>
      <Space style={{ marginBottom: 16 }}>
        <Button icon={<ArrowLeftOutlined />} onClick={() => history.back()}>
          返回
        </Button>
      </Space>

      <Card title={`${requirement?.reqNumber} ${requirement?.title}`}>
        <Descriptions column={2}>
          <Descriptions.Item label="需求类型">
            <Tag>{requirement?.type}</Tag>
          </Descriptions.Item>
          <Descriptions.Item label="优先级">
            {requirement?.priority}
          </Descriptions.Item>
          <Descriptions.Item label="状态">
            <StatusTag status={requirement?.status} />
          </Descriptions.Item>
          <Descriptions.Item label="所属迭代">
            {requirement?.iteration?.iterationName}
          </Descriptions.Item>
          <Descriptions.Item label="产品经理">
            {requirement?.productManager?.realName}
          </Descriptions.Item>
          <Descriptions.Item label="开发负责人">
            {requirement?.devLeader?.realName}
          </Descriptions.Item>
          <Descriptions.Item label="测试负责人">
            {requirement?.tester?.realName}
          </Descriptions.Item>
          <Descriptions.Item label="预估工作量">
            {requirement?.estimatedWorkload} 人天
          </Descriptions.Item>
        </Descriptions>

        <Tabs
          items={[
            {
              key: 'description',
              label: '需求描述',
              children: (
                <div style={{ whiteSpace: 'pre-wrap' }}>
                  {requirement?.description}
                </div>
              ),
            },
            {
              key: 'acceptance',
              label: '验收标准',
              children: (
                <div style={{ whiteSpace: 'pre-wrap' }}>
                  {requirement?.acceptanceCriteria}
                </div>
              ),
            },
            {
              key: 'comments',
              label: `讨论 (${requirement?.comments?.length || 0})`,
              children: (
                <div>
                  <List
                    dataSource={requirement?.comments || []}
                    renderItem={(item: any) => (
                      <List.Item>
                        <List.Item.Meta
                          avatar={<Avatar>{item.user.realName[0]}</Avatar>}
                          title={
                            <Space>
                              <span>{item.user.realName}</span>
                              <span style={{ fontSize: 12, color: '#999' }}>
                                {item.createdAt}
                              </span>
                            </Space>
                          }
                          description={item.content}
                        />
                      </List.Item>
                    )}
                  />
                  <div style={{ marginTop: 16 }}>
                    <TextArea rows={3} placeholder="添加评论..." />
                    <Button type="primary" style={{ marginTop: 8 }}>
                      发表评论
                    </Button>
                  </div>
                </div>
              ),
            },
            {
              key: 'history',
              label: '流转历史',
              children: (
                <Timeline
                  items={(requirement?.statusHistory || []).map(
                    (item: any) => ({
                      children: (
                        <div>
                          <div>
                            {item.operator} 将状态从 <Tag>{item.fromStatus}</Tag>{' '}
                            更新为 <Tag>{item.toStatus}</Tag>
                          </div>
                          {item.comment && (
                            <div style={{ color: '#666', marginTop: 4 }}>
                              {item.comment}
                            </div>
                          )}
                          <div style={{ fontSize: 12, color: '#999' }}>
                            {item.createdAt}
                          </div>
                        </div>
                      ),
                    })
                  )}
                />
              ),
            },
          ]}
        />
      </Card>
    </div>
  );
}
```

---

## 四、环境配置

### 4.1 环境变量

```bash
# .env.development
VITE_API_BASE_URL=/api
VITE_WS_URL=/api/ws
VITE_BACKEND_ORIGIN=http://localhost:8080

```bash
# .env.production
VITE_API_BASE_URL=https://api.pm.company.com/v1
VITE_WS_URL=wss://api.pm.company.com/v1/ws
```

### 4.2 Vite配置

```typescript
// vite.config.ts
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import path from 'path';

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
    },
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
});
```

### 4.3 TypeScript配置

```json
// tsconfig.json
{
  "compilerOptions": {
    "target": "ES2020",
    "useDefineForClassFields": true,
    "lib": ["ES2020", "DOM", "DOM.Iterable"],
    "module": "ESNext",
    "skipLibCheck": true,
    "moduleResolution": "bundler",
    "allowImportingTsExtensions": true,
    "resolveJsonModule": true,
    "isolatedModules": true,
    "noEmit": true,
    "jsx": "react-jsx",
    "strict": true,
    "noUnusedLocals": true,
    "noUnusedParameters": true,
    "noFallthroughCasesInSwitch": true,
    "baseUrl": ".",
    "paths": {
      "@/*": ["src/*"]
    }
  },
  "include": ["src"],
  "references": [{ "path": "./tsconfig.node.json" }]
}
```

---

## 五、关键依赖

```json
{
  "dependencies": {
    "react": "^18.2.0",
    "react-dom": "^18.2.0",
    "react-router-dom": "^6.20.0",
    "antd": "^5.12.0",
    "@ant-design/icons": "^5.2.6",
    "axios": "^1.6.2",
    "@tanstack/react-query": "^5.12.0",
    "zustand": "^4.4.7",
    "dayjs": "^1.11.10",
    "echarts": "^5.4.3",
    "echarts-for-react": "^3.0.2"
  },
  "devDependencies": {
    "@types/react": "^18.2.43",
    "@types/react-dom": "^18.2.17",
    "@typescript-eslint/eslint-plugin": "^6.14.0",
    "@typescript-eslint/parser": "^6.14.0",
    "@vitejs/plugin-react": "^4.2.1",
    "eslint": "^8.55.0",
    "eslint-plugin-react-hooks": "^4.6.0",
    "prettier": "^3.1.0",
    "typescript": "^5.2.2",
    "vite": "^5.0.8"
  }
}
```

---

## 六、最佳实践

### 6.1 组件设计原则

1. **单一职责**: 每个组件只负责一个功能
2. **Props类型化**: 使用TypeScript定义清晰的Props类型
3. **自定义Hooks**: 将业务逻辑抽离到自定义Hooks
4. **性能优化**: 使用React.memo、useMemo、useCallback
5. **错误边界**: 关键组件添加错误边界

### 6.2 代码组织

1. **按功能模块组织**: 不按文件类型组织
2. **共享组件独立**: 通用组件放在components目录
3. **类型定义集中**: TypeScript类型定义统一管理
4. **常量提取**: 魔法数字和字符串提取为常量

### 6.3 性能优化

1. **代码分割**: 使用React.lazy()进行路由级别的代码分割
2. **虚拟列表**: 长列表使用虚拟滚动
3. **防抖节流**: 搜索、滚动等操作使用防抖节流
4. **图片优化**: 懒加载、CDN、WebP格式

---

## 七、开发规范

### 7.1 命名规范

- 组件文件: PascalCase (UserProfile.tsx)
- 普通文件: camelCase (useAuth.ts)
- 常量: UPPER_SNAKE_CASE (API_BASE_URL)
- CSS类名: kebab-case (user-profile)

### 7.2 注释规范

```typescript
/**
 * 需求卡片组件
 * @param requirement - 需求对象
 * @returns React组件
 */
export default function RequirementCard({ requirement }: RequirementCardProps) {
  // 组件实现
}
```

### 7.3 提交规范

```
feat: 添加需求详情页面
fix: 修复状态更新bug
docs: 更新README
style: 代码格式化
refactor: 重构需求列表组件
test: 添加单元测试
chore: 更新依赖
```

---

## 总结

本React技术实现指南提供了：
1. 清晰的项目结构
2. 现代化的技术栈选择
3. 完整的代码示例
4. 最佳实践建议

建议团队在开发前统一技术选型和代码规范，确保代码质量和可维护性。
