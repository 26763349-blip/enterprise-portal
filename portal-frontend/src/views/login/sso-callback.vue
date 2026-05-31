<template>
  <div class="sso-callback">
    <el-icon :size="48" class="loading-icon" color="#409eff"><Loading /></el-icon>
    <p>正在验证登录状态...</p>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ssoLogin } from '@/api/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

onMounted(async () => {
  const ticket = route.query.ticket
  if (!ticket) {
    router.replace('/login')
    return
  }

  try {
    const data = await ssoLogin(ticket)
    userStore.setToken(data.token)
    await userStore.fetchUserInfo()
    await userStore.fetchMenus()
    const redirect = route.query.redirect || '/'
    router.replace(redirect)
  } catch (e) {
    ElMessage.error('SSO 登录失败')
    router.replace('/login')
  }
})
</script>

<style scoped>
.sso-callback {
  height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16px;
  color: #666;
}
.loading-icon {
  animation: spin 1s linear infinite;
}
@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>
