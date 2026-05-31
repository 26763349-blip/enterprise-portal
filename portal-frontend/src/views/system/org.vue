<template>
  <div class="system-page">
    <div class="page-header">
      <h2>组织架构</h2>
      <el-button type="primary" @click="handleAdd(0)">
        <el-icon><Plus /></el-icon> 新增部门
      </el-button>
    </div>

    <el-card class="tree-card">
      <el-input v-model="filterText" placeholder="搜索部门名称" clearable style="width: 300px; margin-bottom: 16px" />

      <el-tree
        ref="treeRef"
        :data="treeData"
        :props="{ label: 'name', children: 'children' }"
        :filter-node-method="filterNode"
        node-key="id"
        default-expand-all
        highlight-current
        :expand-on-click-node="false"
      >
        <template #default="{ node, data }">
          <div class="tree-node">
            <div class="node-info">
              <el-icon v-if="data.parentId === 0"><OfficeBuilding /></el-icon>
              <el-icon v-else><Share /></el-icon>
              <span class="node-name">{{ data.name }}</span>
              <el-tag v-if="data.status === 0" type="info" size="small">禁用</el-tag>
              <span class="node-leader" v-if="data.leader">负责人: {{ data.leader }}</span>
            </div>
            <div class="node-actions">
              <el-button size="small" link @click.stop="handleAdd(data.id)">新增</el-button>
              <el-button size="small" link @click.stop="handleEdit(data)">编辑</el-button>
              <el-popconfirm title="确定删除该部门吗？" @confirm="handleDelete(data.id)">
                <template #reference>
                  <el-button size="small" link type="danger">删除</el-button>
                </template>
              </el-popconfirm>
            </div>
          </div>
        </template>
      </el-tree>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑部门' : '新增部门'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="上级部门">
          <el-tree-select
            v-model="form.parentId"
            :data="[{ id: 0, name: '顶级部门', children: treeData }]"
            :props="{ label: 'name', children: 'children', value: 'id' }"
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="部门名称" required>
          <el-input v-model="form.name" placeholder="请输入部门名称" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="form.leader" placeholder="请输入负责人" />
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
        <el-button type="primary" @click="handleSubmit" :loading="loading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, OfficeBuilding, Share } from '@element-plus/icons-vue'
import { getDeptTree, addDept, updateDept, deleteDept } from '@/api/system'

const treeRef = ref()
const treeData = ref([])
const filterText = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const loading = ref(false)
const form = ref({ parentId: 0, name: '', leader: '', sort: 0, status: 1 })

watch(filterText, (val) => {
  treeRef.value?.filter(val)
})

const filterNode = (value, data) => {
  if (!value) return true
  return data.name.includes(value)
}

const loadData = async () => {
  const { data } = await getDeptTree()
  treeData.value = buildTree(data)
}

const buildTree = (list, parentId = 0) => {
  return list
    .filter(item => item.parentId === parentId)
    .map(item => ({ ...item, children: buildTree(list, item.id) }))
}

const handleAdd = (parentId) => {
  isEdit.value = false
  form.value = { parentId, name: '', leader: '', sort: 0, status: 1 }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.value.name) return ElMessage.warning('请输入部门名称')
  loading.value = true
  try {
    if (isEdit.value) {
      await updateDept(form.value)
      ElMessage.success('修改成功')
    } else {
      await addDept(form.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '操作失败')
  } finally {
    loading.value = false
  }
}

const handleDelete = async (id) => {
  try {
    await deleteDept(id)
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
.tree-card { min-height: 400px; }
.tree-node { display: flex; align-items: center; justify-content: space-between; width: 100%; padding: 4px 0; }
.node-info { display: flex; align-items: center; gap: 6px; }
.node-name { font-size: 14px; }
.node-leader { font-size: 12px; color: #999; margin-left: 8px; }
.node-actions { display: flex; gap: 4px; }
</style>
