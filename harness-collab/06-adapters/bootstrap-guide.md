# 项目初始化指南

## 概述

本指南帮助你从零开始搭建一个符合 Harness 规范的 Spring Boot + Vue 3 前后端分离项目。

## 前置条件

- JDK 8（推荐 Corretto 1.8.x）
- Node.js 20+（推荐 24.x）
- Maven 3.6+
- MySQL 8.0
- Git

## 初始化步骤

### 1. 创建项目目录结构

```bash
mkdir my-project
cd my-project

# 后端目录
mkdir -p baseplatform/src/main/java/com/example/app
mkdir -p baseplatform/src/main/resources
mkdir -p baseplatform/src/test/java

# 前端目录
npm create vite@latest frontend -- --template vue

# 配置目录
mkdir -p config/checkstyle config/spotbugs
mkdir -p .cursor/rules .cursor/hooks
mkdir -p .github/workflows
mkdir -p harness-collab/{01-product-specs,02-design-docs,03-exec-plans,04-api-docs}/{templates}
mkdir -p harness-collab/{05-methodology,06-adapters}
```

### 2. 初始化后端

```bash
cd baseplatform

# 创建 pom.xml（参考本项目 pom.xml）
# 创建 application.yml
# 创建 schema-mysql.sql
# 创建 shiro-users.ini
```

### 3. 初始化前端

```bash
cd frontend

# 安装依赖
npm install vue-router pinia axios element-plus

# 创建目录结构
mkdir -p src/{api,router,stores,views}
```

### 4. 复制 Harness 配置

从本项目复制以下文件：
- `.cursor/rules/*.mdc`
- `.cursor/hooks/*`
- `config/checkstyle/*`
- `config/spotbugs/*`
- `.github/workflows/*`
- `harness-collab/**/*`
- `harness-verify.ps1`
- `harness-verify.sh`

### 5. 运行验证

```powershell
# Windows PowerShell
.\harness-verify.ps1

# Linux/Mac
bash harness-verify.sh
```

## 目录结构参考

```
my-project/
├── baseplatform/          # Spring Boot 后端
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/app/
│   │   │   │   ├── config/       # 配置类
│   │   │   │   ├── controller/   # 控制器
│   │   │   │   ├── service/      # 业务逻辑
│   │   │   │   ├── mapper/       # 数据访问
│   │   │   │   ├── entity/       # 实体类
│   │   │   │   ├── dto/          # 传输对象
│   │   │   │   └── common/       # 公共类
│   │   │   └── resources/
│   │   │       ├── mapper/       # MyBatis XML
│   │   │       ├── templates/    # Thymeleaf 模板
│   │   │       └── application*.yml
│   │   └── test/
│   └── pom.xml
├── frontend/              # Vue 3 前端
│   ├── src/
│   │   ├── api/           # API 封装
│   │   ├── router/        # 路由配置
│   │   ├── stores/        # 状态管理
│   │   └── views/         # 页面组件
│   └── package.json
├── config/                # 代码质量配置
├── harness-collab/        # 文档体系
├── .cursor/               # Cursor 规则
└── .github/               # CI 配置
```

## 下一步

项目初始化完成后，参考 `harness-collab/05-methodology/dev-workflow.md` 开始日常开发。
