import { reactive } from 'vue'
export const loginSessionKey = 'wms.token'
export const session = reactive({ user: null })
export const credentialRules = {
 username: [{ required: true, whitespace: true, message: '请输入用户名', trigger: 'blur' }],
 password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}
export function logout() { sessionStorage.removeItem(loginSessionKey); session.user = null }
export async function api(path, options = {}) {
 const token = sessionStorage.getItem(loginSessionKey)
 let response
 try {
  response = await fetch('/api' + path, { ...options, headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: 'Bearer ' + token } : {}) } })
 } catch { throw new Error('无法连接服务，请检查后端是否启动') }
 const result = await response.json().catch(() => null)
 if (!response.ok || result?.code !== 200) {
  if (response.status === 401 && path !== '/sessions') logout()
  throw new Error(result?.message || '请求失败，请稍后重试')
 }
 return result
}
export async function loadMe() { try { session.user = (await api('/me')).data; return session.user } catch(e) { session.user=null; throw e } }
export function can(permission) { return !!session.user && (session.user.admin || session.user.menus.some(m => m.permission === permission)) }
export async function submitCredentials(path, { username, password }) {
 const result = await api('/sessions', { method: 'POST', body: JSON.stringify({ username: username.trim(), password }) })
 sessionStorage.setItem(loginSessionKey, result.token)
 return result
}
