import { test } from 'node:test'
import assert from 'node:assert/strict'
import { topNavigation } from '../src/utils/topNavigation.js'
import { stockInRowActions } from '../src/utils/stockInRowActions.js'

const menus = [
    { menuId: 20, parentId: 0, menuName: '入库管理', path: '/inbound', menuType: 'D', sortOrder: 50 },
    { menuId: 21, parentId: 20, menuName: '入库单', path: '/stock-in', menuType: 'M', sortOrder: 10 },
    { menuId: 10, parentId: 0, menuName: '基础数据', path: '/base-data', menuType: 'D', sortOrder: 40 },
    { menuId: 11, parentId: 10, menuName: '供应商管理', path: '/suppliers', menuType: 'M', sortOrder: 10 },
    { menuId: 30, parentId: 0, menuName: '系统管理', path: '/system', menuType: 'D', sortOrder: 99 },
    { menuId: 31, parentId: 30, menuName: '用户管理', path: '/users', menuType: 'M', sortOrder: 10 },
    { menuId: 40, parentId: 0, menuName: '出库管理', path: '/outbound', menuType: 'D', sortOrder: 60 },
]

test('top navigation follows configured directories and highlights only the active branch', () => {
    assert.deepEqual(topNavigation(menus, '/suppliers').map(({ menuName, path, active }) =>
        [menuName, path, active]), [
        ['基础数据', '/suppliers', true],
        ['入库管理', '/stock-in', false],
        ['出库管理', '/outbound', false],
        ['系统管理', '/users', false],
    ])
    assert.deepEqual(topNavigation(menus, '/stock-in').map(menu => menu.active), [false, true, false, false])
    assert.deepEqual(topNavigation(menus.map(menu => menu.menuId === 21 ? { ...menu, status: 0 } : menu), '/suppliers')
        .map(menu => menu.menuName), ['基础数据', '入库管理', '出库管理', '系统管理'])
})

test('stock-in row actions follow the document status', () => {
    const keys = status => stockInRowActions(status).map(action => action.key)
    assert.deepEqual(keys(0), ['detail', 'print', 'edit', 'submit', 'cancel', 'delete'])
    assert.deepEqual(keys(1), ['detail', 'print', 'approve', 'reject', 'cancel'])
    assert.deepEqual(keys(2), ['detail', 'print', 'execute'])
    assert.deepEqual(keys(3), ['detail', 'print'])
    assert.deepEqual(keys(4), ['detail', 'print'])
})
