import { menuTree } from './menuTree.js'

// 从当前账号已授权菜单中取库存管理目录的子菜单。
export function inventoryMenus(menus = []) {
  const active = menus.filter(menu => menu.status !== 0)
  const tree = menuTree(active)
  const root = tree.find(node => node.path === '/inventory-management')
  if (root) return root.children
  // 部分账号只返回获授权的页面，不返回上级目录。
  return menuTree(active.filter(menu => menu.component?.startsWith('wms/inventory/')
    || menu.component?.startsWith('wms/stockAdjust/')
    || menu.component?.startsWith('wms/stockMove/')
    || menu.component?.startsWith('wms/stockFreeze/')
    || menu.component?.startsWith('wms/stockWarning/')))
}
