import {test} from 'node:test'
import assert from 'node:assert/strict'
import {menuTree,excludedParentIds} from '../src/utils/menuTree.js'
const menus=[{menuId:1,parentId:0,menuName:'系统',sortOrder:99},{menuId:2,parentId:1,menuName:'用户',sortOrder:2},{menuId:3,parentId:1,menuName:'角色',sortOrder:1},{menuId:4,parentId:0,menuName:'基础',sortOrder:2}]
test('tree sorts roots and children without pagination',()=>{const tree=menuTree(menus);assert.deepEqual(tree.map(m=>m.menuId),[4,1]);assert.deepEqual(tree[1].children.map(m=>m.menuId),[3,2])})
test('search keeps ancestors of matching descendants',()=>{const tree=menuTree(menus,'用户');assert.equal(tree[0].menuId,1);assert.deepEqual(tree[0].children.map(m=>m.menuId),[2])})
test('parent candidates exclude self and descendants',()=>assert.deepEqual([...excludedParentIds(menus,1)],[1,2,3]))
