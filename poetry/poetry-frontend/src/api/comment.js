import request from './index'

// 获取评论列表
export function getCommentList(poetryId) {
  return request.get(`/comment/list/${poetryId}`)
}

// 发表评论
export function addComment(data) {
  return request.post('/comment/add', data)
}

// 删除评论
export function deleteComment(id) {
  return request.delete(`/comment/delete/${id}`)
}

// 点赞评论
export function likeComment(id) {
  return request.post(`/comment/like/${id}`)
}

// 取消点赞评论
export function unlikeComment(id) {
  return request.delete(`/comment/unlike/${id}`)
}
