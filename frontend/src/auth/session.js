const TOKEN_KEY = 'admin_access_token'
const USER_KEY = 'admin_user'

export function getToken() {
  return sessionStorage.getItem(TOKEN_KEY)
}

export function getCurrentUser() {
  try {
    return JSON.parse(sessionStorage.getItem(USER_KEY) || 'null')
  } catch {
    return null
  }
}

export function saveSession(session) {
  sessionStorage.setItem(TOKEN_KEY, session.accessToken)
  sessionStorage.setItem(USER_KEY, JSON.stringify(session.user))
}

export function saveCurrentUser(user) {
  sessionStorage.setItem(USER_KEY, JSON.stringify(user))
}

export function hasPermission(permissionCode) {
  return getCurrentUser()?.permissions?.includes(permissionCode) || false
}

export async function refreshCurrentUser() {
  const token = getToken()
  if (!token) return null

  const response = await fetch('/api/auth/me', {
    headers: { Authorization: `Bearer ${token}` },
  })
  if (response.status === 401) {
    clearSession()
    return null
  }
  if (!response.ok) throw new Error('读取当前用户权限失败')

  const user = await response.json()
  saveCurrentUser(user)
  return user
}

export function clearSession() {
  sessionStorage.removeItem(TOKEN_KEY)
  sessionStorage.removeItem(USER_KEY)
}
