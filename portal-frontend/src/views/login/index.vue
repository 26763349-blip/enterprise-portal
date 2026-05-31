<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <el-icon :size="40" color="#409eff"><Monitor /></el-icon>
        <h1>企业内部门户</h1>
        <p>Enterprise Portal</p>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="0"
        size="large"
      >
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="用户名 / 工号"
            prefix-icon="User"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>

        <!-- 算术验证码 -->
        <el-form-item prop="captchaAnswer">
          <div class="captcha-row">
            <div class="captcha-question" @click="refreshCaptcha" :title="'点击刷新'">
              <span v-if="captchaLoading" class="captcha-loading">...</span>
              <span v-else class="captcha-text">{{ captchaExpression }} = ?</span>
            </div>
            <el-input
              v-model="form.captchaAnswer"
              placeholder="请输入答案"
              class="captcha-input"
              @keyup.enter="handleLogin"
            />
            <el-button
              :icon="RefreshRight"
              circle
              :loading="captchaLoading"
              @click="refreshCaptcha"
              class="captcha-refresh"
              title="换一道题"
            />
          </div>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            style="width: 100%"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>

      <div class="sso-area">
        <el-divider>其他登录方式</el-divider>
        <el-button text type="primary" @click="goSSO">
          <el-icon><Connection /></el-icon>
          SSO 单点登录
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { login as loginApi, getCaptcha } from '@/api/user'
import { ElMessage } from 'element-plus'
import { RefreshRight } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const captchaKey = ref('')
const captchaExpression = ref('')
const captchaLoading = ref(false)

const form = reactive({
  username: '',
  password: '',
  captchaAnswer: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  captchaAnswer: [{ required: true, message: '请输入验证码答案', trigger: 'blur' }]
}

// 获取验证码
async function refreshCaptcha() {
  captchaLoading.value = true
  try {
    const res = await getCaptcha()
    if (res.code === 0) {
      captchaKey.value = res.data.captchaKey
      captchaExpression.value = res.data.expression
      form.captchaAnswer = ''  // 刷新时清空答案
    }
  } catch (e) {
    // 静默失败，使用默认提示
    console.error('获取验证码失败', e)
  } finally {
    captchaLoading.value = false
  }
}

// 登录
async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await loginApi({
      username: form.username,
      password: form.password,
      captchaKey: captchaKey.value,
      captchaAnswer: form.captchaAnswer
    })
    if (res.code === 0) {
      userStore.setToken(res.data.token)
      ElMessage.success('登录成功')
      const redirect = route.query.redirect || '/dashboard'
      router.push(redirect)
    } else {
      ElMessage.error(res.message || '登录失败')
      refreshCaptcha()  // 登录失败刷新验证码
    }
  } catch (e) {
    ElMessage.error('登录失败：' + (e.response?.data?.message || e.message))
    refreshCaptcha()  // 登录失败刷新验证码
  } finally {
    loading.value = false
  }
}

// 跳转 SSO 登录
function goSSO() {
  const redirect = encodeURIComponent(window.location.href)
  // TODO: 替换为真实 SSO 地址
  window.location.href = `/sso/login?redirect=${redirect}`
}

// 页面加载时获取验证码
onMounted(() => {
  refreshCaptcha()
})
</script>

<style scoped lang="scss">
.login-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);

  .login-card {
    width: 420px;
    padding: 40px;
    background: #fff;
    border-radius: 12px;
    box-shadow: 0 8px 40px rgba(0,0,0,0.12);

    .login-header {
      text-align: center;
      margin-bottom: 30px;

      h1 {
        margin: 12px 0 4px;
        font-size: 24px;
        color: #333;
      }
      p {
        color: #999;
        font-size: 14px;
      }
    }

    .captcha-row {
      display: flex;
      align-items: center;
      width: 100%;
      gap: 10px;

      .captcha-question {
        flex-shrink: 0;
        width: 140px;
        height: 40px;
        line-height: 40px;
        text-align: center;
        background: linear-gradient(135deg, #f0f5ff 0%, #e1eaff 100%);
        border: 1px solid #c6d9ff;
        border-radius: 6px;
        cursor: pointer;
        user-select: none;
        transition: all 0.2s;

        &:hover {
          border-color: #409eff;
          box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
        }

        .captcha-text {
          font-size: 18px;
          font-weight: 700;
          color: #303133;
          letter-spacing: 2px;
          font-family: 'Courier New', Consolas, monospace;
        }

        .captcha-loading {
          color: #909399;
          font-size: 20px;
        }
      }

      .captcha-input {
        flex: 1;
      }

      .captcha-refresh {
        flex-shrink: 0;
      }
    }

    .sso-area {
      text-align: center;
      margin-top: 10px;
    }
  }
}
</style>
