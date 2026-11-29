import {test} from 'node:test'
import assert from 'node:assert/strict'
import {readFile} from 'node:fs/promises'
import {baseDataMenus} from '../src/utils/baseDataMenus.js'

const menus = [
  {menuId: 10, parentId: 0, menuName: '基础数据', path: '/base-data', menuType: 'D'},
  {menuId: 11, parentId: 10, menuName: '供应商管理', path: '/suppliers', sortOrder: 1},
  {menuId: 12, parentId: 10, menuName: '客户管理', path: '/customers', sortOrder: 2},
  {menuId: 20, parentId: 0, menuName: '系统管理', path: '/system', menuType: 'D'},
]

test('manually added menus appear automatically in configured order', () => {
  assert.deepEqual(baseDataMenus(menus).map(m => m.path), ['/suppliers', '/customers'])
  const added = {menuId: 13, parentId: 10, menuName: '商品分类', path: '/goods-categories', sortOrder: 3}
  assert.deepEqual(baseDataMenus([...menus, added]).map(m => m.path), ['/suppliers', '/customers', '/goods-categories'])
  const future = {menuId: 14, parentId: 10, menuName: '仓库管理', path: '/warehouses', sortOrder: 4}
  assert.equal(baseDataMenus([...menus, added, future]).at(-1).path, '/warehouses')
})

test('disabled and unassigned menus do not appear', () => {
  assert.equal(baseDataMenus([...menus, {menuId: 13, parentId: 10, menuName: '商品分类', path: '/goods-categories', status: 0}]).length, 2)
  assert.deepEqual(baseDataMenus([]), [])
})

test('nested configured menus are retained', () => {
  const nested = [...menus,
    {menuId: 30, parentId: 10, menuName: '库存资料', path: '/inventory-data', menuType: 'D'},
    {menuId: 31, parentId: 30, menuName: '仓库', path: '/warehouses'},
  ]
  assert.equal(baseDataMenus(nested).find(m => m.menuId === 30).children[0].menuId, 31)
})

test('authorized pages still appear when response omits directory', () => {
  assert.equal(baseDataMenus([{menuId: 13, parentId: 10, menuName: '商品分类', path: '/goods-categories', component: 'wms/goodsCategory/index'}])[0].menuId, 13)
})

test('all base-data pages use the shared dynamic sidebar', async () => {
  for (const view of ['SupplierView', 'CustomerView', 'wms/goodsCategory/index', 'wms/goods/index']) {
    const source = await readFile(new URL('../src/views/' + view + '.vue', import.meta.url), 'utf8')
    assert.match(source, /<BaseDataSidebar\s*\/>/, view + ' must display configured menus')
  }
})

test('goods menu follows assigned configuration and is hidden when disabled', () => {
 const goods = {menuId: 15, parentId: 10, menuName: '商品管理', path: '/goods', component: 'wms/goods/index', sortOrder: 5}
 assert.equal(baseDataMenus([...menus, goods]).at(-1).path, '/goods')
 assert.equal(baseDataMenus([...menus, {...goods, status: 0}]).length, 2)
 assert.equal(baseDataMenus([goods])[0].path, '/goods')
})
