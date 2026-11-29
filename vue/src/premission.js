import router from './router'
import { loginSessionKey, loadMe, session } from './api/auth'
router.beforeEach(async to => {
 if (to.path === '/login') return true
 if (!sessionStorage.getItem(loginSessionKey)) return '/login'
 try { await loadMe() } catch { if (!sessionStorage.getItem(loginSessionKey)) return '/login'; return true }
 if (to.path !== '/index' && !session.user.menus.some(m => m.path === to.path)) return '/index'
 return true
})
