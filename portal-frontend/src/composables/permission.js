import { useUserStore } from '@/stores/user'

/**
 * 权限指令 v-permission="'todo:handle'"
 * 用法: <el-button v-permission="'todo:handle'">处理</el-button>
 */
export const permissionDirective = {
  mounted(el, binding) {
    const { value } = binding
    const userStore = useUserStore()
    if (value && !userStore.hasPermission(value)) {
      el.parentNode?.removeChild(el)
    }
  }
}

/**
 * 组合式函数：检查权限
 */
export function usePermission() {
  const userStore = useUserStore()
  return {
    hasPermission: userStore.hasPermission
  }
}
