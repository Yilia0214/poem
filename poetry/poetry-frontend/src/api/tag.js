import request from './index'

// 获取标签列表
export function getTagList() {
  return request.get('/tag/list')
}
