# Git 配置说明

本项目已配置完整的 Git 相关文件，包括：

## 已创建的文件

1. **`.gitignore`** - 根目录忽略规则
   - 操作系统文件（.DS_Store等）
   - IDE配置文件
   - 日志文件
   - 环境变量文件
   - 临时文件

2. **`frontend/.gitignore`** - 前端项目忽略规则
   - node_modules/
   - dist/
   - 构建输出文件
   - 测试覆盖率文件

3. **`backend/.gitignore`** - 后端项目忽略规则
   - target/
   - 编译后的class文件
   - Maven相关文件
   - IDE配置文件
   - 日志文件

4. **`.gitattributes`** - Git属性配置
   - 统一换行符为LF
   - 文本文件自动检测
   - 二进制文件声明
   - 锁定文件合并策略

5. **`.gitmessage`** - Git提交信息模板
   - 规范化的提交信息格式
   - 包含type、scope、subject等说明

6. **`.editorconfig`** - 编辑器配置
   - 统一代码风格
   - 缩进、换行符、字符编码等设置

## 初始化Git仓库

如果还没有初始化Git仓库，请执行：

```bash
# 初始化Git仓库
git init

# 配置提交信息模板（可选）
git config --local commit.template .gitmessage

# 配置用户信息（如果还没有配置）
git config --global user.name "Your Name"
git config --global user.email "your.email@example.com"

# 添加所有文件
git add .

# 首次提交
git commit -m "feat: 初始化项目"
```

## Git提交规范

本项目使用约定式提交（Conventional Commits）规范：

```
<type>(<scope>): <subject>

<body>

<footer>
```

### Type类型

- `feat`: 新功能
- `fix`: 修复bug
- `docs`: 文档更新
- `style`: 代码格式调整
- `refactor`: 重构
- `perf`: 性能优化
- `test`: 测试相关
- `chore`: 构建过程或辅助工具的变动
- `ci`: CI配置文件和脚本的变更
- `build`: 构建系统或外部依赖的变更
- `revert`: 回滚提交

### Scope范围（可选）

- `frontend`: 前端相关
- `backend`: 后端相关
- `api`: API相关
- `db`: 数据库相关
- `config`: 配置相关

### 示例

```bash
# 新功能
git commit -m "feat(backend): 添加用户注册功能"

# 修复bug
git commit -m "fix(frontend): 修复登录页面样式问题"

# 文档更新
git commit -m "docs: 更新API接口文档"

# 重构
git commit -m "refactor(backend): 重构用户服务层代码"
```

## 使用提交模板

配置提交模板后，可以使用：

```bash
git commit
```

编辑器会自动打开，显示提交信息模板，按照模板填写即可。

## 注意事项

1. **敏感信息**：不要提交包含密码、密钥等敏感信息的配置文件
2. **环境变量**：`.env`文件已被忽略，请使用`.env.example`作为模板
3. **构建产物**：`target/`、`dist/`、`node_modules/`等构建产物已被忽略
4. **日志文件**：所有`.log`文件和`logs/`目录已被忽略

## 推荐的Git工作流

1. **创建功能分支**
   ```bash
   git checkout -b feat/feature-name
   ```

2. **开发并提交**
   ```bash
   git add .
   git commit -m "feat: 添加新功能"
   ```

3. **推送到远程**
   ```bash
   git push origin feat/feature-name
   ```

4. **创建Pull Request进行代码审查**

5. **合并到主分支**

