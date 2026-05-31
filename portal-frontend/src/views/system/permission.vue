<template>
  <div class="system-page">
    <div class="page-header">
      <h2>权限管理</h2>
      <el-button type="primary" @click="handleAdd(0)">
        <el-icon><Plus /></el-icon> 新增权限
      </el-button>
    </div>

    <el-card>
      <el-table :data="treeData" border row-key="id" v-loading="loading" default-expand-all>
        <el-table-column prop="name" label="权限名称" min-width="200">
          <template #default="{ row }">
            <el-icon v-if="row.type === 'menu' && row.parentId === 0" style="margin-right: 4px"><Menu /></el-icon>
            <el-icon v-else-if="row.type === 'menu'" style="margin-right: 4px"><Document /></el-icon>
            <el-icon v-else-if="row.type === 'button'" style="margin-right: 4px"><Pointer /></el-icon>
            <el-icon v-else style="margin-right: 4px"><Connection /></el-icon>
            {{ row.name }}
          </template>
        </el-table-column>
        <el-table-column prop="code" label="权限标识" width="180" />
        <el-table-column prop="type" label="类型" width="90">
          <template #default="{ row }">
            <el-tag :type="row.type === 'menu' ? '' : row.type === 'button' ? 'warning' : 'info'" size="small">
              {{ typeMap[row.type] || row.type }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" width="160" />
        <el-table-column prop="icon" label="图标" width="80" />
        <el-table-column prop="sort" label="排序" width="70" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" link @click="handleAdd(row.id)">新增</el-button>
            <el-button size="small" link @click="handleEdit(row)">编辑</el-button>
            <el-popconfirm title="确定删除该权限吗？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button size="small" link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑权限' : '新增权限'" width="550px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="上级权限">
          <el-tree-select
            v-model="form.parentId"
            :data="[{ id: 0, name: '顶级权限', children: treeData }]"
            :props="{ label: 'name', children: 'children', value: 'id' }"
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="权限名称" required>
          <el-input v-model="form.name" placeholder="请输入权限名称" />
        </el-form-item>
        <el-form-item label="权限标识">
          <el-input v-model="form.code" placeholder="如: system:user:list" />
        </el-form-item>
        <el-form-item label="类型" required>
          <el-radio-group v-model="form.type">
            <el-radio value="menu">菜单</el-radio>
            <el-radio value="button">按钮</el-radio>
            <el-radio value="api">接口</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="路由路径" v-if="form.type === 'menu'">
          <el-input v-model="form.path" placeholder="如: /dashboard" />
        </el-form-item>
        <el-form-item label="图标" v-if="form.type === 'menu'">
          <el-input v-model="form.icon" placeholder="Element Plus 图标名" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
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
import { Plus, Menu, Document, Pointer, Connection } from '@element-plus/icons-vue'
import { getPermissionTree, addPermission, updatePermission, deletePermission } from '@/api/system'

const typeMap = { menu: '菜单', button: '按钮', api: '接口' }

const loading = ref(false)
const submitLoading = ref(false)
const treeData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({ parentId: 0, name: '', code: '', type: 'menu', path: '', icon: '', sort: 0, status: 1 })

const loadData = async () => {
  loading.value = true
  try {
    const { data } = await getPermissionTree()
    treeData.value = buildTree(data)
  } finally {
    loading.value = false
  }
}

const buildTree = (list, parentId = 0) => {
  return list
    .filter(item => item.parentId === parentId)
    .map(item => ({ ...item, children: buildTree(list, item.id) }))
}

const handleAdd = (parentId) => {
  isEdit.value = false
  form.value = { parentId, name: '', code: '', type: 'menu', path: '', icon: '', sort: 0, status: 1 }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.value.name) return ElMessage.warning('请输入权限名称')
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updatePermission(form.value)
      ElMessage.success('修改成功')
    } else {
      await addPermission(form.value)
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

const handleDelete = async (id) => {
  try {
    await deletePermission(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '删除失败')
  }
}

onMounted(loadData)
</script>

<style scoped>
.system-page { padding: 20px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
</style>
