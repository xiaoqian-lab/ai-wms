import { menuTree } from './menuTree.js'

// 顶部业务导航直接来自菜单管理中已授权的顶级目录。
export function topNavigation(menus = [], currentPath = '') {
    const active = menus.filter(menu => menu.status !== 0)
    return menuTree(active)
        .filter(node => node.menuType === 'D' && node.children.length)
        .map(node => ({
            menuId: node.menuId,
            menuName: node.menuName,
            path: firstPagePath(node),
            active: containsPath(node, currentPath),
        }))
}

function firstPagePath(node) {
    for (const child of node.children) {
        if (child.menuType !== 'D') return child.path
        const path = firstPagePath(child)
        if (path) return path
    }
    return node.path
}

function containsPath(node, path) {
    return node.path === path || node.children.some(child => containsPath(child, path))
}
