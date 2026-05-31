<template>
  <div class="system-page">
    <div class="page-header">
      <h2>用户管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon> 新增用户
      </el-button>
    </div>

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="用户名">
          <el-input v-model="queryParams.username" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="queryParams.name" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 100px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="deptId" label="部门ID" width="80" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button size="small" link @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" link @click="handleToggleStatus(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-popconfirm title="确定重置密码为 123456 吗？" @confirm="handleResetPwd(row.id)">
              <template #reference>
                <el-button size="small" link>重置密码</el-button>
              </template>
            </el-popconfirm>
            <el-popconfirm title="确定删除该用户吗？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button size="small" link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑用户' : '新增用户'" width="550px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="用户名" required>
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="姓名" required>
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="密码" v-if="!isEdit">
          <el-input v-model="form.password" placeholder="不填则默认 123456" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="部门">
          <el-tree-select
            v-model="form.deptId"
            :data="[{ id: 0, name: '请选择', children: deptTree }]"
            :props="{ label: 'name', children: 'children', value: 'id' }"
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.roleIds" multiple placeholder="请选择角色" style="width: 100%">
            <el-option v-for="role in roleList" :key="role.id" :label="role.name" :value="role.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getUserPage, getUserDetail, addUser, updateUser,
  updateUserStatus, resetUserPassword, deleteUser,
  getDeptTree, getRoleList
} from '@/api/system'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const deptTree = ref([])
const roleList = ref([])

const queryParams = ref({ pageNum: 1, pageSize: 10, username: '', name: '', status: null })
const form = ref({ username: '', name: '', password: '', email: '', phone: '', deptId: null, roleIds: [], status: 1 })

const loadData = async () => {
  loading.value = true
  try {
    const { data } = await getUserPage(queryParams.value)
    tableData.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const loadDeptTree = async () => {
  const { data } = await getDeptTree()
  deptTree.value = buildTree(data)
}

const loadRoleList = async () => {
  const { data } = await getRoleList()
  roleList.value = data
}

const buildTree = (list, parentId = 0) => {
  return list
    .filter(item => item.parentId === parentId)
    .map(item => ({ ...item, children: buildTree(list, item.id) }))
}

const handleSearch = () => {
  queryParams.value.pageNum = 1
  loadData()
}

const resetQuery = () => {
  queryParams.value = { pageNum: 1, pageSize: 10, username: '', name: '', status: null }
  loadData()
}

const handleAdd = () => {
  isEdit.value = false
  form.value = { username: '', name: '', password: '', email: '', phone: '', deptId: null, roleIds: [], status: 1 }
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  isEdit.value = true
  try {
    const { data } = await getUserDetail(row.id)
    form.value = {
      id: row.id,
      username: data.username || row.username,
      name: data.name || row.name,
      email: data.email || row.email,
      phone: data.phone || row.phone,
      deptId: data.deptId || row.deptId,
      roleIds: data.roleIds || [],
      status: data.status ?? row.status
    }
    dialogVisible.value = true
  } catch (e) {
    // 使用行数据
    form.value = { ...row, roleIds: [], deptId: row.deptId }
    dialogVisible.value = true
  }
}

const handleSubmit = async () => {
  if (!form.value.username) return ElMessage.warning('请输入用户名')
  if (!form.value.name) return ElMessage.warning('请输入姓名')
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateUser(form.value.id, form.value)
      ElMessage.success('修改成功')
    } else {
      await addUser(form.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

const handleToggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  try {
    await updateUserStatus(row.id, newStatus)
    ElMessage.success(newStatus === 1 ? '已启用' : '已禁用')
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '操作失败')
  }
}

const handleResetPwd = async (id) => {
  try {
    await resetUserPassword(id)
    ElMessage.success('密码已重置为 123456')
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '操作失败')
  }
}

const handleDelete = async (id) => {
  try {
    await deleteUser(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '删除失败')
  }
}

onMounted(() => {
  loadData()
  loadDeptTree()
  loadRoleList()
})
</script>

<style scoped>
.system-page { padding: 20px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.search-card { margin-bottom: 16px; }
.pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
