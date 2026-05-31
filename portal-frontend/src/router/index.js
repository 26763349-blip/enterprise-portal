import { createRouter, createWebHistory } from 'vue-router'
import { permissionDirective } from '@/composables/permission'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/sso/callback',
    name: 'SSOCallback',
    component: () => import('@/views/login/sso-callback.vue'),
    meta: { title: 'SSO 回调', public: true }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '工作台', icon: 'HomeFilled', affix: true }
      },
      {
        path: 'todo',
        name: 'Todo',
        component: () => import('@/views/todo/index.vue'),
        meta: { title: '待办任务', icon: 'List', badge: 'todo' }
      },
      {
        path: 'notice',
        name: 'Notice',
        component: () => import('@/views/notice/index.vue'),
        meta: { title: '新闻通知', icon: 'Bell', badge: 'notice' }
      },
      {
        path: 'apps',
        name: 'Apps',
        component: () => import('@/views/apps/index.vue'),
        meta: { title: '应用广场', icon: 'Grid' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心', icon: 'User' }
      },
      {
        path: 'system',
        name: 'System',
        meta: { title: '系统管理', icon: 'Setting' },
        children: [
          {
            path: 'user',
            name: 'SystemUser',
            component: () => import('@/views/system/user.vue'),
            meta: { title: '用户管理', permission: 'system:user:list' }
          },
          {
            path: 'role',
            name: 'SystemRole',
            component: () => import('@/views/system/role.vue'),
            meta: { title: '角色管理', permission: 'system:role:list' }
          },
          {
            path: 'permission',
            name: 'SystemPermission',
            component: () => import('@/views/system/permission.vue'),
            meta: { title: '权限管理', permission: 'system:permission:list' }
          },
          {
            path: 'org',
            name: 'SystemOrg',
            component: () => import('@/views/system/org.vue'),
            meta: { title: '组织架构', permission: 'system:org:list' }
          }
        ]
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '页面不存在', public: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 注册权限指令
router.app = { directive: (name, obj) => { permissionDirective.name = name } }

// 全局路由守卫
const whiteList = ['/login', '/sso/callback']

router.beforeEach(async (to, from, next) => {
  document.title = `${to.meta.title || ''} - 企业门户`
  const userStore = useUserStore()

  if (userStore.token) {
    if (to.path === '/login') {
      next({ path: '/' })
    } else {
      if (!userStore.userInfo) {
        try {
          await userStore.fetchUserInfo()
          await userStore.fetchMenus()
          await userStore.fetchUnreadCounts()
        } catch {
          await userStore.doLogout()
          next(`/login?redirect=${to.fullPath}`)
          return
        }
      }
      // 权限检查
      if (to.meta.permission && !userStore.hasPermission(to.meta.permission)) {
        next({ path: '/403' })
      } else {
        next()
      }
    }
  } else {
    if (whiteList.includes(to.path)) {
      next()
    } else {
      next(`/login?redirect=${to.fullPath}`)
    }
  }
})

export default router
