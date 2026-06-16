import request from './index'

// 获取诗人列表
export function getAuthorList(params) {
  return request.get('/author/list', { params })
}

// 获取诗人详情
export function getAuthorDetail(id) {
  return request.get(`/author/${id}`)
}

// 获取诗人作品
export function getAuthorPoems(id, params) {
  return request.get(`/author/${id}/poems`, { params })
}

// 获取著名诗人
export function getFamousAuthors(count = 10) {
  return request.get('/author/famous', { params: { count } })
}
