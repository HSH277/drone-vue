# 无人机信息管理系统

Spring Boot 2.2.x + Vue 3 前后端分离的无人机信息管理平台。

## 技术栈

### 后端
- Spring Boot 2.2.13 + MyBatis + Shiro
- MySQL 8.0（支持 SQLite 切换）
- JWT 无状态认证
- Druid 连接池

### 前端
- Vue 3 + Vite
- Element Plus UI 组件库
- Pinia 状态管理
- Vue Router 4 路由管理
- Axios HTTP 客户端

## 快速开始

### 环境要求
- JDK 8（推荐 Corretto 1.8.x）
- Node.js 20+
- MySQL 8.0

### 启动后端

```powershell
cd baseplatform
$env:JAVA_HOME="C:\Users\hsh_new\.jdks\corretto-1.8.0_492"
$env:Path="$env:JAVA_HOME\bin;" + $env:Path
.\mvnw.cmd -s .\maven-settings.xml spring-boot:run
```

后端运行在 `http://localhost:8080`

### 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端运行在 `http://localhost:5173`

### 登录账号

| 用户名 | 密码 | 权限 |
|--------|------|------|
| admin | admin123 | 全部权限 |
| operator | operator123 | 无删除权限 |

## 功能特性

- ✅ 用户认证（JWT Token）
- ✅ 无人机 CRUD 操作
- ✅ AI 属性生成
- ✅ 权限控制（admin/operator）
- ✅ 关键词搜索
- ✅ 响�式 UI 设计

## 项目结构

```
├── baseplatform/          # Spring Boot 后端
│   ├── src/main/java/     # Java 源码
│   ├── src/main/resources/ # 配置文件
│   └── pom.xml
├── frontend/              # Vue 3 前端
│   ├── src/api/           # API 封装
│   ├── src/router/        # 路由配置
│   ├── src/stores/        # 状态管理
│   └── src/views/         # 页面组件
├── harness-collab/        # 项目文档
├── config/                # 代码质量配置
└── .cursor/               # Cursor 规则
```

## 文档

- [Harness 文档体系](harness-collab/README.md)
- [开发流程](harness-collab/05-methodology/dev-workflow.md)
- [架构约束](harness-collab/05-methodology/architecture-constraints.md)
- [API 文档](harness-collab/04-api-docs/templates/api-doc-template.md)

## License

MIT
