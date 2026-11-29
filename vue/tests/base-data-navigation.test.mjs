import {test} from 'node:test'
import assert from 'node:assert/strict'
import {readFile} from 'node:fs/promises'

test('base-data navigation keeps supplier before customer across all pages', async () => {
  for (const view of ['IndexView', 'SupplierView', 'CustomerView']) {
    const source = await readFile(new URL('../src/views/' + view + '.vue', import.meta.url), 'utf8')
    const template = source.slice(0, source.indexOf('<main>'))
    const order = [...template.matchAll(/index="\/?(suppliers?|customers?)"/g)]
      .map(match => match[1].replace(/s$/, ''))
    assert.deepEqual(order, ['supplier', 'customer'], view + ' changes menu positions')
  }
})
