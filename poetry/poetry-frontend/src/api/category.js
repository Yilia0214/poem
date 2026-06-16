import request from './index'

// 获取分类列表
export function getCategoryList() {
  return request.get('/category/list')
}

// 获取分类树
export function getCategoryTree() {
  return request.get('/category/tree')
}
