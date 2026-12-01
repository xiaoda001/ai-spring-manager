<script setup>
import { onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { apiRequest } from '../api/request'

const keyword = ref('')
const resultFilter = ref('全部结果')
const dateRange = ref([])
const logs = ref([])
const total = ref(0)
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
let searchTimer

async function loadLogs() {
  loading.value = true
  const params = new URLSearchParams({
    keyword: keyword.value.trim(),
    result: resultFilter.value,
    startDate: dateRange.value?.[0] || '',
    endDate: dateRange.value?.[1] || '',
    page: String(currentPage.value),
    size: String(pageSize.value),
  })
  try {
    const response = await apiRequest(`/api/audit-logs?${params}`)
    if (!response.ok) {
      const body = await response.json().catch(() => ({}))
      throw new Error(body.detail || body.message || '操作日志读取失败')
    }
    const result = await response.json()
    logs.value = result.rows
    total.value = result.total
  } catch (error) {
    ElMessage.error(error.message || '操作日志读取失败')
  } finally {
    loading.value = false
  }
}

watch([resultFilter, dateRange], () => {
  currentPage.value = 1
  loadLogs()
})

watch(keyword, () => {
  currentPage.value = 1
  clearTimeout(searchTimer)
  searchTimer = setTimeout(loadLogs, 250)
})

watch([currentPage, pageSize], loadLogs)
onMounted(loadLogs)
</script>

<template>
  <div class="page-view">
    <div class="page-heading"><h1>操作日志</h1></div>
    <el-card shadow="never">
      <div class="toolbar-row">
        <div class="toolbar-filters">
          <el-input v-model="keyword" clearable placeholder="搜索操作人、操作或对象" :prefix-icon="Search" />
          <el-select v-model="resultFilter" aria-label="操作结果筛选"><el-option label="全部结果" value="全部结果" /><el-option label="成功" value="成功" /><el-option label="失败" value="失败" /></el-select>
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" />
        </div>
        <span class="result-count">共 {{ total }} 条记录</span>
      </div>
      <el-table v-loading="loading" :data="logs" stripe>
        <el-table-column label="操作人" min-width="145"><template #default="{ row }"><div class="operator-cell"><strong>{{ row.operatorName }}</strong><span>{{ row.operatorAccount }}</span></div></template></el-table-column>
        <el-table-column prop="actionName" label="操作" min-width="150" />
        <el-table-column prop="targetName" label="操作对象" min-width="140" />
        <el-table-column prop="detail" label="详情" min-width="230" />
        <el-table-column prop="ipAddress" label="IP 地址" min-width="130" />
        <el-table-column prop="createdAt" label="时间" min-width="180" />
        <el-table-column label="结果" width="100"><template #default="{ row }"><el-tag :type="row.resultName === '成功' ? 'success' : 'danger'" effect="light">{{ row.resultName }}</el-tag></template></el-table-column>
      </el-table>
      <div class="table-footer"><el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize" background layout="total, sizes, prev, pager, next" :page-sizes="[10, 20, 50]" :total="total" /></div>
    </el-card>
  </div>
</template>

<style scoped>
.result-count { color: var(--admin-muted); font-size: 15px; white-space: nowrap; }
.operator-cell { display: flex; flex-direction: column; gap: 4px; }
.operator-cell strong { font-size: 15px; }
.operator-cell span { color: var(--admin-muted); font-size: 15px; }
</style>
