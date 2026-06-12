import axios from 'axios'

/**
 * Axios 实例 —— 封装了后端 API 调用的基础配置、JWT 注入和错误拦截。
 *
 * 请求拦截器：自动从 localStorage 读取 token 并注入 Authorization 头。
 * 响应拦截器：统一处理业务错误码和 HTTP 401，避免每个页面重复写错误处理逻辑。
 */
const request = axios.create({
  baseURL: '/api',      // 通过 Vite 代理转发到后端 8080，避免 CORS 问题
  timeout: 10000         // 10 秒超时
})

/**
 * 请求拦截器 —— 在每次请求发出前自动注入 JWT Token。
 * 若 localStorage 中无 token（未登录状态），则不添加 Authorization 头。
 */
request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    // Bearer 认证格式：Authorization: Bearer <token>
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

/**
 * 响应拦截器 —— 统一处理三种异常状态：
 *   1. 业务错误（code !== 200）：弹出错误提示，reject Promise
 *   2. HTTP 401（Token 过期/未登录）：清除 token 并跳转登录页
 *   3. 网络异常（无响应）：弹出错误提示
 */
request.interceptors.response.use(
  response => {
    const data = response.data
    // 后端返回的统一格式：{code, message, data}，code !== 200 视为业务异常
    if (data.code !== 200) {
      alert(data.message || '请求失败')
      return Promise.reject(new Error(data.message))
    }
    return data
  },
  error => {
    // HTTP 401 表示 JWT 无效或已过期，强制回到登录页
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    alert(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default request
