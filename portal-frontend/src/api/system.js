import request from '@/utils/request'

// ====== 组织架构 ======
export const getDeptTree = () => request.get('/system/dept/tree')
export const addDept = (data) => request.post('/system/dept', data)
export const updateDept = (data) => request.put('/system/dept', data)
export const deleteDept = (id) => request.delete(`/system/dept/${id}`)

// ====== 用户管理 ======
export const getUserPage = (params) => request.get('/system/user/page', { params })
export const getUserDetail = (id) => request.get(`/system/user/${id}`)
export const addUser = (data) => request.post('/system/user', data)
export const updateUser = (id, data) => request.put(`/system/user/${id}`, data)
export const updateUserStatus = (id, status) => request.put(`/system/user/${id}/status`, null, { params: { status } })
export const resetUserPassword = (id) => request.post(`/system/user/${id}/reset-password`)
export const deleteUser = (id) => request.delete(`/system/user/${id}`)

// ====== 角色管理 ======
export const getRolePage = (params) => request.get('/system/role/page', { params })
export const getRoleList = () => request.get('/system/role/list')
export const getRoleDetail = (id) => request.get(`/system/role/${id}`)
export const addRole = (data) => request.post('/system/role', data)
export const updateRole = (id, data) => request.put(`/system/role/${id}`, data)
export const deleteRole = (id) => request.delete(`/system/role/${id}`)

// ====== 权限管理 ======
export const getPermissionTree = () => request.get('/system/permission/tree')
export const addPermission = (data) => request.post('/system/permission', data)
export const updatePermission = (data) => request.put('/system/permission', data)
export const deletePermission = (id) => request.delete(`/system/permission/${id}`)
