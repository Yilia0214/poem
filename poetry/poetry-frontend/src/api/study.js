import request from './index'

// 记录学习
export function recordStudy(data) {
  return request.post('/study/record', data)
}

// 获取学习记录列表
export function getStudyList(params) {
  return request.get('/study/list', { params })
}

// 获取学习统计
export function getStudyStatistics() {
  return request.get('/study/statistics')
}

// 更新学习状态
export function updateStudyStatus(poetryId, studyStatus) {
  return request.put(`/study/status/${poetryId}`, null, { params: { studyStatus } })
}

// 获取学习状态
export function getStudyStatus(poetryId) {
  return request.get(`/study/status/${poetryId}`)
}
