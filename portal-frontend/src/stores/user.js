import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getCurrentUser, getUserMenus, logout } from '@/api/user'
import { getTodoStatistics, getNoticeStatistics } from '@/api/portal'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('portal_token') || '')
  const userInfo = ref(null)
  const menus = ref([])
  const permissions = ref([]) // 按钮级权限标识集合
  const unreadTodoCount = ref(0)
  const unreadNoticeCount = ref(0)

  function setToken(val) {
    token.value = val
    localStorage.setItem('portal_token', val)
  }

  async function fetchUserInfo() {
    try {
      const res = await getCurrentUser()
      if (res.code === 0) {
        userInfo.value = res.data
      }
      return res.data
    } catch (e) {
      console.error('获取用户信息失败', e)
      return null
    }
  }

  async function fetchMenus() {
    try {
      const res = await getUserMenus()
      if (res.code === 0) {
        menus.value = res.data.menus || []
        permissions.value = res.data.permissions || []
      }
    } catch (e) {
      console.error('获取菜单失败', e)
    }
  }

  async function fetchUnreadCounts() {
    try {
      const [todoRes, noticeRes] = await Promise.all([
        getTodoStatistics(),
        getNoticeStatistics()
      ])
      unreadTodoCount.value = todoRes.data?.pending || 0
      unreadNoticeCount.value = noticeRes.data?.unread || 0
    } catch { /* 静默 */ }
  }

  function hasPermission(perm) {
    if (permissions.value.includes('*')) return true
    return permissions.value.includes(perm)
  }

  async function doLogout() {
    try { await logout() } catch { /* 静默 */ }
    token.value = ''
    userInfo.value = null
    menus.value = []
    permissions.value = []
    localStorage.removeItem('portal_token')
  }

  return {
    token, userInfo, menus, permissions,
    unreadTodoCount, unreadNoticeCount,
    setToken, fetchUserInfo, fetchMenus,
    fetchUnreadCounts, hasPermission, doLogout
  }
})
