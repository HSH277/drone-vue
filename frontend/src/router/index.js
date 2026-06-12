import { createRouter, createWebHistory } from 'vue-router'

/**
 * 路由配置 —— 定义 Vue 前端的所有页面路由及其对应组件。
 *
 * 路由表：
 *   /login               → LoginView       登录页
 *   /                    → 重定向到 /drones
 *   /drones              → DroneListView   无人机列表
 *   /drones/new          → DroneFormView   新增无人机（editMode=false）
 *   /drones/:id/edit     → DroneFormView   编辑无人机（editMode=true）
 */
const routes = [
  {
    path: '/login',
    name: 'Login',
    // 路由级懒加载：访问该页面时才加载组件，减小首屏体积
    component: () => import('../views/LoginView.vue')
  },
  {
    path: '/',
    redirect: '/drones'    // 根路径自动跳转到无人机列表
  },
  {
    path: '/drones',
    name: 'DroneList',
    component: () => import('../views/DroneListView.vue')
  },
  {
    path: '/drones/new',
    name: 'DroneCreate',
    component: () => import('../views/DroneFormView.vue')
  },
  {
    path: '/drones/:id/edit',
    name: 'DroneEdit',
    // 同一个组件，通过路由名和 :id 参数区分新增 / 编辑模式
    component: () => import('../views/DroneFormView.vue')
  }
]

// 使用 HTML5 History 模式（URL 中无 #，需要后端配置 fallback）
const router = createRouter({
  history: createWebHistory(),
  routes
})

/**
 * 全局导航守卫 —— 在每次路由跳转前检查登录状态。
 *
 * 逻辑：访问非登录页时，若 localStorage 中无 token，则重定向到登录页。
 * Vue Router 4.x 中守卫应 return 目标路径，而非调用 next()（next 已废弃）。
 */
router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  if (to.name !== 'Login' && !token) {
    return { name: 'Login' }
  }
  // return undefined 或什么都不返回 = 放行
})

export default router
