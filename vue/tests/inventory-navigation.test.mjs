import { test } from 'node:test'
import assert from 'node:assert/strict'
import { inventoryMenus } from '../src/utils/inventoryMenus.js'
import { inventoryLocations } from '../src/utils/inventoryLocations.js'
import { topNavigation } from '../src/utils/topNavigation.js'

test('inventory sidebar follows authorized menu order and omits disabled pages', () => {
  const menus = [
    { menuId: 1, parentId: 0, path: '/inventory-management', menuName: '库存管理', menuType: 'D', sortOrder: 50 },
    { menuId: 3, parentId: 1, path: '/inventory-logs', menuName: '库存流水', menuType: 'M', sortOrder: 20 },
    { menuId: 2, parentId: 1, path: '/inventory-stock', menuName: '实时库存', menuType: 'M', sortOrder: 10 },
    { menuId: 4, parentId: 1, path: '/inventory-adjust', menuName: '库存调整', menuType: 'M', component: 'wms/stockAdjust/index', sortOrder: 30 },
    { menuId: 5, parentId: 1, path: '/inventory-move', menuName: '移库管理', menuType: 'M', component: 'wms/stockMove/index', sortOrder: 40 },
    { menuId: 6, parentId: 1, path: '/inventory-warnings', menuName: '库存预警', menuType: 'M', component: 'wms/stockWarning/index', sortOrder: 50 },
  ]
  assert.deepEqual(inventoryMenus(menus).map(menu => menu.path), ['/inventory-stock', '/inventory-logs', '/inventory-adjust', '/inventory-move', '/inventory-warnings'])
  assert.deepEqual(topNavigation(menus, '/inventory-logs').map(menu => [menu.path, menu.active]),
    [['/inventory-stock', true]])
  assert.deepEqual(inventoryMenus(menus.map(menu => menu.menuId === 2 ? { ...menu, status: 0 } : menu))
    .map(menu => menu.path), ['/inventory-logs', '/inventory-adjust', '/inventory-move', '/inventory-warnings'])
  assert.deepEqual(inventoryMenus(menus.slice(1).map(menu => [4, 5, 6].includes(menu.menuId) ? menu : { ...menu, component: 'wms/inventory/index' }))
    .map(menu => menu.path), ['/inventory-stock', '/inventory-logs', '/inventory-adjust', '/inventory-move', '/inventory-warnings'])
})

test('location options follow selected warehouse', () => {
  const warehouses = [
    { warehouseId: 1, warehouseName: '中央仓', children: [{ children: [{ locationId: 11, locationCode: 'A-01' }] }] },
    { warehouseId: 2, warehouseName: '分仓', children: [{ children: [{ locationId: 21, locationCode: 'B-01' }] }] },
  ]
  assert.deepEqual(inventoryLocations(warehouses, 2).map(item => item.locationCode), ['B-01'])
  assert.equal(inventoryLocations(warehouses).length, 2)
})

test('stock freeze menu appears for authorized inventory pages with or without its parent', () => {
  const root = { menuId: 1, parentId: 0, path: '/inventory-management', menuName: '库存管理', menuType: 'D', sortOrder: 50 }
  const freeze = { menuId: 2, parentId: 1, path: '/inventory-freeze', menuName: '库存冻结',
    menuType: 'M', component: 'wms/stockFreeze/index', sortOrder: 60 }
  assert.deepEqual(inventoryMenus([root, freeze]).map(menu => menu.path), ['/inventory-freeze'])
  assert.deepEqual(inventoryMenus([freeze]).map(menu => menu.path), ['/inventory-freeze'])
})
