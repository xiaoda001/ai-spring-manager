<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useRouter } from 'vue-router'
import { clearSession, getCurrentUser, hasPermission, refreshCurrentUser } from '../auth/session'
import {
  DataAnalysis,
  Document,
  Expand,
  Fold,
  Key,
  User,
  UserFilled,
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const collapsed = ref(false)
const mobileOpen = ref(false)
const apiStatus = ref('CHECKING')
const pageTitle = computed(() => route.meta.title || '工作台')
const currentUser = ref(getCurrentUser())

watch(() => route.path, async () => {
  currentUser.value = await refreshCurrentUser().catch(() => getCurrentUser())
}, { immediate: true })

onMounted(async () => {
  try {
    const response = await fetch('/api/health')
    if (!response.ok) throw new Error('Health request failed')
    const health = await response.json()
    apiStatus.value = health.status === 'UP' ? 'UP' : 'DOWN'
  } catch {
    apiStatus.value = 'DOWN'
  }
})

function toggleNavigation() {
  if (window.innerWidth <= 760) {
    mobileOpen.value = !mobileOpen.value
    return
  }

  collapsed.value = !collapsed.value
}

function closeMobileNavigation() {
  mobileOpen.value = false
}

function logout() {
  clearSession()
  router.replace('/login')
}
</script>

<template>
  <div class="admin-shell">
    <div
      v-if="mobileOpen"
      class="sidebar-mask"
      aria-hidden="true"
      @click="closeMobileNavigation"
    ></div>

    <aside
      class="sidebar"
      :class="{ 'is-collapsed': collapsed, 'is-mobile-open': mobileOpen }"
    >
      <RouterLink class="brand" to="/dashboard" @click="closeMobileNavigation">
        <span class="brand-mark">AS</span>
        <span v-if="!collapsed" class="brand-name">Spring Admin</span>
      </RouterLink>

      <el-menu
        :default-active="route.path"
        :collapse="collapsed && !mobileOpen"
        router
        class="side-menu"
        @select="closeMobileNavigation"
      >
        <el-menu-item v-if="hasPermission('dashboard:view')" index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <template #title>工作台</template>
        </el-menu-item>
        <el-menu-item v-if="hasPermission('users:view')" index="/users">
          <el-icon><User /></el-icon>
          <template #title>用户管理</template>
        </el-menu-item>
        <el-menu-item v-if="hasPermission('roles:view')" index="/roles">
          <el-icon><UserFilled /></el-icon>
          <template #title>角色管理</template>
        </el-menu-item>
        <el-menu-item v-if="hasPermission('permissions:view')" index="/permissions">
          <el-icon><Key /></el-icon>
          <template #title>权限菜单</template>
        </el-menu-item>
        <el-menu-item v-if="hasPermission('logs:view')" index="/logs">
          <el-icon><Document /></el-icon>
          <template #title>操作日志</template>
        </el-menu-item>
      </el-menu>

    </aside>

    <section class="main-column">
      <header class="topbar">
        <div class="topbar-left">
          <el-button
            class="navigation-toggle"
            text
            circle
            aria-label="切换导航"
            @click="toggleNavigation"
          >
            <el-icon><Expand v-if="collapsed" /><Fold v-else /></el-icon>
          </el-button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>管理后台</el-breadcrumb-item>
            <el-breadcrumb-item>{{ pageTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="topbar-right">
          <el-tag
            class="health-tag"
            :type="apiStatus === 'UP' ? 'success' : apiStatus === 'DOWN' ? 'danger' : 'info'"
            effect="light"
          >
            {{ apiStatus === 'UP' ? '服务正常' : apiStatus === 'DOWN' ? '服务离线' : '检查服务' }}
          </el-tag>
          <div class="account-chip">
            <el-avatar :size="36" class="account-avatar">{{ currentUser?.name?.slice(0, 1) || '管' }}</el-avatar>
            <span>{{ currentUser?.name || '管理员' }}<small v-if="currentUser?.roles?.length"> · {{ currentUser.roles.map((role) => role.name).join('、') }}</small></span>
            <el-button text @click="logout">退出</el-button>
          </div>
        </div>
      </header>

      <main class="main-content">
        <RouterView />
      </main>
    </section>
  </div>
</template>
