# basePlatform

无人机信息管理系统（Spring Boot 2.2.x + MyBatis + Shiro + Thymeleaf）。

## 1. 环境要求

- JDK 8
- Maven 3（项目自带 `mvnw.cmd`）

Windows PowerShell 示例（临时设置 JDK）：

```powershell
$env:JAVA_HOME="C:\Users\h'sh\.jdks\corretto-1.8.0_492"
$env:Path="$env:JAVA_HOME\bin;" + $env:Path
```

## 2. 启动命令

在 `baseplatform` 目录执行：

```powershell
.\mvnw.cmd -s .\maven-settings.xml spring-boot:run
```

默认端口：`8080`  
如果端口占用，可改为：

```powershell
.\mvnw.cmd -s .\maven-settings.xml spring-boot:run -D"spring-boot.run.arguments=--server.port=18081"
```

## 3. 登录账号

账号定义在 `src/main/resources/shiro-users.ini`：

- `admin / admin123`（含增删改查权限）
- `operator / operator123`（无删除权限）

登录地址：`/login`

## 4. 数据库切换（SQLite / MySQL）

### 4.1 默认 SQLite（初始版本）

`src/main/resources/application.yml` 中默认：

```yaml
spring:
  profiles:
    active: sqlite
```

SQLite 文件位置：`./data/drone.db`  
首次启动会自动执行 `schema-sqlite.sql` 建表。

### 4.2 切换到 MySQL

1. 在 MySQL 中创建数据库 `drone_platform`
2. 修改 `src/main/resources/application-mysql.yml` 里的用户名和密码
3. 将激活 profile 改为 `mysql`（或启动时传参）

示例（启动时切换）：

```powershell
.\mvnw.cmd -s .\maven-settings.xml spring-boot:run -D"spring-boot.run.profiles=mysql"
```

MySQL 会自动执行 `schema-mysql.sql` 建表。

## 5. 功能入口

- 无人机列表：`/drones`
- 新增：`/drones/new`
- 编辑：`/drones/{id}/edit`
- 删除：`/drones/{id}/delete`
- AI 属性生成：`/drones/ai-generate`

## 6. 已验证流程（本地冒烟）

在 `sqlite` 配置下已完成端到端验证：

1. 登录成功（`POST /doLogin => 302`）
2. 新增无人机成功（`POST /drones/new => 302`，列表可见）
3. 编辑无人机成功（`POST /drones/{id}/edit => 302`，编辑值可见）
4. 删除无人机成功（`POST /drones/{id}/delete => 302`，列表已不可见）
