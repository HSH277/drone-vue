<template>
  <!-- 无人机列表页 —— 搜索栏 + 数据表格 + 操作按钮 -->
  <div class="list-container">
    <!-- 顶部标题栏：系统名称 + 用户信息 + 退出按钮 -->
    <div class="d-flex justify-content-between align-items-center mb-3">
      <h2 class="mb-0">无人机信息管理</h2>
      <div>
        <span class="text-muted mr-2">{{ authStore.username }} ({{ authStore.roles }})</span>
        <button class="btn btn-outline-secondary btn-sm" @click="handleLogout">退出登录</button>
      </div>
    </div>

    <!-- 工具栏：搜索输入框 + 查询按钮 + 新增按钮 -->
    <div class="d-flex mb-3">
      <input v-model="keyword" type="text" class="form-control mr-2" style="width:260px"
        placeholder="按编号/名称/类型查询" @keyup.enter="fetchData" />
      <button class="btn btn-primary mr-2" @click="fetchData">查询</button>
      <button class="btn btn-success" @click="$router.push('/drones/new')">新增无人机</button>
    </div>

    <!--
      无人机数据表格
      - drones 绑定后端返回的无人机数组
      - 状态列使用 badge 以不同颜色区分 IDLE / RUNNING / MAINTAINING
      - 删除按钮通过 authStore.canDelete() 控制禁用状态
    -->
    <div v-if="loading" class="text-center py-4">
      <div class="spinner-border text-primary"></div>
    </div>
    <table v-else class="table table-bordered table-striped table-hover">
      <thead class="thead-light">
        <tr>
          <th>ID</th>
          <th>编号</th>
          <th>名称</th>
          <th>类型</th>
          <th>载重(kg)</th>
          <th>航程(km)</th>
          <th>电池(mAh)</th>
          <th>状态</th>
          <th>AI生成</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="row in drones" :key="row.id">
          <td>{{ row.id }}</td>
          <td>{{ row.droneCode }}</td>
          <td>{{ row.droneName }}</td>
          <td>{{ row.droneType }}</td>
          <td>{{ row.maxPayload }}</td>
          <td>{{ row.maxRange }}</td>
          <td>{{ row.batteryCapacity }}</td>
          <td>
            <!-- 根据状态值显示不同颜色的 badge -->
            <span :class="['badge', row.status === 'IDLE' ? 'badge-success' : row.status === 'RUNNING' ? 'badge-warning' : 'badge-info']">
              {{ row.status }}
            </span>
          </td>
          <td>{{ row.generatedByAi ? '是' : '否' }}</td>
          <td>
            <button class="btn btn-primary btn-sm mr-1" @click="$router.push(`/drones/${row.id}/edit`)">编辑</button>
            <!-- operator 无删除权限时按钮置灰 -->
            <button class="btn btn-danger btn-sm" @click="handleDelete(row)"
              :disabled="!authStore.canDelete()">删除</button>
          </td>
        </tr>
        <tr v-if="drones.length === 0">
          <td colspan="10" class="text-center text-muted">暂无数据</td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup>
/**
 * 无人机列表页 —— 展示所有无人机数据，支持搜索、新增、编辑和删除操作。
 *
 * 数据获取：GET /api/drones?keyword=
 * 删除确认：使用 window.confirm 弹出确认框
 * 权限控制：operator 角色的删除按钮被禁用（authStore.canDelete() 返回 false）
 */
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { getDrones, deleteDrone } from '../api/drone'

const router = useRouter()
const authStore = useAuthStore()

/** 无人机数据列表 */
const drones = ref([])
/** 搜索关键词，绑定到输入框 */
const keyword = ref('')
/** 表格加载状态 */
const loading = ref(false)

/** 获取无人机列表 —— 传入关键词则模糊搜索，不传则返回全部 */
async function fetchData() {
  loading.value = true
  try {
    const res = await getDrones(keyword.value || undefined)
    drones.value = res.data
  } finally {
    loading.value = false
  }
}

/**
 * 删除无人机 —— 先弹出确认对话框，确认后调用 API。
 */
async function handleDelete(row) {
  if (!confirm(`确认删除 "${row.droneName}"？`)) return
  try {
    await deleteDrone(row.id)
    fetchData()  // 刷新列表
  } catch (e) {
    // 错误已在拦截器中处理
  }
}

/** 退出登录 —— 清空状态并跳回登录页 */
async function handleLogout() {
  await authStore.logout()
  router.push('/login')
}

// 组件挂载时自动加载数据
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.list-container { max-width: 1200px; margin: 0 auto; padding: 24px; }
</style>
