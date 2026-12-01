<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Key, User, UserFilled, View } from '@element-plus/icons-vue'
import { apiRequest } from '../api/request'
import { hasPermission } from '../auth/session'

const router = useRouter()
const summary = ref(null)

const metrics = computed(() => [
  { label: '用户总数', value: summary.value?.userCount ?? '—', icon: User, tone: 'green' },
  { label: '角色数量', value: summary.value?.roleCount ?? '—', icon: UserFilled, tone: 'blue' },
  { label: '权限条目', value: summary.value?.permissionCount ?? '—', icon: Key, tone: 'amber' },
  { label: '今日登录', value: summary.value?.todayLoginCount ?? '—', icon: View, tone: 'violet' },
])

const activities = computed(() => summary.value?.recentActivities ?? [])

const roleUsage = computed(() => {
  const roles = summary.value?.roleDistribution ?? []
  const total = roles.reduce((sum, role) => sum + role.count, 0)
  const colors = ['#2b8069', '#5289b8', '#c58a3d', '#8168a9', '#d16b6b']
  return roles.map((role, index) => ({
    ...role,
    percentage: total ? Math.round(role.count * 100 / total) : 0,
    color: colors[index % colors.length],
  }))
})

onMounted(async () => {
  try {
    const response = await apiRequest('/api/dashboard/summary')
    if (!response.ok) throw new Error('工作台数据读取失败')
    summary.value = await response.json()
  } catch (error) {
    ElMessage.error(error.message || '工作台数据读取失败')
  }
})
</script>

<template>
  <div class="page-view dashboard-view">
    <div class="page-heading">
      <h1>工作台</h1>
    </div>

    <el-row :gutter="18" class="metric-grid">
      <el-col v-for="metric in metrics" :key="metric.label" :xs="24" :sm="12" :lg="6">
        <el-card class="metric-card" shadow="never">
          <div class="metric-content">
            <div>
              <div class="metric-label">{{ metric.label }}</div>
              <div class="metric-value">{{ metric.value }}</div>
            </div>
            <div class="metric-icon" :class="`tone-${metric.tone}`">
              <el-icon><component :is="metric.icon" /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="18" class="dashboard-panels">
      <el-col v-if="hasPermission('logs:view')" :xs="24" :xl="hasPermission('roles:view') ? 16 : 24">
        <el-card class="panel-card" shadow="never">
          <template #header>
            <div class="panel-heading">
              <h2 class="panel-title">最近操作</h2>
              <el-button v-if="hasPermission('logs:view')" text type="primary" @click="router.push('/logs')">查看全部</el-button>
            </div>
          </template>
          <el-table :data="activities" class="dashboard-table" style="width: 100%" empty-text="暂无操作记录">
            <el-table-column prop="operator" label="操作人" min-width="100" />
            <el-table-column prop="action" label="操作内容" min-width="150" />
            <el-table-column prop="target" label="对象" min-width="120" />
            <el-table-column prop="time" label="时间" width="100" />
            <el-table-column label="结果" width="100">
              <template #default="{ row }">
                <el-tag class="status-tag" type="success" effect="light">{{ row.result }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col v-if="hasPermission('roles:view')" :xs="24" :xl="hasPermission('logs:view') ? 8 : 24">
        <el-card class="panel-card role-card" shadow="never">
          <template #header>
            <div class="panel-heading">
              <h2 class="panel-title">角色分布</h2>
              <el-button v-if="hasPermission('roles:view')" text type="primary" @click="router.push('/roles')">管理角色</el-button>
            </div>
          </template>
          <div v-for="role in roleUsage" :key="role.name" class="role-usage">
            <div class="role-usage-heading">
              <span>{{ role.name }}</span>
              <strong>{{ role.count }} 人</strong>
            </div>
            <el-progress
              :percentage="role.percentage"
              :stroke-width="10"
              :show-text="false"
              :color="role.color"
            />
          </div>
          <el-button v-if="hasPermission('users:view')" class="wide-action" plain @click="router.push('/users')">查看用户</el-button>
        </el-card>
      </el-col>
    </el-row>

  </div>
</template>

<style scoped>
.metric-grid,
.dashboard-panels {
  row-gap: 18px;
}

.metric-card {
  min-height: 126px;
}

.metric-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.metric-label {
  margin-bottom: 10px;
  color: var(--admin-muted);
  font-size: 15px;
  font-weight: 600;
}

.metric-value {
  color: var(--admin-ink);
  font-size: 32px;
  font-weight: 750;
  line-height: 1;
}

.metric-icon {
  display: grid;
  width: 50px;
  height: 50px;
  flex: 0 0 auto;
  place-items: center;
  border-radius: 14px;
  font-size: 23px;
}

.tone-green {
  background: #e5f2ed;
  color: #2b8069;
}

.tone-blue {
  background: #e8f0f7;
  color: #5289b8;
}

.tone-amber {
  background: #fbf1e3;
  color: #b5792c;
}

.tone-violet {
  background: #f0ebf7;
  color: #8168a9;
}

.dashboard-table :deep(.el-table__inner-wrapper::before) {
  display: none;
}

.role-card {
  height: 100%;
}

.role-usage {
  margin: 4px 0 22px;
}

.role-usage-heading {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  color: var(--admin-ink);
  font-size: 15px;
}

.role-usage-heading strong {
  color: var(--admin-muted);
  font-weight: 600;
}

.wide-action {
  width: 100%;
  margin-top: 2px;
}

</style>
