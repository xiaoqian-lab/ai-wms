import {test} from 'node:test'
import assert from 'node:assert/strict'
import {readFile} from 'node:fs/promises'
import vm from 'node:vm'
const apiSource = await readFile(new URL('../src/api/warehouse.js', import.meta.url), 'utf8')
const view = await readFile(new URL('../src/views/wms/warehouse/index.vue', import.meta.url), 'utf8')
const router = await readFile(new URL('../src/router/index.js', import.meta.url), 'utf8')
test('warehouse route uses shared header and dynamic sidebar', () => {
  assert.match(router, /path: '\/warehouses'/)
  assert.match(view, /<WmsHeader \/>/)
  assert.match(view, /<BaseDataSidebar \/>/)
  assert.match(view, /width="240"/)
  assert.match(view, /white-space:nowrap/)
})
test('warehouse, area and location use one comma-separated delete endpoint each', async () => {
  const calls = []
  const scope = {request: async options => calls.push(options)}
  vm.createContext(scope)
  vm.runInContext(apiSource.replace(/import request[^\n]*\n/, '').replace(/export const/g, 'const') + '\nthis.actions={warehouseDelete,areaDelete,locationDelete}', scope)
  await scope.actions.warehouseDelete([1,2]); await scope.actions.areaDelete([3,4]); await scope.actions.locationDelete([5])
  assert.deepEqual(calls.map(call => call.url), ['/wms/warehouse/1,2','/wms/area/3,4','/wms/location/5'])
  assert.ok(calls.every(call => call.method === 'delete'))
})
