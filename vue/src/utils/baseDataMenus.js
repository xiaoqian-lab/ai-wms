import { menuTree } from './menuTree.js'

// 从当前账号已授权的菜单中提取基础数据目录，不按具体业务页面写死。
export function baseDataMenus(menus = []) {
    const active = menus.filter(menu => menu.status !== 0)
    const root = active.find(menu => menu.path === '/base-data')
    if (root) {
        const tree = menuTree(active)
        function find(nodes) {
            for (const node of nodes) {
                if (node.menuId === root.menuId) return node.children
                const found = find(node.children)
                if (found) return found
            }
        }
        return find(tree) || []
    }
    // 有些账号只返回获授权的页面，未返回目录本身。
    return menuTree(active.filter(menu => menu.component?.startsWith('wms/')
        || ['/suppliers', '/customers', '/goods-categories', '/goods', '/warehouses'].includes(menu.path)))
}
