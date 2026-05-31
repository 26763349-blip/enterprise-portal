import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 请求拦截：携带 Token
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('portal_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截：统一错误处理
request.interceptors.response.use(
  response => {
    const res = response.data
    // 后端统一格式: { code: 0, message: 'success', data: ... }
    if (res.code === 0) {
      return res
    }
    // 业务错误
    ElMessage.error(res.message || '请求失败')
    if (res.code === 401) {
      localStorage.removeItem('portal_token')
      router.push('/login')
    }
    return Promise.reject(new Error(res.message))
  },
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('portal_token')
      router.push('/login')
    }
    const msg = error.response?.data?.message || '网络异常'
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

export default request
