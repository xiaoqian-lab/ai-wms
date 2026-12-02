import { test } from 'node:test'
import assert from 'node:assert/strict'
import { warehouseInventoryScope } from '../src/utils/warehouseInventoryScope.js'

test('warehouse tree levels request inventory for their own scope', () => {
  assert.deepEqual(warehouseInventoryScope('warehouse', { warehouseId: 3 }), { warehouseId: 3 })
  assert.deepEqual(warehouseInventoryScope('area', { areaId: 12, warehouseId: 3 }), { areaId: 12 })
  assert.deepEqual(warehouseInventoryScope('location', { locationId: 27, areaId: 12 }), { locationId: 27 })
})
