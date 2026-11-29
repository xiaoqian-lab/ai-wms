import { reactive } from 'vue'

export const loginSessionKey = 'wms.token'
export const session = reactive({ user: null })
let expiryTimer
let scheduledToken
let expiredHandler = () => {}

function expiresAt(token) {
    try {
        const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')
        const { exp } = JSON.parse(atob(payload))
        return Number.isFinite(exp) ? exp * 1000 : 0
    } catch { return 0 }
}

function storedToken() {
    const persisted = localStorage.getItem(loginSessionKey)
    const legacy = sessionStorage.getItem(loginSessionKey)
    if (!persisted && legacy) localStorage.setItem(loginSessionKey, legacy)
    if (legacy) sessionStorage.removeItem(loginSessionKey)
    return persisted || legacy
}

export function onSessionExpired(handler) { expiredHandler = handler }

export function logout() {
    clearTimeout(expiryTimer)
    scheduledToken = null
    localStorage.removeItem(loginSessionKey)
    sessionStorage.removeItem(loginSessionKey)
    session.user = null
}

export function expireSession(token = storedToken()) {
    // 旧请求的 401 不能清除之后重新登录得到的新令牌。
    if (!token || storedToken() !== token) return
    logout()
    expiredHandler()
}

export function getToken() {
    const token = storedToken()
    if (!token) return null
    const remaining = expiresAt(token) - Date.now()
    if (remaining <= 0) {
        expireSession(token)
        return null
    }
    if (scheduledToken !== token) {
        clearTimeout(expiryTimer)
        scheduledToken = token
        expiryTimer = setTimeout(() => {
            scheduledToken = null
            getToken()
        }, Math.min(remaining, 2147483647))
    }
    return token
}

export function setToken(token) {
    logout()
    if (!token || expiresAt(token) <= Date.now()) throw new Error('登录令牌无效或已过期，请重新登录')
    localStorage.setItem(loginSessionKey, token)
    getToken()
}
