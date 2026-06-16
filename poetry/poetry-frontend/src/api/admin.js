import request from './index'

// ========== 统计 ==========
export function getStatistics() {
  return request.get('/admin/statistics')
}

// ========== 用户管理 ==========
export function getAdminUserList(params) {
  return request.get('/admin/user/list', { params })
}

export function updateUserStatus(id, status) {
  return request.put(`/admin/user/status/${id}`, null, { params: { status } })
}

export function updateUserRole(id, role) {
  return request.put(`/admin/user/role/${id}`, null, { params: { role } })
}

export function deleteUser(id) {
  return request.delete(`/admin/user/delete/${id}`)
}

// ========== 诗词管理 ==========
export function getAdminPoetryList(params) {
  return request.get('/admin/poetry/list', { params })
}

export function getAdminPoetryDetail(id) {
  return request.get(`/admin/poetry/${id}`)
}

export function addPoetry(data) {
  return request.post('/admin/poetry/add', data)
}

export function updatePoetry(data) {
  return request.put('/admin/poetry/update', data)
}

export function deletePoetry(id) {
  return request.delete(`/admin/poetry/delete/${id}`)
}

export function updatePoetryStatus(id, status) {
  return request.put(`/admin/poetry/status/${id}`, null, { params: { status } })
}

export function batchDeletePoetry(ids) {
  return request.post('/admin/poetry/batch/delete', ids)
}

// ========== 诗人管理 ==========
export function getAdminAuthorList(params) {
  return request.get('/admin/author/list', { params })
}

export function getAdminAuthorDetail(id) {
  return request.get(`/admin/author/${id}`)
}

export function addAuthor(data) {
  return request.post('/admin/author/add', data)
}

export function updateAuthor(data) {
  return request.put('/admin/author/update', data)
}

export function deleteAuthor(id) {
  return request.delete(`/admin/author/delete/${id}`)
}

export function uploadAuthorPortrait(id, file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post(`/admin/author/portrait/${id}`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function batchDeleteAuthor(ids) {
  return request.post('/admin/author/batch/delete', ids)
}

// ========== 朝代管理 ==========
export function getAdminDynastyList() {
  return request.get('/admin/dynasty/list')
}

export function addDynasty(data) {
  return request.post('/admin/dynasty/add', data)
}

export function updateDynasty(data) {
  return request.put('/admin/dynasty/update', data)
}

export function deleteDynasty(id) {
  return request.delete(`/admin/dynasty/delete/${id}`)
}

// ========== 分类管理 ==========
export function getAdminCategoryList() {
  return request.get('/admin/category/list')
}

export function getAdminCategoryTree() {
  return request.get('/admin/category/tree')
}

export function addCategory(data) {
  return request.post('/admin/category/add', data)
}

export function updateCategory(data) {
  return request.put('/admin/category/update', data)
}

export function deleteCategory(id) {
  return request.delete(`/admin/category/delete/${id}`)
}

// ========== 标签管理 ==========
export function getAdminTagList() {
  return request.get('/admin/tag/list')
}

export function addTag(data) {
  return request.post('/admin/tag/add', data)
}

export function updateTag(data) {
  return request.put('/admin/tag/update', data)
}

export function deleteTag(id) {
  return request.delete(`/admin/tag/delete/${id}`)
}

// ========== 评论管理 ==========
export function getAdminCommentList(params) {
  return request.get('/admin/comment/list', { params })
}

export function adminDeleteComment(id) {
  return request.delete(`/admin/comment/delete/${id}`)
}

export function batchDeleteComment(ids) {
  return request.post('/admin/comment/batch/delete', ids)
}

export function updateCommentStatus(id, status) {
  return request.put(`/admin/comment/status/${id}`, null, { params: { status } })
}
