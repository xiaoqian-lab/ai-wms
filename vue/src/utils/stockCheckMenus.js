import { menuTree } from './menuTree.js'

// 盘点管理与库存管理同属顶级目录，侧栏只显示当前目录下获授权的页面。
export function stockCheckMenus(menus = []) {
  const active = menus.filter(menu => menu.status !== 0)
  const tree = menuTree(active)
  const root = tree.find(node => node.path === '/stock-check-management')
  if (root) return root.children
  return menuTree(active.filter(menu => menu.component?.startsWith('wms/stockCheck/')))
}
