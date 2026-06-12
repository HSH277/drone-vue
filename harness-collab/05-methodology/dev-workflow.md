# 开发流程

## 开发环境准备

### 1. 克隆项目
```bash
git clone <项目地址>
cd 网络编程vue前端
```

### 2. 后端启动
```powershell
cd baseplatform
$env:JAVA_HOME="C:\Users\hsh_new\.jdks\corretto-1.8.0_492"
$env:Path="$env:JAVA_HOME\bin;" + $env:Path
.\mvnw.cmd -s .\maven-settings.xml spring-boot:run
```

### 3. 前端启动
```bash
cd frontend
npm install
npm run dev
```

## 开发流程

### 1. 需求分析
- 理解需求文档
- 确认验收标准
- 评估技术可行性

### 2. 方案设计
- 设计 API 接口
- 设计数据库表结构
- 设计前端页面布局

### 3. 编码实现
- 后端：Controller → Service → Mapper
- 前端：API 封装 → 页面组件 → 状态管理
- 每完成一个功能模块立即验证

### 4. 测试验证
- 单元测试：Service 层方法
- 集成测试：API 接口
- 端到端测试：前后端联调

### 5. 文档更新
- 更新 API 文档
- 更新功能清单
- 更新架构文档（如有变更）

## 提交规范

### Commit Message 格式
```
<类型>(<范围>): <描述>

[可选正文]

[可选脚注]
```

### 类型说明
- `feat`：新功能
- `fix`：修复 Bug
- `docs`：文档更新
- `style`：代码格式调整
- `refactor`：重构
- `test`：测试相关
- `chore`：构建/工具相关

### 示例
```
feat(drone): 新增无人机 AI 属性生成接口

- 新增 POST /api/drones/ai-generate 接口
- 根据输入参数自动计算建议属性值
- 支持编号、名称、类型三个可选参数
```

## 分支管理

- `main`：生产分支，只接受 PR 合并
- `develop`：开发分支，日常开发在此进行
- `feature/*`：功能分支，从 develop 创建
- `hotfix/*`：紧急修复分支，从 main 创建
