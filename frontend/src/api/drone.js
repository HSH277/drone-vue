import request from './request'

/**
 * 无人机 CRUD API —— 封装所有无人机相关的后端接口调用。
 *
 * 每个接口对应 DroneApiController 中的一个方法，
 * 所有请求自动携带 JWT Token（由 request.js 拦截器注入）。
 */

/** GET /api/drones?keyword= — 列表查询，支持关键词模糊搜索 */
export function ge+Drones(keyword) {
  return request.get('/drones', { params: { keyword } })
}

/** GET /api/drones/:id — 根据 ID 查询单条记录 */
export function getDrone(id) {
  return request.get(`/drones/${id}`)
}

/** POST /api/drones — 新增无人机，generatedByAi 标记是否由 AI 生成 */
export function createDrone(data, generatedByAi = false) {
  return request.post('/drones', data, { params: { generatedByAi } })
}

/** PUT /api/drones/:id — 编辑已有无人机记录 */
export function updateDrone(id, data, generatedByAi = false) {
  return request.put(`/drones/${id}`, data, { params: { generatedByAi } })
}

/** DELETE /api/drones/:id — 删除无人机（仅 admin 有权限） */
export function deleteDrone(id) {
  return request.delete(`/drones/${id}`)
}

/** POST /api/drones/ai-generate — AI 属性生成，返回建议的无人机参数 */
export function aiGenerate(droneCode, droneName, droneType) {
  return request.post('/drones/ai-generate', null, {
    params: { droneCode, droneName, droneType }
  })
}
