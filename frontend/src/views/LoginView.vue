<template>
  <!-- 登录页 —— 居中卡片布局，包含用户名/密码表单和登录按钮 -->
  <div class="login-container">
    <div class="card login-card">
      <div class="card-body">
        <h2 class="text-center mb-4">无人机管理系统</h2>

        <!-- 登录表单 -->
        <form @submit.prevent="handleLogin">
          <div class="form-group">
            <input v-model="form.username" type="text" class="form-control" placeholder="用户名" />
          </div>
          <div class="form-group">
            <input v-model="form.password" type="password" class="form-control" placeholder="密码" @keyup.enter="handleLogin" />
          </div>
          <button type="submit" class="btn btn-primary btn-block" :disabled="loading">
            <span v-if="loading" class="spinner-border spinner-border-sm mr-1"></span>
            登录
          </button>
        </form>

        <!-- 账号提示信息 -->
        <p class="text-center text-muted mt-3" style="font-size:12px">
          admin / admin123 或 operator / operator123
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 登录页组件 —— 用户输入凭据后调用认证 API，成功则跳转到无人机列表。
 *
 * 认证流程：
 *   1. 前端表单校验（用户名/密码非空）
 *   2. 调用 authStore.login() → POST /api/auth/login → 获取 JWT
 *   3. authStore 自动将 token 存入 localStorage 并获取用户信息
 *   4. 路由跳转到 /drones
 *
 * 错误处理由 request.js 响应拦截器统一完成（alert 错误提示）。
 */
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const authStore = useAuthStore()

/** 登录按钮 loading 状态，防止重复提交 */
const loading = ref(false)

/** 登录表单数据（预填 admin 方便开发测试） */
const form = reactive({
  username: 'admin',
  password: 'admin123'
})

/** 处理登录按钮点击 —— 校验表单 → 调用 API → 跳转 */
async function handleLogin() {
  if (!form.username || !form.password) {
    alert('请输入用户名和密码')
    return
  }

  loading.value = true
  try {
    await authStore.login(form.username, form.password)
    router.push('/drones')
  } catch (e) {
    // 登录失败已在 request.js 拦截器中弹出错误提示
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: #f0f2f5;
}
.login-card { width: 380px; }
</style>
