# harness-reminder.ps1 — Harness 规范提醒钩子
# 用途：在编辑和保存文件时提醒开发者检查 Harness 规范

param(
    [string]$FilePath = "",
    [string]$Action = "edit"
)

$rulesPath = ".cursor/rules"
$checksPassed = $true

# 检查是否修改了 Java 文件
if ($FilePath -match '\.java$') {
    Write-Host "📝 Java 文件变更: $FilePath" -ForegroundColor Cyan
    Write-Host "   请确认：" -ForegroundColor Yellow
    Write-Host "   - [ ] 类和方法有 Javadoc 注释" -ForegroundColor Yellow
    Write-Host "   - [ ] 遵循分层规范（Controller/Service/Mapper）" -ForegroundColor Yellow
    Write-Host "   - [ ] 异常由 GlobalExceptionHandler 统一处理" -ForegroundColor Yellow
}

# 检查是否修改了 Vue 文件
if ($FilePath -match '\.vue$') {
    Write-Host "📝 Vue 组件变更: $FilePath" -ForegroundColor Cyan
    Write-Host "   请确认：" -ForegroundColor Yellow
    Write-Host "   - [ ] 组件不超过 300 行" -ForegroundColor Yellow
    Write-Host "   - [ ] API 调用走 request.js 拦截器" -ForegroundColor Yellow
    Write-Host "   - [ ] 错误处理由拦截器统一完成" -ForegroundColor Yellow
}

# 检查是否修改了 API 相关文件
if ($FilePath -match '(Controller|ApiController)\.java$') {
    Write-Host "⚠️  API 控制器变更!" -ForegroundColor Red
    Write-Host "   请同步更新 harness-collab/04-api-docs/ 中的文档" -ForegroundColor Red
}

# 检查是否修改了配置文件
if ($FilePath -match '\.(yml|yaml|properties)$') {
    Write-Host "⚙️  配置文件变更: $FilePath" -ForegroundColor Cyan
    Write-Host "   请确认敏感信息（密码、密钥）未硬编码" -ForegroundColor Yellow
}

Write-Host ""
