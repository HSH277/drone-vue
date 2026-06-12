# API 文档模板

## 文档信息
- **API 名称**：{API 名称}
- **版本**：v1.0
- **基础路径**：http://localhost:8080/api
- **认证方式**：JWT Bearer Token

## 认证说明

所有 API（除登录外）需要在请求头中携带 JWT Token：

```
Authorization: Bearer <token>
```

## 统一响应格式

### 成功响应
```json
{
  "code": 200,
  "message": "success",
  "data": {响应数据}
}
```

### 错误响应
```json
{
  "code": 401/403/500,
  "message": "错误描述",
  "data": null
}
```

---

## API 列表

### 1. 用户登录

**基本信息**
- **路径**：`POST /api/auth/login`
- **权限**：无（匿名访问）

**请求参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |

**请求示例**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**响应示例**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "username": "admin"
  }
}
```

---

### 2. 获取用户信息

**基本信息**
- **路径**：`GET /api/auth/userinfo`
- **权限**：需要登录

**响应示例**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "username": "admin",
    "roles": "admin",
    "permissions": "all"
  }
}
```

---

### 3. 无人机列表查询

**基本信息**
- **路径**：`GET /api/drones`
- **权限**：`drone:view`

**请求参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| keyword | String | 否 | 搜索关键词（编号/名称/类型） |

**响应示例**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "droneCode": "D001",
      "droneName": "测试无人机",
      "droneType": "四旋翼",
      "maxPayload": 5.0,
      "maxRange": 30.0,
      "batteryCapacity": 5000,
      "status": "IDLE",
      "generatedByAi": false,
      "createdAt": "2026-01-01 12:00:00",
      "updatedAt": "2026-01-01 12:00:00"
    }
  ]
}
```

---

### 4. 新增无人机

**基本信息**
- **路径**：`POST /api/drones`
- **权限**：`drone:add`

**请求参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| droneCode | String | 是 | 无人机编号（唯一） |
| droneName | String | 是 | 无人机名称 |
| droneType | String | 是 | 无人机类型 |
| maxPayload | Double | 是 | 最大载重(kg) |
| maxRange | Double | 是 | 最大航程(km) |
| batteryCapacity | Integer | 是 | 电池容量(mAh) |
| status | String | 是 | 状态：IDLE/RUNNING/MAINTAINING |

**请求示例**
```json
{
  "droneCode": "D001",
  "droneName": "测试无人机",
  "droneType": "四旋翼",
  "maxPayload": 5.0,
  "maxRange": 30.0,
  "batteryCapacity": 5000,
  "status": "IDLE"
}
```

---

### 5. 编辑无人机

**基本信息**
- **路径**：`PUT /api/drones/{id}`
- **权限**：`drone:edit`

**路径参数**
| 参数 | 类型 | 说明 |
|------|------|------|
| id | Long | 无人机 ID |

**请求参数**：同新增无人机

---

### 6. 删除无人机

**基本信息**
- **路径**：`DELETE /api/drones/{id}`
- **权限**：`drone:delete`（仅 admin）

**路径参数**
| 参数 | 类型 | 说明 |
|------|------|------|
| id | Long | 无人机 ID |

---

### 7. AI 属性生成

**基本信息**
- **路径**：`POST /api/drones/ai-generate`
- **权限**：`drone:add`

**请求参数**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| droneCode | String | 否 | 无人机编号 |
| droneName | String | 否 | 无人机名称 |
| droneType | String | 否 | 无人机类型 |

**响应示例**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "droneCode": "AUTO-12345",
    "droneName": "通用型无人机",
    "droneType": "通用型",
    "maxPayload": 6.3,
    "maxRange": 30.3,
    "batteryCapacity": 5453,
    "status": "IDLE"
  }
}
```

---

## 错误码说明

| 错误码 | 说明 | 处理方式 |
|--------|------|---------|
| 200 | 成功 | 正常处理 |
| 401 | 未登录/Token过期 | 跳转登录页 |
| 403 | 权限不足 | 提示用户权限不足 |
| 404 | 记录不存在 | 提示记录不存在 |
| 500 | 服务器错误 | 显示错误信息 |
