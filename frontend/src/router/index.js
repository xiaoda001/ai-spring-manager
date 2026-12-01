import { createRouter, createWebHistory } from 'vue-router'
import AdminLayout from '../layouts/AdminLayout.vue'
import DashboardView from '../views/DashboardView.vue'
import UsersView from '../views/UsersView.vue'
import RolesView from '../views/RolesView.vue'
import PermissionsView from '../views/PermissionsView.vue'
import AuditLogView from '../views/AuditLogView.vue'
import LoginView from '../views/LoginView.vue'
import ForbiddenView from '../views/ForbiddenView.vue'
import { getCurrentUser, getToken, refreshCurrentUser } from '../auth/session'

const routes = [
  { path: '/login', name: 'login', component: LoginView, meta: { guestOnly: true } },
  {
    path: '/',
    component: AdminLayout,
    // 管理页面共享同一个外壳；子路由只替换主内容区。
    children: [
      { path: '', redirect: '/dashboard' },
      { path: 'dashboard', name: 'dashboard', component: DashboardView, meta: { title: '工作台', requiresAuth: true, permission: 'dashboard:view' } },
      { path: 'users', name: 'users', component: UsersView, meta: { title: '用户管理', requiresAuth: true, permission: 'users:view' } },
      { path: 'roles', name: 'roles', component: RolesView, meta: { title: '角色管理', requiresAuth: true, permission: 'roles:view' } },
      { path: 'permissions', name: 'permissions', component: PermissionsView, meta: { title: '权限菜单', requiresAuth: true, permission: 'permissions:view' } },
      { path: 'logs', name: 'logs', component: AuditLogView, meta: { title: '操作日志', requiresAuth: true, permission: 'logs:view' } },
      { path: 'forbidden', name: 'forbidden', component: ForbiddenView, meta: { title: '无权访问', requiresAuth: true } },
    ],
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

router.beforeEach(async (to) => {
  const signedIn = Boolean(getToken())
  if (to.meta.guestOnly && signedIn) return { name: 'dashboard' }
  if (to.meta.requiresAuth && !signedIn) return { name: 'login' }
  if (!to.meta.requiresAuth) return true

  let user
  try {
    user = await refreshCurrentUser()
  } catch {
    // 后端暂时不可达时保留会话；服务端接口仍会独立执行权限检查。
    user = getCurrentUser()
  }
  if (!user) return { name: 'login' }
  if (to.meta.permission && !Array.isArray(user.permissions)) {
    return { name: 'login' }
  }
  if (to.meta.permission && !user.permissions.includes(to.meta.permission)) {
    return { name: 'forbidden' }
  }
  return true
})

export default router
