import request from '@/utils/request'

// 获取待办列表
export function getTodoList(params) {
  return request.get('/todo/list', { params })
}

// 处理待办
export function handleTodo(todoId, action = 'done') {
  return request.post(`/todo/${todoId}/handle`, { action })
}

// 获取待办统计
export function getTodoStatistics() {
  return request.get('/todo/statistics')
}

// 获取通知列表
export function getNoticeList(params) {
  return request.get('/notice/list', { params })
}

// 获取通知详情
export function getNoticeDetail(id) {
  return request.get(`/notice/${id}`)
}

// 标记通知已读
export function markNoticeRead(noticeId) {
  return request.post(`/notice/${noticeId}/read`)
}

// 获取通知统计
export function getNoticeStatistics() {
  return request.get('/notice/statistics')
}

// 获取新闻列表
export function getNewsList(params) {
  return request.get('/news/list', { params })
}

// 获取应用列表
export function getAppList(params) {
  return request.get('/apps/list', { params })
}

// 获取应用分类
export function getAppCategories() {
  return request.get('/apps/categories')
}
