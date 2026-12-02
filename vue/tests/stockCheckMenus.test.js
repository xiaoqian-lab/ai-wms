import { test } from 'node:test'
import assert from 'node:assert/strict'
import { stockCheckMenus } from '../src/utils/stockCheckMenus.js'
import { topNavigation } from '../src/utils/topNavigation.js'

const menus = [
  { menuId: 1, parentId: 0, menuType: 'D', menuName: '库存管理', path: '/inventory-management', sortOrder: 40, status: 1 },
  { menuId: 2, parentId: 1, menuType: 'M', menuName: '实时库存', path: '/inventory-stock', component: 'wms/inventory/index', sortOrder: 1, status: 1 },
  { menuId: 3, parentId: 0, menuType: 'D', menuName: '盘点管理', path: '/stock-check-management', sortOrder: 50, status: 1 },
  { menuId: 4, parentId: 3, menuType: 'M', menuName: '盘点单', path: '/stock-check', component: 'wms/stockCheck/index', sortOrder: 1, status: 1 },
]

test('盘点管理与库存管理并列显示，当前盘点单高亮盘点管理', () => {
  const navigation = topNavigation(menus, '/stock-check')
  assert.deepEqual(navigation.map(item => item.menuName), ['库存管理', '盘点管理'])
  assert.equal(navigation[1].active, true)
  assert.equal(navigation[1].path, '/stock-check')
  assert.deepEqual(stockCheckMenus(menus).map(item => item.menuName), ['盘点单'])
})

test('目录缺失时仍显示授权的盘点页面，隐藏停用菜单', () => {
  assert.deepEqual(stockCheckMenus([menus[3]]).map(item => item.path), ['/stock-check'])
  assert.deepEqual(stockCheckMenus([{ ...menus[3], status: 0 }]), [])
})
