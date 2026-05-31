<template>
  <div class="profile-page">
    <el-row :gutter="20">
      <!-- 个人信息卡片 -->
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="profile-card">
            <el-avatar :size="80">{{ userStore.userInfo?.name?.charAt(0) || 'U' }}</el-avatar>
            <h3>{{ userStore.userInfo?.name || '未登录' }}</h3>
            <p>{{ userStore.userInfo?.deptName || '' }}</p>
            <el-divider />
            <div class="profile-meta">
              <div><span>工号：</span>{{ userStore.userInfo?.username || '-' }}</div>
              <div><span>岗位：</span>高级工程师</div>
              <div><span>邮箱：</span>user@company.com</div>
              <div><span>手机：</span>138****8888</div>
            </div>
          </div>
        </el-card>

        <!-- 我的权限 -->
        <el-card shadow="hover" style="margin-top: 20px">
          <template #header><span>我的角色与权限</span></template>
          <div class="role-list">
            <el-tag v-for="role in myRoles" :key="role" type="primary" style="margin: 4px">
              {{ role }}
            </el-tag>
          </div>
          <el-divider />
          <div class="perm-list">
            <el-tag
              v-for="perm in myPermissions.slice(0, 8)"
              :key="perm"
              size="small"
              effect="plain"
              style="margin: 2px"
            >
              {{ perm }}
            </el-tag>
            <el-tag v-if="myPermissions.length > 8" size="small" type="info">
              +{{ myPermissions.length - 8 }} 项
            </el-tag>
          </div>
        </el-card>
      </el-col>

      <!-- 操作记录 -->
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <span>操作记录</span>
          </template>
          <el-table :data="operationLog" stripe>
            <el-table-column prop="time" label="时间" width="180" />
            <el-table-column prop="action" label="操作" width="120" />
            <el-table-column prop="target" label="对象" />
            <el-table-column prop="ip" label="IP 地址" width="140" />
          </el-table>
        </el-card>

        <el-card shadow="hover" style="margin-top: 20px">
          <template #header><span>偏好设置</span></template>
          <el-form label-width="100px" style="max-width: 500px">
            <el-form-item label="消息通知">
              <el-switch v-model="settings.noticeEmail" />
              <span style="margin-left: 8px; color: #999">邮件通知</span>
              <el-switch v-model="settings.noticeSms" style="margin-left: 16px" />
              <span style="margin-left: 8px; color: #999">短信通知</span>
            </el-form-item>
            <el-form-item label="待办提醒">
              <el-switch v-model="settings.todoRemind" />
            </el-form-item>
            <el-form-item label="语言">
              <el-select v-model="settings.lang" style="width: 160px">
                <el-option label="简体中文" value="zh-CN" />
                <el-option label="English" value="en-US" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const myRoles = ref(['系统管理员', '部门管理员', '普通用户'])
const myPermissions = ref([
  'system:user:list', 'system:user:create', 'system:role:list',
  'system:org:list', 'todo:handle', 'notice:publish',
  'dashboard:view', 'apps:manage'
])

const settings = reactive({
  noticeEmail: true,
  noticeSms: false,
  todoRemind: true,
  lang: 'zh-CN'
})

const operationLog = ref([
  { time: '2026-05-30 18:30', action: '审批通过', target: 'Q2 部门预算审批', ip: '192.168.1.100' },
  { time: '2026-05-30 14:20', action: '登录系统', target: '企业门户', ip: '192.168.1.100' },
  { time: '2026-05-29 17:45', action: '发布公告', target: '端午节放假通知', ip: '192.168.1.100' },
  { time: '2026-05-29 10:30', action: '权限变更', target: '用户 张三 - 添加角色', ip: '192.168.1.100' }
])

function saveSettings() {
  // TODO: 调用保存接口
}
</script>

<style scoped lang="scss">
.profile-card {
  text-align: center;
  padding: 20px 0;

  h3 { margin: 12px 0 4px; font-size: 18px; }
  p { color: #999; font-size: 13px; margin: 0; }

  .profile-meta {
    text-align: left;

    div {
      font-size: 13px;
      color: #666;
      padding: 6px 0;
      border-bottom: 1px solid #f5f5f5;

      span { color: #999; display: inline-block; width: 50px; }
    }
  }
}

.role-list, .perm-list { display: flex; flex-wrap: wrap; }
</style>
