<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Folder, Key, Menu, Plus } from '@element-plus/icons-vue'
import { apiRequest } from '../api/request'
import { hasPermission } from '../auth/session'

const activeTab = ref('菜单权限')
const permissions = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const editingId = ref(null)
const form = reactive({ name: '', type: '菜单', code: '', route: '' })
const menuRows = computed(() => permissions.value.filter((permission) => permission.type === '菜单'))
const buttonRows = computed(() => permissions.value.filter((permission) => permission.type === '操作'))
const groupCount = computed(() => new Set(permissions.value.map((permission) => permission.route.split('/')[1]).filter(Boolean)).size)

async function readError(response, fallback) {
  const body = await response.json().catch(() => ({}))
  return body.detail || body.message || fallback
}

async function loadPermissions() {
  loading.value = true
  try {
    const response = await apiRequest('/api/permissions')
    if (!response.ok) throw new Error(await readError(response, '权限列表读取失败'))
    permissions.value = await response.json()
  } catch (error) {
    ElMessage.error(error.message || '权限列表读取失败')
  } finally {
    loading.value = false
  }
}

function resetForm() {
  editingId.value = null
  Object.assign(form, { name: '', type: '菜单', code: '', route: '' })
}

function openCreate() {
  resetForm()
  dialogVisible.value = true
}

function openEdit(permission) {
  editingId.value = permission.id
  Object.assign(form, { name: permission.name, type: permission.type, code: permission.code, route: permission.route })
  dialogVisible.value = true
}

async function savePermission() {
  if (!form.name.trim() || !form.code.trim()) {
    ElMessage.warning('请填写权限名称和标识')
    return
  }
  try {
    const response = await apiRequest(editingId.value ? `/api/permissions/${editingId.value}` : '/api/permissions', {
      method: editingId.value ? 'PUT' : 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(form),
    })
    if (!response.ok) throw new Error(await readError(response, '权限保存失败'))
    ElMessage.success(editingId.value ? '权限已更新' : '权限已新增')
    dialogVisible.value = false
    await loadPermissions()
  } catch (error) {
    ElMessage.error(error.message || '权限保存失败')
  }
}

async function toggleStatus(permission) {
  try {
    const response = await apiRequest(`/api/permissions/${permission.id}/status`, { method: 'PATCH' })
    if (!response.ok) throw new Error(await readError(response, '状态更新失败'))
    await loadPermissions()
    ElMessage.success(permission.enabled ? '权限已停用' : '权限已启用')
  } catch (error) {
    ElMessage.error(error.message || '状态更新失败')
  }
}

async function removePermission(permission) {
  try {
    await ElMessageBox.confirm(`确定删除“${permission.name}”吗？删除后会从角色授权中移除。`, '删除权限', {
      type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消',
    })
    const response = await apiRequest(`/api/permissions/${permission.id}`, { method: 'DELETE' })
    if (!response.ok) throw new Error(await readError(response, '删除失败'))
    await loadPermissions()
    ElMessage.success('权限已删除')
  } catch (error) {
    if (error === 'cancel' || error === 'close') return
    ElMessage.error(error.message || '删除失败')
  }
}

onMounted(loadPermissions)
</script>

<template>
  <div class="page-view">
    <div class="page-heading"><h1>权限菜单</h1><div class="page-heading-actions"><el-button v-if="hasPermission('permissions:create')" type="primary" :icon="Plus" @click="openCreate">新增权限</el-button></div></div>
    <el-row :gutter="18" class="permission-summary">
      <el-col :xs="24" :sm="8"><el-card shadow="never"><div class="summary-item"><el-icon><Menu /></el-icon><div><strong>{{ menuRows.length }}</strong><span>菜单权限</span></div></div></el-card></el-col>
      <el-col :xs="24" :sm="8"><el-card shadow="never"><div class="summary-item"><el-icon><Key /></el-icon><div><strong>{{ buttonRows.length }}</strong><span>操作权限</span></div></div></el-card></el-col>
      <el-col :xs="24" :sm="8"><el-card shadow="never"><div class="summary-item"><el-icon><Folder /></el-icon><div><strong>{{ groupCount }}</strong><span>权限分组</span></div></div></el-card></el-col>
    </el-row>
    <el-card shadow="never">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="菜单权限" name="菜单权限"><el-table v-loading="loading" :data="menuRows" row-key="id" stripe>
          <el-table-column prop="name" label="名称" min-width="150" />
          <el-table-column label="类型" width="100"><template #default="{ row }"><el-tag type="primary" effect="light">{{ row.type }}</el-tag></template></el-table-column>
          <el-table-column prop="code" label="权限标识" min-width="180" />
          <el-table-column label="路由地址" min-width="140"><template #default="{ row }">{{ row.route || '—' }}</template></el-table-column>
          <el-table-column prop="roles" label="授权角色" min-width="200" />
          <el-table-column label="状态" width="90"><template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'info'" effect="light">{{ row.enabled ? '启用' : '停用' }}</el-tag></template></el-table-column>
          <el-table-column label="操作" width="220" fixed="right"><template #default="{ row }"><el-button v-if="hasPermission('permissions:update')" link type="primary" @click="openEdit(row)">编辑</el-button><el-button v-if="hasPermission('permissions:status') && !row.builtIn" link type="primary" @click="toggleStatus(row)">{{ row.enabled ? '停用' : '启用' }}</el-button><el-button v-if="hasPermission('permissions:delete') && !row.builtIn" link type="danger" @click="removePermission(row)">删除</el-button><span v-if="row.builtIn" class="built-in-hint">系统权限受保护</span></template></el-table-column>
        </el-table></el-tab-pane>
        <el-tab-pane label="操作权限" name="操作权限"><el-table v-loading="loading" :data="buttonRows" row-key="id" stripe>
          <el-table-column prop="name" label="操作名称" min-width="160" />
          <el-table-column prop="code" label="权限标识" min-width="190" />
          <el-table-column prop="roles" label="授权角色" min-width="220" />
          <el-table-column label="状态" width="90"><template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'info'" effect="light">{{ row.enabled ? '启用' : '停用' }}</el-tag></template></el-table-column>
          <el-table-column label="操作" width="220" fixed="right"><template #default="{ row }"><el-button v-if="hasPermission('permissions:update')" link type="primary" @click="openEdit(row)">编辑</el-button><el-button v-if="hasPermission('permissions:status') && !row.builtIn" link type="primary" @click="toggleStatus(row)">{{ row.enabled ? '停用' : '启用' }}</el-button><el-button v-if="hasPermission('permissions:delete') && !row.builtIn" link type="danger" @click="removePermission(row)">删除</el-button><span v-if="row.builtIn" class="built-in-hint">系统权限受保护</span></template></el-table-column>
        </el-table></el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑权限' : '新增权限'" width="520px" :close-on-click-modal="false">
      <el-form label-position="top">
        <el-form-item label="权限名称"><el-input v-model="form.name" placeholder="例如：用户新增" /></el-form-item>
        <el-form-item label="权限类型"><el-select v-model="form.type" style="width: 100%"><el-option label="菜单" value="菜单" /><el-option label="操作" value="操作" /></el-select></el-form-item>
        <el-form-item label="权限标识"><el-input v-model="form.code" placeholder="例如：users:create" /></el-form-item>
        <el-form-item label="路由地址"><el-input v-model="form.route" :disabled="form.type === '操作'" :placeholder="form.type === '操作' ? '操作权限不需要路由' : '/example'" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="savePermission">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<style scoped>
.permission-summary { row-gap: 16px; }
.summary-item { display: flex; align-items: center; gap: 16px; }
.summary-item > .el-icon { display: grid; width: 48px; height: 48px; border-radius: 12px; place-items: center; background: #e5f2ed; color: #2b8069; font-size: 23px; }
.summary-item div { display: flex; flex-direction: column; gap: 4px; }
.summary-item strong { font-size: 25px; line-height: 1; }
.summary-item span { color: var(--admin-muted); font-size: 15px; }
.built-in-hint { color: var(--admin-muted); font-size: 12px; }
</style>
