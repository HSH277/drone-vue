import { defineStore } from 'pinia'
import { login as loginApi, logout as logoutApi, getUserInfo } from '../api/auth'

/**
 * 认证状态管理（Pinia Store） —— 管理用户 Token、角色和权限等全局状态。
 *
 * 状态说明：
 *   token       — JWT 字符串，持久化在 localStorage，页面刷新后自动恢复
 *   username    — 当前登录用户名
 *   roles       — 角色标识："admin" | "operator"
 *   permissions — 权限标识："all"（可删除）| "view,add,edit"（无删除权限）
 *
 * 使用方式：在组件中通过 useAuthStore() 获取 store 实例。
 */
export const useAuthStore = defineStore('auth', {
  // ========== State ==========
  state: () => ({
    // 初始化时从 localStorage 恢复 token，实现页面刷新后保持登录
    token: localStorage.getItem('token') || '',
    username: '',
    roles: '',
    permissions: ''
  }),

  // ========== Actions ==========
  actions: {
    /**
     * 登录 —— 调用登录 API，保存 token 并获取用户详细信息。
     * @param {string} username 用户名
     * @param {string} password 密码
     */
    async login(username, password) {
      const res = await loginApi(username, password)
      this.token = res.data.token
      this.username = res.data.username
      localStorage.setItem('token', this.token)   // 持久化 token
      await this.fetchUserInfo()                   // 获取角色和权限
    },

    /**
     * 获取当前用户信息 —— 在登录后或页面刷新后调用，
     * 将后端返回的角色和权限同步到本地状态，供 UI 控制使用。
     */
    async fetchUserInfo() {
      const res = await getUserInfo()
      this.username = res.data.username || this.username
      this.roles = res.data.roles
      this.permissions = res.data.permissions
    },

    /**
     * 登出 —— 调用后端登出接口（忽略网络错误），清空所有本地状态。
     */
    async logout() {
      try { await logoutApi() } catch (e) { /* 即使网络错误也要清空本地状态 */ }
      this.token = ''
      this.username = ''
      this.roles = ''
      this.permissions = ''
      localStorage.removeItem('token')
    },

    /**
     * 判断当前用户是否有删除权限。
     * @returns {boolean} true=可删除（admin），false=不可删除（operator）
     */
    canDelete() {
      return this.permissions === 'all'
    }
  }
})
