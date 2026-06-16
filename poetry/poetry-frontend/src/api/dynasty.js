import request from './index'

// 获取朝代列表
export function getDynastyList() {
  return request.get('/dynasty/list')
}

// 获取朝代详情
export function getDynastyDetail(id) {
  return request.get(`/dynasty/${id}`)
}

// 获取朝代诗人
export function getDynastyAuthors(id) {
  return request.get(`/dynasty/${id}/authors`)
}
