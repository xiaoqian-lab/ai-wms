import router from './router'
import { loadMe, session } from './api/auth'
import { getToken, logout, onSessionExpired } from './stores/authState'

onSessionExpired(() => {
 if (router.currentRoute.value.path !== '/login') router.replace('/login')
})

// 后台标签页的计时器可能暂停，恢复窗口时再次检查有效期。
window.addEventListener('focus', () => getToken())
window.addEventListener('storage', event => {
 if (event.key !== 'wms.token' && event.key !== null) return
 session.user = null
 if (!getToken()) {
  logout()
  if (router.currentRoute.value.path !== '/login') router.replace('/login')
 } else {
  loadMe().catch(() => {})
 }
})

router.beforeEach(async to => {
 const token = getToken()
 if (to.path === '/login') return token ? '/index' : true
 if (!token) return '/login'
 try { await loadMe() } catch { return getToken() ? true : '/login' }
 if (to.path !== '/index' && !(session.user.admin && ['/suppliers', '/customers'].includes(to.path)) && !session.user.menus.some(m => m.path === to.path)) return '/index'
 return true
})
