import request from './request'

/**
 * 认证相关 API —— 封装登录、登出、获取用户信息的接口调用。
 * api是程序之间互通数据的约定规则、通信入口，像软件世界的服务员：前端发请求（点菜）、
 * 后端 API 接收、查数据库（后厨做菜）、返回 JSON 数据（上菜），调用方不用关心后端代码怎么实现。
 * 
 */

/** POST /api/auth/login — 用户名密码登录，成功返回 {token, username} */
export function login(username, password) {
  return request.post('/auth/login', { username, password })
}

/** POST /api/auth/logout — 登出，清除服务端 Session */
export function logout() {
  return request.post('/auth/logout')
}

/** GET /api/auth/userinfo — 获取当前用户角色和权限信息 */
export function getUserInfo() {
  return request.get('/auth/userinfo')
}
