import { loginSessionKey, logout } from '@/stores/authState'

// 统一请求封装：兼容仓储和认证服务的响应格式，文件接口返回 Blob。
export default async function request({ url, method = 'get', params, data, responseType, baseURL = '/base' }) {
    const query = new URLSearchParams()
    for (const [key, value] of Object.entries(params || {})) {
        if (value !== undefined && value !== null && value !== '') query.set(key, value)
    }
    const token = sessionStorage.getItem(loginSessionKey)
    const multipart = data instanceof FormData
    let response
    try {
        response = await fetch(baseURL + url + (query.size ? '?' + query.toString() : ''), {
            method: method.toUpperCase(),
            headers: {
                ...(!multipart ? { 'Content-Type': 'application/json' } : {}),
                ...(token ? { Authorization: 'Bearer ' + token } : {}),
            },
            ...(data !== undefined ? { body: multipart ? data : JSON.stringify(data) } : {}),
        })
    } catch {
        throw new Error(baseURL === '/api' ? '无法连接认证服务，请检查后端是否启动' : '无法连接仓储服务，请检查服务是否启动')
    }
    if (response.ok && responseType === 'blob' && !response.headers.get('Content-Type')?.includes('json')) {
        return response.blob()
    }
    const result = await response.json().catch(() => null)
    if (!response.ok || result?.code !== (baseURL === '/api' ? 200 : 0)) {
        if (baseURL === '/api' && response.status === 401 && url !== '/sessions') logout()
        throw new Error(result?.message || result?.msg || '操作失败，请稍后重试')
    }
    if (responseType === 'blob') throw new Error('导出失败，服务未返回 Excel 文件')
    return baseURL === '/api' ? result : result.data
}
