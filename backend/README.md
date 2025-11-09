# 研发项目管理工具 - 后端项目

## 项目简介

研发项目管理工具后端服务，基于Spring Boot 3.x开发，采用DDD领域驱动设计。

## 技术栈

- **框架**: Spring Boot 3.2.0
- **语言**: Java 17
- **ORM**: MyBatis Plus 3.5.5
- **数据库**: MySQL 8.0+
- **缓存**: Redis 7+
- **认证**: Spring Security + JWT
- **API文档**: Knife4j 4.4.0
- **工具类**: Hutool 5.8.23

## 项目结构

```
backend/
├── src/main/java/com/company/pm/
│   ├── common/                    # 公共模块
│   │   ├── config/                # 配置类
│   │   ├── constant/              # 常量定义
│   │   ├── exception/              # 异常定义
│   │   ├── result/                # 统一响应结果
│   │   └── util/                  # 工具类
│   ├── domain/                     # 领域模型层 (DDD)
│   │   ├── user/                   # 用户领域
│   │   ├── iteration/              # 迭代领域
│   │   ├── requirement/            # 需求领域
│   │   └── ...
│   ├── infrastructure/             # 基础设施层
│   │   ├── persistence/            # 持久化实现
│   │   ├── cache/                  # 缓存实现
│   │   └── external/               # 外部服务集成
│   ├── application/                # 应用服务层
│   ├── interfaces/                 # 接口层
│   │   ├── rest/                   # REST API
│   │   └── websocket/              # WebSocket
│   └── PmApplication.java          # 启动类
└── src/main/resources/
    ├── application.yml             # 配置文件
    └── mapper/                     # MyBatis Mapper XML
```

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 7+

### 2. 数据库配置

项目已配置阿里云RDS MySQL数据库，默认配置如下：

- **数据库地址**: rm-bp1h4z52g7og7fu03io.mysql.rds.aliyuncs.com
- **端口**: 3306
- **数据库名**: cicd_sprint
- **用户名**: stock_worker
- **密码**: jarvis@888

配置已写入 `application.yml`，支持通过环境变量覆盖：

```bash
# 方式1: 使用环境变量
export DB_HOST=your_host
export DB_PORT=3306
export DB_NAME=cicd_sprint
export DB_USER=your_user
export DB_PASSWORD=your_password

# 方式2: 直接修改 application.yml
```

### 3. 数据库初始化

```bash
# 导入表结构（从项目根目录的数据库设计-MySQL.sql）
mysql -h rm-bp1h4z52g7og7fu03io.mysql.rds.aliyuncs.com -P 3306 -u stock_worker -p cicd_sprint < ../数据库设计-MySQL.sql
# 输入密码: jarvis@888
```

### 4. 运行项目

```bash
# 使用Maven运行
mvn spring-boot:run

# 或打包后运行
mvn clean package
java -jar target/pm-system-1.0.0-SNAPSHOT.jar
```

### 5. 访问API文档

启动后访问: http://localhost:8080/api/doc.html

## 开发规范

### 代码规范

- 遵循阿里巴巴Java开发手册
- 使用Lombok简化代码
- 统一使用Result作为响应结果
- 异常统一使用BusinessException

### 包命名规范

- `common`: 公共模块
- `domain`: 领域模型层
- `infrastructure`: 基础设施层
- `application`: 应用服务层
- `interfaces`: 接口层

### 接口规范

- RESTful API设计
- 统一使用 `/api` 前缀
- 使用Knife4j生成API文档
- 统一异常处理

## 核心模块

### 1. 用户权限模块
- 用户认证与授权
- 角色权限管理
- JWT Token管理

### 2. 迭代管理模块
- 迭代生命周期管理
- 迭代状态流转
- 迭代统计

### 3. 需求管理模块
- 需求CRUD操作
- 需求状态流转
- 需求关联管理

### 4. 评审管理模块
- 统一评审引擎
- 评审流程管理
- 评审意见收集

## 下一步计划

1. ✅ 项目结构搭建
2. ✅ 核心领域模型创建
3. ⏳ 实现用户认证接口
4. ⏳ 实现迭代管理接口
5. ⏳ 实现需求管理接口
6. ⏳ 实现评审管理接口
7. ⏳ 集成飞书通知
8. ⏳ 实现工作流引擎

## 联系方式

如有问题，请联系开发团队。

