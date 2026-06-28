import request from './index'

// 添加收藏
export function addCollection(data) {
  return request.post('/collection/add', data)
}

// 取消收藏
export function removeCollection(poetryId) {
  return request.delete(`/collection/remove/${poetryId}`)
}

// 获取收藏列表
export function getCollectionList(params) {
  return request.get('/collection/list', { params })
}

// 获取收藏夹列表
export function getFolderList() {
  return request.get('/collection/folder/list')
}

// 创建收藏夹
export function addFolder(data) {
  return request.post('/collection/folder/add', data)
}

// 更新收藏夹
export function updateFolder(data) {
  return request.put('/collection/folder/update', data)
}

// 删除收藏夹
export function deleteFolder(id) {
  return request.delete(`/collection/folder/delete/${id}`)
}

// 批量取消收藏
export function batchRemoveCollections(data) {
  return request.post('/collection/batch/remove', data)
}

// 批量移动收藏
export function batchMoveCollections(data) {
  return request.post('/collection/batch/move', data)
}
