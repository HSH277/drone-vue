# 项目改造指南

## 概述

本指南帮助你将现有的 Spring Boot 项目改造为符合 Harness 规范的前后端分离架构。

## 改造场景

### 场景一：Thymeleaf 项目改造为 Vue 前端

**现状**：Spring Boot + Thymeleaf 服务端渲染
**目标**：Spring Boot REST API + Vue 3 SPA

#### 改造步骤

1. **后端新增 REST API 层**
   - 创建 `AuthApiController.java`（登录/登出/用户信息）
   - 创建 `DroneApiController.java`（CRUD 接口）
   - 创建 `Result.java`（统一响应格式）
   - 保留原有 Thymeleaf 控制器和模板（兼容）

2. **引入 JWT 认证**
   - 添加 `jjwt` 依赖
   - 创建 `JwtUtil.java`（Token 签发/验证）
   - 创建 `JwtFilter.java`（Shiro 过滤器）
   - 创建 `JwtRealm.java`（JWT 认证 Realm）
   - 修改 `ShiroConfig.java`（双 Realm 配置）

3. **配置 CORS**
   - 创建 `CorsConfig.java`
   - 允许前端域名跨域访问

4. **创建 Vue 前端**
   - 使用 Vite 创建项目
   - 安装依赖：vue-router、pinia、axios、element-plus
   - 实现登录页、列表页、表单页
   - 配置路由守卫

5. **验证联调**
   - 启动后端（端口 8080）
   - 启动前端（端口 5173）
   - 测试登录、CRUD、权限控制

### 场景二：SQLite 切换为 MySQL

1. **创建 MySQL 数据库**
   ```sql
   CREATE DATABASE drone_platform DEFAULT CHARACTER SET utf8mb4;
   ```

2. **修改配置文件**
   - `application.yml` 中 `spring.profiles.active` 改为 `mysql`
   - `application-mysql.yml` 中配置正确的用户名密码

3. **创建建表脚本**
   - `schema-mysql.sql`（MySQL 语法）
   - 使用 `AUTO_INCREMENT` 替代 SQLite 的 `AUTOINCREMENT`

4. **验证**
   - 重启后端
   - 检查表是否自动创建
   - 测试 CRUD 功能

### 场景三：添加代码质量工具

1. **Checkstyle**
   - 复制 `config/checkstyle/` 目录
   - 在 `pom.xml` 中添加 checkstyle 插件

2. **SpotBugs**
   - 复制 `config/spotbugs/` 目录
   - 在 `pom.xml` 中添加 spotbugs 插件

3. **CI 流水线**
   - 复制 `.github/workflows/ci-verify.yml`
   - 根据项目实际情况修改

## 改造检查清单

### 后端改造
- [ ] REST API 控制器已创建
- [ ] JWT 认证已配置
- [ ] CORS 已配置
- [ ] 统一异常处理已配置
- [ ] 原有功能不受影响

### 前端创建
- [ ] Vue 项目已初始化
- [ ] 路由已配置
- [ ] 登录页已实现
- [ ] 列表页已实现
- [ ] 表单页已实现
- [ ] 权限控制已实现

### 文档同步
- [ ] API 文档已创建
- [ ] 功能清单已更新
- [ ] 架构文档已更新

## 常见问题

### Q: 前后端端口不同，跨域怎么办？
A: 后端配置 `CorsConfig.java`，前端 Axios 配置正确的 `baseURL`。

### Q: JWT Token 过期后怎么处理？
A: 前端 Axios 拦截器捕获 401 响应，清除本地 Token 并跳转登录页。

### Q: 如何保留原有的 Thymeleaf 页面？
A: 保留原有控制器和模板，新增 REST API 控制器，两套并存。
