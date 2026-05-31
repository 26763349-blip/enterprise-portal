<template>
  <div class="apps-page">
    <el-card shadow="hover">
      <template #header>
        <div class="page-header">
          <span>应用广场</span>
          <el-input
            v-model="searchText"
            placeholder="搜索应用..."
            prefix-icon="Search"
            style="width: 260px"
            clearable
          />
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="6" v-for="app in filteredApps" :key="app.name">
          <div class="app-card" @click="openApp(app)">
            <el-icon :size="40" :color="app.color">
              <component :is="app.icon" />
            </el-icon>
            <h4>{{ app.name }}</h4>
            <p>{{ app.desc }}</p>
            <el-tag size="small" type="info">{{ app.category }}</el-tag>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const searchText = ref('')

const apps = ref([
  { name: 'OA 办公系统', icon: 'Document', color: '#409eff', desc: '流程审批、公文管理', category: '办公协作' },
  { name: 'HR 人事系统', icon: 'UserFilled', color: '#67c23a', desc: '人事档案、考勤管理', category: '人事管理' },
  { name: 'ERP 管理系统', icon: 'Goods', color: '#e6a23c', desc: '采购、库存、财务', category: '业务管理' },
  { name: 'CRM 客户系统', icon: 'ChatDotRound', color: '#f56c6c', desc: '客户管理、商机跟进', category: '业务管理' },
  { name: '项目管理', icon: 'DataAnalysis', color: '#909399', desc: '项目进度、任务分配', category: '项目管理' },
  { name: '知识库', icon: 'Reading', color: '#b37feb', desc: '文档共享、知识沉淀', category: '办公协作' },
  { name: '考勤系统', icon: 'Clock', color: '#36cfc9', desc: '打卡、排班、假期', category: '人事管理' },
  { name: '财务报销', icon: 'Money', color: '#ff85c0', desc: '报销申请、费用管理', category: '业务管理' }
])

const filteredApps = computed(() => {
  if (!searchText.value) return apps.value
  const kw = searchText.value.toLowerCase()
  return apps.value.filter(a => a.name.includes(kw) || a.desc.includes(kw))
})

function openApp(app) {
  // TODO: 通过 SSO Token 跳转到子系统
  window.open(app.url || '#', '_blank')
}
</script>

<style scoped lang="scss">
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: 500;
}

.app-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 28px 16px;
  background: #fafafa;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 20px;

  &:hover {
    background: #fff;
    box-shadow: 0 4px 16px rgba(0,0,0,0.08);
    transform: translateY(-2px);
  }

  h4 { font-size: 15px; margin: 0; color: #333; }
  p { font-size: 12px; color: #999; margin: 0; text-align: center; }
}
</style>
