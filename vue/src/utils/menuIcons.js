export const menuIcons = [
  { name: 'HomeFilled', label: '首页' },
  { name: 'Collection', label: '基础数据' },
  { name: 'Setting', label: '系统管理' },
  { name: 'OfficeBuilding', label: '供应商' },
  { name: 'User', label: '用户' },
  { name: 'UserFilled', label: '角色' },
  { name: 'Grid', label: '菜单管理' },
  { name: 'Menu', label: '菜单' },
  { name: 'Folder', label: '目录' },
  { name: 'Document', label: '文档' },
  { name: 'Box', label: '仓储货箱' },
  { name: 'List', label: '列表' },
  { name: 'Inbound', label: '入库管理' },
  { name: 'Outbound', label: '出库管理' },
  { name: 'Inventory', label: '库存管理' },
  { name: 'Warning', label: '库存预警' },
]

const businessIcons = {
  '/inbound': 'Inbound',
  '/stock-in': 'Inbound',
  '/outbound': 'Outbound',
  '/stock-out': 'Outbound',
  '/inventory-management': 'Inventory',
  '/inventory-stock': 'Inventory',
  '/inventory-logs': 'Inventory',
  '/inventory-warnings': 'Warning',
}
const genericIcons = new Set(['Box', 'Folder', 'Document', 'List', 'Menu', ''])

export function menuIconUrl(name, path = '') {
    const businessIcon = businessIcons[path]
    const iconName = businessIcon && genericIcons.has(name || '') ? businessIcon : name
    return menuIcons.some(icon => icon.name === iconName) ? `/icons/menu/${iconName}.svg` : ''
}
