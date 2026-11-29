import { reactive } from 'vue'

export const loginSessionKey = 'wms.token'
export const session = reactive({ user: null })

export function logout() {
    sessionStorage.removeItem(loginSessionKey)
    session.user = null
}
