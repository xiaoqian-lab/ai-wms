import { test } from 'node:test'
import assert from 'node:assert/strict'
import { buildStockInPrintModel, buildStockOutPrintModel } from '../src/utils/print.js'
import { stockOutRowActions } from '../src/utils/stockOutRowActions.js'

test('stock-in print totals use the complete detail and decimal money', () => {
  const model = buildStockInPrintModel({ stockInNo: 'RK202612020001', items: [
    { qty: 3, price: '0.10', goodsCode: 'A' },
    { qty: 2, price: '25.55', goodsCode: 'B' },
  ] })
  assert.equal(model.totalQty, 5)
  assert.equal(model.items[0].amountText, '0.30')
  assert.equal(model.items[1].priceText, '25.55')
  assert.equal(model.totalAmountText, '51.40')
  assert.equal(model.items[1].sequence, 2)
})

test('missing prices remain unknown instead of showing zero', () => {
  const model = buildStockInPrintModel({ items: [{ qty: 4, price: null }] })
  assert.equal(model.items[0].priceText, '—')
  assert.equal(model.items[0].amountText, '—')
  assert.equal(model.totalAmountText, '—')
})

test('stock-out print uses the same precise totals and print action is available for every status', () => {
  const model = buildStockOutPrintModel({ stockOutNo: 'CK202612020001', items: [
    { qty: 2, price: '12.30' }, { qty: 1, price: '0.05' },
  ] })
  assert.equal(model.totalQty, 3)
  assert.equal(model.totalAmountText, '24.65')
  for (const status of [0, 1, 2, 3, 4]) {
    assert.equal(stockOutRowActions(status)[1].key, 'print')
  }
})
