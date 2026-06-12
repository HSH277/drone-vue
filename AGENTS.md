# AI Agent 协作指南

## 项目概述

这是一个 Spring Boot + Vue 3 前后端分离的无人机信息管理系统，AI Agent 作为开发助手协助完成编码、测试和文档编写任务。

## 技术栈

- **后端**：Spring Boot 2.2.13 + MyBatis + Shiro + MySQL
- **前端**：Vue 3 + Vite + Element Plus + Pinia
- **认证**：JWT 无状态认证（API）+ Shiro Session（页面）

## 协作原则

1. **先理解后动手**：修改代码前先 Read 相关文件
2. **小步迭代**：每次修改控制在合理范围内
3. **文档同步**：代码变更后同步更新文档
4. **主动沟通**：遇到不确定的设计决策主动询问

## 工作流程

```
需求理解 → 方案设计 → 用户确认 → 编码实现 → 编译验证 → 文档更新
```

## 关键文件位置

### 后端核心文件
- 认证：`baseplatform/src/main/java/com/md/basePlatform/config/JwtUtil.java`
- 过滤器：`baseplatform/src/main/java/com/md/basePlatform/config/JwtFilter.java`
- 控制器：`baseplatform/src/main/java/com/md/basePlatform/controller/`
- 服务层：`baseplatform/src/main/java/com/md/basePlatform/service/`
- 配置：`baseplatform/src/main/resources/application*.yml`

### 前端核心文件
- API 封装：`frontend/src/api/request.js`
- 路由：`frontend/src/router/index.js`
- 状态管理：`frontend/src/stores/auth.js`
- 页面组件：`frontend/src/views/`

## 常用命令

```powershell
# 后端编译
cd baseplatform && .\mvnw.cmd -s .\maven-settings.xml clean compile -DskipTests

# 后端启动
cd baseplatform && .\mvnw.cmd -s .\maven-settings.xml spring-boot:run

# 前端启动
cd frontend && npm run dev

# 验证脚本
.\harness-verify.ps1
```

## 权限边界

- ✅ 可以：编写代码、创建文件、修改配置、运行测试
- ⚠️ 需确认：删除文件、修改核心架构、更改数据库结构
- ❌ 不可以：未经确认直接推送到生产环境

## 详细文档

- [AI 交付手册](harness-collab/05-methodology/ai-delivery-playbook.md)
- [开发流程](harness-collab/05-methodology/dev-workflow.md)
- [架构约束](harness-collab/05-methodology/architecture-constraints.md)
