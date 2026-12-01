import { clearSession, getToken } from '../auth/session'

export async function apiRequest(url, options = {}) {
  const headers = new Headers(options.headers || {})
  const token = getToken()
  if (token) headers.set('Authorization', `Bearer ${token}`)

  const response = await fetch(url, { ...options, headers })
  if (response.status === 401) {
    clearSession()
    if (window.location.pathname !== '/login') window.location.assign('/login')
    throw new Error('登录已过期，请重新登录')
  }
  return response
}
