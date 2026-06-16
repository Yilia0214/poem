import request from './index'

// 获取诗词列表
export function getPoetryList(params) {
  return request.get('/poetry/list', { params })
}

// 获取诗词详情
export function getPoetryDetail(id) {
  return request.get(`/poetry/${id}`)
}

// 搜索诗词
export function searchPoetry(params) {
  return request.get('/poetry/search', { params })
}

// 随机推荐
export function getRandomPoetry(count = 5, timestamp) {
  return request.get('/poetry/random', { params: { count, _t: timestamp || Date.now() } })
}

// 热门诗词
export function getHotPoetry(count = 10) {
  return request.get('/poetry/hot', { params: { count } })
}

// 点赞诗词
export function likePoetry(id) {
  return request.post(`/poetry/like/${id}`)
}

// 取消点赞
export function unlikePoetry(id) {
  return request.delete(`/poetry/unlike/${id}`)
}
