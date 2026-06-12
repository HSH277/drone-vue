# 架构约束

## 技术栈约束

### 后端
- **框架**：Spring Boot 2.2.13（兼容 JDK 8）
- **ORM**：MyBatis + XML 映射（不在注解中写 SQL）
- **安全**：Apache Shiro（Session 认证 + JWT 无状态认证）
- **数据库**：MySQL 8.0（主）/ SQLite（测试）
- **连接池**：Druid
- **构建**：Maven 3

### 前端
- **框架**：Vue 3 + Vite
- **UI 库**：Element Plus
- **状态管理**：Pinia
- **路由**：Vue Router 4
- **HTTP 客户端**：Axios

## 分层约束

```
Controller → Service → Mapper → Database
    ↓           ↓
  DTO       Entity
```

- **Controller**：只做参数接收和响应封装，不写业务逻辑
- **Service**：业务逻辑层，通过接口 + Impl 实现
- **Mapper**：数据访问层，SQL 写在 XML 中
- **Entity**：数据库实体，字段与表结构一一对应
- **DTO**：前后端传输对象，与实体解耦

## 安全约束

- 所有 API（除登录外）必须认证
- 权限控制使用 Shiro 的 `checkPermission()`
- 敏感信息（密码、密钥）通过配置文件注入
- JWT Token 有效期 24 小时

## 代码约束

- 单个方法不超过 50 行
- 单个类不超过 500 行
- 嵌套深度不超过 3 层
- 参数数量不超过 5 个
- 禁止 `System.out.println`，使用 SLF4J 日志
