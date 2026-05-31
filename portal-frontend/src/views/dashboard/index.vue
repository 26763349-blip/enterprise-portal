<template>
  <div class="dashboard">
    <!-- 顶部欢迎区 -->
    <el-row :gutter="20" class="welcome-row">
      <el-col :span="16">
        <div class="welcome-card">
          <h2>{{ greeting }}，{{ userStore.userInfo?.name || '用户' }}</h2>
          <p>{{ currentDate }} · {{ userStore.userInfo?.deptName || '' }}</p>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stat-card">
          <div class="stat-item">
            <el-icon :size="28" color="#409eff"><List /></el-icon>
            <div>
              <span class="stat-num">{{ todoCount }}</span>
              <span class="stat-label">待办事项</span>
            </div>
          </div>
          <div class="stat-item">
            <el-icon :size="28" color="#e6a23c"><Bell /></el-icon>
            <div>
              <span class="stat-num">{{ noticeCount }}</span>
              <span class="stat-label">未读通知</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 快捷入口 -->
    <el-row :gutter="20" class="section-row">
      <el-col :span="24">
        <h3 class="section-title">快捷入口</h3>
      </el-col>
    </el-row>
    <el-row :gutter="16" class="section-row">
      <el-col :span="4" v-for="app in quickApps" :key="app.name">
        <div class="quick-app" @click="$router.push(app.path)">
          <el-icon :size="32" :color="app.color">
            <component :is="app.icon" />
          </el-icon>
          <span>{{ app.name }}</span>
        </div>
      </el-col>
    </el-row>

    <!-- 双栏：待办 + 公告 -->
    <el-row :gutter="20" class="section-row">
      <el-col :span="14">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>我的待办</span>
              <el-button text type="primary" @click="$router.push('/todo')">查看全部</el-button>
            </div>
          </template>
          <el-empty v-if="!todoList.length" description="暂无待办" :image-size="80" />
          <div v-else class="todo-list">
            <div
              v-for="item in todoList"
              :key="item.id"
              class="todo-item"
            >
              <el-tag :type="item.priorityType || (item.urgent ? 'danger' : 'info')" size="small">
                {{ item.priorityLabel || item.source }}
              </el-tag>
              <span class="todo-title">{{ item.title }}</span>
              <span class="todo-time">{{ item.deadline }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>最新公告</span>
              <el-button text type="primary" @click="$router.push('/notice')">查看全部</el-button>
            </div>
          </template>
          <div class="notice-list">
            <div
              v-for="item in noticeList"
              :key="item.id"
              class="notice-item"
            >
              <el-tag
                :type="item.top ? 'warning' : 'success'"
                size="small"
                effect="plain"
              >
                {{ item.top ? '置顶' : '通知' }}
              </el-tag>
              <span class="notice-title">{{ item.title }}</span>
              <span class="notice-time">{{ item.date }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getDashboard } from '@/api/user'

const userStore = useUserStore()

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 12) return '上午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const currentDate = computed(() => {
  const d = new Date()
  const days = ['日', '一', '二', '三', '四', '五', '六']
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日 星期${days[d.getDay()]}`
})

const todoCount = ref(0)
const noticeCount = ref(0)
const todoList = ref([])
const noticeList = ref([])

const quickApps = [
  { name: '待办任务', icon: 'List', color: '#409eff', path: '/todo' },
  { name: '新闻通知', icon: 'Bell', color: '#e6a23c', path: '/notice' },
  { name: '应用广场', icon: 'Grid', color: '#67c23a', path: '/apps' },
  { name: '个人中心', icon: 'User', color: '#909399', path: '/profile' },
  { name: '组织架构', icon: 'OfficeBuilding', color: '#f56c6c', path: '/system/org' },
  { name: '角色权限', icon: 'Stamp', color: '#b37feb', path: '/system/role' }
]

function formatDate(str) {
  if (!str) return ''
  const d = new Date(str)
  return `${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const priorityMap = { 3: '特急', 2: '紧急', 1: '普通' }
const priorityType = { 3: 'danger', 2: 'warning', 1: 'info' }

onMounted(async () => {
  try {
    const res = await getDashboard()
    if (res.code === 0) {
      const data = res.data
      todoCount.value = data.todoStats?.pending || 0
      noticeCount.value = data.noticeStats?.unread || 0
      todoList.value = (data.recentTodos || []).map(item => ({
        ...item,
        deadline: formatDate(item.deadline),
        urgent: item.priority >= 2,
        priorityLabel: priorityMap[item.priority] || '普通',
        priorityType: priorityType[item.priority] || 'info'
      }))
      noticeList.value = (data.recentNotices || []).map(item => ({
        ...item,
        date: formatDate(item.createTime)
      }))
    }
  } catch (e) {
    // 后端未启动时使用模拟数据
    todoCount.value = 5
    noticeCount.value = 3
    todoList.value = [
      { id: 1, title: 'Q2 部门预算审批', source: 'OA', urgent: true, deadline: '06-01' },
      { id: 2, title: '新员工入职审批 - 张三', source: 'HR', urgent: true, deadline: '06-02' },
      { id: 3, title: '供应商合同评审', source: 'ERP', urgent: false, deadline: '06-05' },
      { id: 4, title: '项目立项申请 - Portal 2.0', source: 'PM', urgent: false, deadline: '06-10' },
      { id: 5, title: '服务器资源申请', source: 'IT', urgent: false, deadline: '06-08' }
    ]
    noticeList.value = [
      { id: 1, title: '关于端午节放假安排的通知', top: true, date: '05-28' },
      { id: 2, title: '2026 年度体检预约通知', top: true, date: '05-25' },
      { id: 3, title: '企业门户系统上线公告', top: false, date: '05-20' }
    ]
  }
})
</script>

<style scoped lang="scss">
.dashboard {
  .welcome-row {
    margin-bottom: 20px;
  }

  .welcome-card {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 12px;
    padding: 30px;
    color: #fff;

    h2 { margin-bottom: 6px; font-size: 22px; }
    p { opacity: 0.8; font-size: 14px; }
  }

  .stat-card {
    background: #fff;
    border-radius: 12px;
    padding: 24px;
    display: flex;
    justify-content: space-around;
    height: 100%;

    .stat-item {
      display: flex;
      align-items: center;
      gap: 12px;

      .stat-num {
        display: block;
        font-size: 24px;
        font-weight: 500;
        color: #333;
      }
      .stat-label {
        font-size: 12px;
        color: #999;
      }
    }
  }

  .section-row { margin-bottom: 20px; }

  .section-title {
    font-size: 16px;
    font-weight: 500;
    color: #333;
    margin-bottom: 12px;
  }

  .quick-app {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
    padding: 20px 0;
    background: #fff;
    border-radius: 10px;
    cursor: pointer;
    transition: box-shadow 0.2s;

    &:hover {
      box-shadow: 0 4px 12px rgba(0,0,0,0.1);
    }

    span { font-size: 13px; color: #666; }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: 500;
  }

  .todo-list, .notice-list {
    .todo-item, .notice-item {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 10px 0;
      border-bottom: 1px solid #f0f0f0;

      &:last-child { border-bottom: none; }

      .todo-title, .notice-title {
        flex: 1;
        font-size: 14px;
        color: #333;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .todo-time, .notice-time {
        font-size: 12px;
        color: #999;
        white-space: nowrap;
      }
    }
  }
}
</style>
