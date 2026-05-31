import request from '@/utils/request'

// 获取算术验证码
export function getCaptcha() {
  return request.get('/auth/captcha')
}

// SSO 登录
export function ssoLogin(ticket) {
  return request.get('/sso/callback', { params: { ticket } })
}

// 账号密码登录
export function login(data) {
  return request.post('/auth/login', data)
}

// 获取当前用户信息
export function getCurrentUser() {
  return request.get('/user/current')
}

// 获取用户菜单权限
export function getUserMenus() {
  return request.get('/user/menus')
}

// 获取工作台数据
export function getDashboard() {
  return request.get('/dashboard')
}

// 退出登录
export function logout() {
  return request.post('/sso/logout')
}
