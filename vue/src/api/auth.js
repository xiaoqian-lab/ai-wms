import request from '@/utils/request'
import { loginSessionKey, session } from '@/stores/authState'

export { loginSessionKey, session, logout } from '@/stores/authState'

export const credentialRules = {
    username: [{required: true, whitespace: true, message: '请输入用户名', trigger: 'blur'}],
    password: [{required: true, message: '请输入密码', trigger: 'blur'}],
}

// 登录认证，返回包含 token 的完整响应。
export function login(data) {
    return request({
        url: '/sessions',
        method: 'post',
        data: { username: data.username.trim(), password: data.password },
        baseURL: '/api',
    })
}

// 查询当前登录用户及菜单权限。
export function getCurrentUser() {
    return request({
        url: '/me',
        method: 'get',
        baseURL: '/api',
    })
}

// 兼容权限管理页面的现有调用，统一交由 request 处理请求。
export function api(path, options = {}) {
    return request({
        url: path,
        method: options.method || 'get',
        data: options.body === undefined ? undefined : JSON.parse(options.body),
        baseURL: '/api',
    })
}

export async function loadMe() {
    try {
        session.user = (await getCurrentUser()).data
        return session.user
    } catch (e) {
        session.user = null
        throw e
    }
}

export function can(permission) {
    return !!session.user && (session.user.admin || session.user.menus.some(m => m.permission === permission))
}

export async function submitCredentials(path, data) {
    const result = await login(data)
    sessionStorage.setItem(loginSessionKey, result.token)
    return result
}
