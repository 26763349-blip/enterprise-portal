<template>
  <div class="todo-page">
    <el-card shadow="hover">
      <template #header>
        <div class="page-header">
          <span>待办任务</span>
        </div>
      </template>

      <!-- 筛选栏 -->
      <div class="filter-bar">
        <el-radio-group v-model="filter.status" @change="loadData">
          <el-radio-button value="all">全部</el-radio-button>
          <el-radio-button value="pending">待处理</el-radio-button>
          <el-radio-button value="done">已处理</el-radio-button>
        </el-radio-group>
        <el-select v-model="filter.source" placeholder="来源系统" clearable style="width: 150px; margin-left: 16px" @change="loadData">
          <el-option label="OA 系统" value="oa" />
          <el-option label="HR 系统" value="hr" />
          <el-option label="ERP 系统" value="erp" />
          <el-option label="项目管理" value="pm" />
        </el-select>
      </div>

      <!-- 待办列表 -->
      <el-table :data="todoList" stripe style="margin-top: 16px">
        <el-table-column prop="title" label="待办标题" min-width="300" />
        <el-table-column prop="source" label="来源" width="100" />
        <el-table-column prop="applicant" label="发起人" width="100" />
        <el-table-column prop="deadline" label="截止日期" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'pending' ? 'warning' : 'success'" size="small">
              {{ row.status === 'pending' ? '待处理' : '已处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'pending'"
              type="primary"
              size="small"
              @click="handleTodo(row)"
            >
              处理
            </el-button>
            <el-button size="small" text type="primary" @click="viewDetail(row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        style="margin-top: 16px; justify-content: flex-end"
        background
        layout="total, prev, pager, next"
        :total="50"
        :page-size="10"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'

const filter = reactive({ status: 'all', source: '' })

const todoList = ref([
  { id: 1, title: 'Q2 部门预算审批', source: 'OA', applicant: '李总', deadline: '2026-06-01', status: 'pending' },
  { id: 2, title: '新员工入职审批 - 张三', source: 'HR', applicant: 'HR 王芳', deadline: '2026-06-02', status: 'pending' },
  { id: 3, title: '供应商合同评审', source: 'ERP', applicant: '采购部 陈磊', deadline: '2026-06-05', status: 'pending' },
  { id: 4, title: '项目立项申请 - Portal 2.0', source: 'PM', applicant: '技术部 刘洋', deadline: '2026-06-10', status: 'pending' },
  { id: 5, title: '服务器资源申请', source: 'IT', applicant: '运维组 赵强', deadline: '2026-06-08', status: 'done' },
  { id: 6, title: '报销审批 - 5月差旅费', source: 'OA', applicant: '销售部 孙丽', deadline: '2026-05-30', status: 'done' },
  { id: 7, title: '权限变更申请', source: 'HR', applicant: '技术部 王明', deadline: '2026-05-28', status: 'done' }
])

function loadData() {
  // TODO: 调用 API
}

function handleTodo(row) {
  // TODO: 处理待办逻辑
}

function viewDetail(row) {
  // TODO: 查看详情
}
</script>

<style scoped>
.filter-bar { display: flex; align-items: center; }
.page-header { font-size: 16px; font-weight: 500; }
</style>
