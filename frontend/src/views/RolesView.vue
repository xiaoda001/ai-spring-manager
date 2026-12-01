<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { apiRequest } from '../api/request'
import { hasPermission } from '../auth/session'

const roles = ref([])
const permissions = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogMode = ref('create')
const currentRoleId = ref(null)
const currentPage = ref(1)
const pageSize = 10
const selectedPermissions = ref([])
const form = reactive({ name: '', code: '', description: '' })
const dialogTitle = computed(() => ({ create: '新增角色', edit: '编辑角色', permissions: '分配权限' }[dialogMode.value]))
const visibleRoles = computed(() => roles.value.slice((currentPage.value - 1) * pageSize, currentPage.value * pageSize))

async function readError(response, fallback) {
  const body = await response.json().catch(() => ({}))
  return body.detail || body.message || fallback
}

async function loadData() {
  loading.value = true
  try {
    const roleResponse = await apiRequest('/api/roles')
    if (!roleResponse.ok) throw new Error(await readError(roleResponse, '角色列表读取失败'))
    roles.value = await roleResponse.json()
    if (hasPermission('roles:assign-permissions')) {
      const permissionResponse = await apiRequest('/api/roles/assignable-permissions')
      if (!permissionResponse.ok) {
        throw new Error(await readError(permissionResponse, '权限选项读取失败'))
      }
      permissions.value = await permissionResponse.json()
    } else {
      permissions.value = []
    }
  } catch (error) {
    ElMessage.error(error.message || '角色列表读取失败')
  } finally {
    loading.value = false
  }
}

function clearForm() {
  currentRoleId.value = null
  Object.assign(form, { name: '', code: '', description: '' })
  selectedPermissions.value = []
}

function openCreate() {
  clearForm()
  dialogMode.value = 'create'
  dialogVisible.value = true
}

function openEdit(role, mode = 'edit') {
  currentRoleId.value = role.id
  Object.assign(form, { name: role.name, code: role.code, description: role.description })
  selectedPermissions.value = [...role.permissionIds]
  dialogMode.value = mode
  dialogVisible.value = true
}

async function saveRole() {
  if (!form.name.trim() || !form.code.trim()) {
    ElMessage.warning('请填写角色名称和编码')
    return
  }
  const body = { ...form }
  if (hasPermission('roles:assign-permissions')) body.permissionIds = selectedPermissions.value
  const isCreate = dialogMode.value === 'create'
  const url = isCreate ? '/api/roles' : `/api/roles/${currentRoleId.value}`
  try {
    const response = await apiRequest(url, {
      method: isCreate ? 'POST' : 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    })
    if (!response.ok) throw new Error(await readError(response, '角色保存失败'))
    ElMessage.success(dialogMode.value === 'permissions' ? '权限分配已保存' : isCreate ? '角色已新增' : '角色已更新')
    dialogVisible.value = false
    await loadData()
  } catch (error) {
    ElMessage.error(error.message || '角色保存失败')
  }
}

async function toggleRoleStatus(role) {
  try {
    const response = await apiRequest(`/api/roles/${role.id}/status`, { method: 'PATCH' })
    if (!response.ok) throw new Error(await readError(response, '角色状态更新失败'))
    await loadData()
    ElMessage.success(role.enabled ? '角色已停用' : '角色已启用')
  } catch (error) {
    ElMessage.error(error.message || '角色状态更新失败')
  }
}

async function removeRole(role) {
  try {
    await ElMessageBox.confirm(`确定删除角色“${role.name}”吗？`, '删除角色', {
      type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消',
    })
    const response = await apiRequest(`/api/roles/${role.id}`, { method: 'DELETE' })
    if (!response.ok) throw new Error(await readError(response, '角色删除失败'))
    await loadData()
    ElMessage.success('角色已删除')
  } catch (error) {
    if (error === 'cancel' || error === 'close') return
    ElMessage.error(error.message || '角色删除失败')
  }
}

onMounted(loadData)
</script>

<template>
  <div class="page-view">
    <div class="page-heading">
      <h1>角色管理</h1>
      <div class="page-heading-actions"><el-button v-if="hasPermission('roles:create')" type="primary" :icon="Plus" @click="openCreate">新增角色</el-button></div>
    </div>
    <el-card shadow="never">
      <el-table v-loading="loading" :data="visibleRoles" stripe>
        <el-table-column label="角色名称" min-width="190"><template #default="{ row }"><div class="role-name"><strong>{{ row.name }}<el-tag v-if="row.builtIn" size="small" effect="plain">内置</el-tag></strong><span>{{ row.code }}</span></div></template></el-table-column>
        <el-table-column prop="description" label="说明" min-width="260" />
        <el-table-column prop="members" label="成员" width="110"><template #default="{ row }">{{ row.members }} 人</template></el-table-column>
        <el-table-column prop="permissions" label="权限项" width="120" />
        <el-table-column label="状态" width="110"><template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'info'" effect="light">{{ row.enabled ? '启用' : '停用' }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="300" fixed="right"><template #default="{ row }"><el-button v-if="hasPermission('roles:update')" link type="primary" @click="openEdit(row)">编辑</el-button><el-button v-if="hasPermission('roles:update') && hasPermission('roles:assign-permissions')" link type="primary" @click="openEdit(row, 'permissions')">分配权限</el-button><el-button v-if="hasPermission('roles:status') && !row.builtIn" link type="primary" @click="toggleRoleStatus(row)">{{ row.enabled ? '停用' : '启用' }}</el-button><el-button v-if="hasPermission('roles:delete') && !row.builtIn" link type="danger" @click="removeRole(row)">删除</el-button><span v-if="row.builtIn" class="built-in-hint">系统角色受保护</span></template></el-table-column>
      </el-table>
      <div class="table-footer"><el-pagination v-model:current-page="currentPage" background layout="prev, pager, next" :total="roles.length" :page-size="pageSize" /></div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" :close-on-click-modal="false">
      <el-form label-position="top">
        <template v-if="dialogMode !== 'permissions'">
          <el-form-item label="角色名称"><el-input v-model="form.name" :disabled="roles.find((role) => role.id === currentRoleId)?.builtIn" placeholder="请输入角色名称" /></el-form-item>
          <el-form-item label="角色编码"><el-input v-model="form.code" :disabled="roles.find((role) => role.id === currentRoleId)?.builtIn" placeholder="例如：CONTENT_EDITOR" /></el-form-item>
          <el-form-item label="说明"><el-input v-model="form.description" type="textarea" maxlength="255" show-word-limit placeholder="说明角色职责" /></el-form-item>
        </template>
        <el-form-item v-if="hasPermission('roles:assign-permissions')" label="权限"><el-checkbox-group v-model="selectedPermissions" class="permission-options"><el-checkbox v-for="permission in permissions" :key="permission.id" :value="permission.id">{{ permission.name }}（{{ permission.code }}）{{ permission.enabled ? '' : '（已停用）' }}</el-checkbox></el-checkbox-group></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="saveRole">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<style scoped>
.role-name { display: flex; flex-direction: column; gap: 5px; }
.role-name strong { display: flex; align-items: center; gap: 8px; }
.role-name strong { font-size: 16px; }
.role-name span { color: var(--admin-muted); font-size: 15px; }
.permission-options { display: grid; grid-template-columns: 1fr; gap: 4px 16px; max-height: 300px; overflow-y: auto; }
.built-in-hint { color: var(--admin-muted); font-size: 12px; }
</style>
