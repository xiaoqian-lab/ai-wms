import { test } from 'node:test'
import assert from 'node:assert/strict'
import { goodsCategoryTree, categoryParentOptions } from '../src/utils/goodsCategoryTree.js'

const rows = [
    { categoryId: 1, parentId: 0, categoryName: '电子产品', sort: 1 },
    { categoryId: 2, parentId: 1, categoryName: '手机配件', sort: 2 },
    { categoryId: 3, parentId: 1, categoryName: '电脑配件', sort: 1 },
    { categoryId: 4, parentId: 2, categoryName: '充电器', sort: 1 },
    { categoryId: 5, parentId: 0, categoryName: '食品饮料', sort: 2 },
]
test('tree sorts children and does not mutate source', () => {
    const tree = goodsCategoryTree(rows)
    assert.deepEqual(tree.map(item => item.categoryId), [1, 5])
    assert.deepEqual(tree[0].children.map(item => item.categoryId), [3, 2])
    assert.equal(rows[0].children, undefined)
})
test('search retains all ancestors and removes unrelated branches', () => {
    const tree = goodsCategoryTree(rows, '  充电器  ')
    assert.equal(tree.length, 1)
    assert.equal(tree[0].categoryId, 1)
    assert.equal(tree[0].children.length, 1)
    assert.equal(tree[0].children[0].categoryId, 2)
    assert.equal(tree[0].children[0].children[0].categoryId, 4)
    assert.deepEqual(goodsCategoryTree(rows, '不存在'), [])
})
test('parent selector excludes self and all descendants', () => {
    const options = categoryParentOptions(rows, 2)
    assert.equal(options[0].categoryId, 0)
    assert.deepEqual(options[0].children[0].children.map(item => item.categoryId), [3])
    assert.equal(options[0].children.length, 2)
    assert.equal(categoryParentOptions(rows)[0].children[0].children.length, 2)
})
