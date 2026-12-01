<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { apiRequest } from '../api/request'
import { hasPermission } from '../auth/session'

const keyword = ref('')
const statusFilter = ref('全部状态')
const dialogVisible = ref(false)
const loading = ref(false)
const loadError = ref('')
const editingId = ref(null)
const currentRoleNames = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const form = reactive({ name: '', account: '', email: '', roleIds: [], password: '' })
const users = ref([])
const roles = ref([])
const filteredUsers = computed(() => users.value.filter((user) => {
  const matchesKeyword = `${user.name} ${user.account} ${user.email}`.toLowerCase().includes(keyword.value.toLowerCase())
  const matchesStatus = statusFilter.value === '全部状态' || user.status === statusFilter.value
  return matchesKeyword && matchesStatus
}))
const visibleUsers = computed(() => filteredUsers.value.slice((currentPage.value - 1) * pageSize.value, currentPage.value * pageSize.value))

watch([keyword, statusFilter], () => { currentPage.value = 1 })

function toggleStatus(user) {
  updateStatus(user)
}

async function loadUsers() {
  loading.value = true
  loadError.value = ''
  try {
    const response = await apiRequest('/api/users')
    if (!response.ok) throw new Error('用户列表读取失败')
    const rows = await response.json()
    // 将后端字段转换成表格展示字段；启用状态在界面上显示为中文标签。
    users.value = rows.map((user) => ({
      id: user.id,
      name: user.name,
      account: user.account,
      email: user.email,
      roleIds: user.roleIds,
      roles: user.roles,
      status: user.enabled ? '启用' : '停用',
      joined: user.createdAt.slice(0, 10),
    }))
  } catch (error) {
    loadError.value = error.message || '用户列表读取失败'
  } finally {
    loading.value = false
  }
}

async function loadRoles() {
  // 角色分配单独授权；没有权限时不请求受保护的选项接口。
  if (!hasPermission('users:assign-roles')) return

  try {
    const response = await apiRequest('/api/users/assignable-roles')
    if (!response.ok) throw new Error('角色列表读取失败')
    roles.value = (await response.json()).filter((role) => role.enabled)
  } catch (error) {
    ElMessage.error(error.message || '角色列表读取失败')
  }
}

function openCreate() {
  if (!hasPermission('users:assign-roles')) {
    ElMessage.warning('需要用户角色分配权限才能新增用户')
    return
  }
  editingId.value = null
  currentRoleNames.value = []
  Object.assign(form, { name: '', account: '', email: '', roleIds: [], password: '' })
  dialogVisible.value = true
}

function openEdit(user) {
  editingId.value = user.id
  currentRoleNames.value = [...user.roles]
  Object.assign(form, { name: user.name, account: user.account, email: user.email, roleIds: [...user.roleIds], password: '' })
  dialogVisible.value = true
}

function clearPassword() {
  form.password = ''
}

async function saveUser() {
  const requiredValues = [form.name, form.account, form.email]
  if (!editingId.value) requiredValues.push(form.password)
  if (requiredValues.some((value) => !value.trim()) || form.roleIds.length === 0) {
    ElMessage.warning('请填写所有信息')
    return
  }
  try {
    const response = await apiRequest(editingId.value ? `/api/users/${editingId.value}` : '/api/users', {
      method: editingId.value ? 'PUT' : 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(editingId.value
        ? { name: form.name, account: form.account, email: form.email, roleIds: form.roleIds }
        : form),
    })
    if (!response.ok) {
      const error = await response.json().catch(() => ({}))
      throw new Error(error.detail || error.message || '保存失败')
    }
    ElMessage.success(editingId.value ? '用户已更新' : '用户已新增')
    dialogVisible.value = false
    await loadUsers()
    if (hasPermission('users:assign-roles')) await loadRoles()
  } catch (error) {
    ElMessage.error(error.message || '保存失败')
  }
}

async function updateStatus(user) {
  try {
    // 发送目标状态，而不是“切换”命令，避免重复请求导致状态意外反转。
    const response = await apiRequest(`/api/users/${user.id}/status`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ enabled: user.status !== '启用' }),
    })
    if (!response.ok) throw new Error('状态更新失败')
    await loadUsers()
    ElMessage.success('用户状态已更新')
  } catch (error) {
    ElMessage.error(error.message || '状态更新失败')
  }
}

async function removeUser(user) {
  try {
    // 删除会永久移除记录，先让操作者确认对象。
    await ElMessageBox.confirm(`确定删除 ${user.name} 吗？`, '删除用户', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消',
    })
    const response = await apiRequest(`/api/users/${user.id}`, { method: 'DELETE' })
    if (!response.ok) throw new Error('删除失败')
    await loadUsers()
    ElMessage.success('用户已删除')
  } catch (error) {
    if (error === 'cancel' || error === 'close') return
    ElMessage.error(error.message || '删除失败')
  }
}

onMounted(() => {
  loadUsers()
  loadRoles()
})
</script>

<template>
  <div class="page-view">
    <div class="page-heading">
      <h1>用户管理</h1>
      <div class="page-heading-actions">
        <el-button v-if="hasPermission('users:create') && hasPermission('users:assign-roles')" type="primary" :icon="Plus" @click="openCreate">新增用户</el-button>
      </div>
    </div>

    <el-card shadow="never">
      <el-alert v-if="loadError" class="load-error" :title="loadError" type="error" :closable="false" />
      <div class="toolbar-row">
        <div class="toolbar-filters">
          <el-input v-model="keyword" clearable placeholder="搜索姓名、账号或邮箱" :prefix-icon="Search" />
          <el-select v-model="statusFilter" aria-label="用户状态筛选">
            <el-option label="全部状态" value="全部状态" />
            <el-option label="启用" value="启用" />
            <el-option label="停用" value="停用" />
          </el-select>
        </div>
        <span class="result-count">共 {{ filteredUsers.length }} 位用户</span>
      </div>
      <el-table v-loading="loading" :data="visibleUsers" stripe>
        <el-table-column label="用户" min-width="190">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="40">{{ row.name.slice(0, 1) }}</el-avatar>
              <div><strong>{{ row.name }}</strong><span>{{ row.account }}</span></div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="220" />
        <el-table-column label="角色" min-width="180"><template #default="{ row }">{{ row.roles.join('、') }}</template></el-table-column>
        <el-table-column prop="joined" label="加入时间" min-width="140" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }"><el-tag :type="row.status === '启用' ? 'success' : 'info'" effect="light">{{ row.status }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="205" fixed="right">
          <template #default="{ row }">
            <el-button v-if="hasPermission('users:update')" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="hasPermission('users:status')" link :type="row.status === '启用' ? 'danger' : 'primary'" @click="toggleStatus(row)">{{ row.status === '启用' ? '停用' : '启用' }}</el-button>
            <el-button v-if="hasPermission('users:delete')" link type="danger" @click="removeUser(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="table-footer"><el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize" background layout="total, sizes, prev, pager, next" :page-sizes="[10, 20, 50]" :total="filteredUsers.length" /></div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑用户' : '新增用户'" width="520px" :close-on-click-modal="false" @closed="clearPassword">
      <el-form label-position="top">
        <el-form-item label="姓名"><el-input v-model="form.name" placeholder="请输入姓名" /></el-form-item>
        <el-form-item label="登录账号"><el-input v-model="form.account" placeholder="请输入登录账号" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" placeholder="请输入邮箱" /></el-form-item>
        <el-form-item v-if="!editingId" label="初始密码"><el-input v-model="form.password" type="password" show-password autocomplete="new-password" placeholder="至少 8 个字符" minlength="8" maxlength="72" /></el-form-item>
        <el-form-item v-if="hasPermission('users:assign-roles')" label="角色"><el-select v-model="form.roleIds" multiple placeholder="请选择一个或多个角色" style="width: 100%"><el-option v-for="role in roles" :key="role.id" :label="role.name" :value="role.id" /></el-select></el-form-item>
        <el-form-item v-else label="角色"><span>{{ currentRoleNames.join('、') }}</span></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="saveUser">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<style scoped>
.result-count { color: var(--admin-muted); font-size: 15px; white-space: nowrap; }
.load-error { margin-bottom: 18px; }
.user-cell { display: flex; align-items: center; gap: 12px; }
.user-cell .el-avatar { flex: 0 0 auto; background: #e5f2ed; color: #286b58; font-weight: 700; }
.user-cell div { display: flex; flex-direction: column; gap: 4px; }
.user-cell strong { color: var(--admin-ink); font-size: 15px; }
.user-cell span { color: var(--admin-muted); font-size: 15px; }
</style>
