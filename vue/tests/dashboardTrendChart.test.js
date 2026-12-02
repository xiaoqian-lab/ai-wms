import test from 'node:test'
import assert from 'node:assert/strict'
import { dashboardTrendChart } from '../src/utils/dashboardTrendChart.js'

test('empty and zero trends keep finite coordinates and an integer axis', () => {
  const empty = dashboardTrendChart([])
  assert.equal(empty.inPath, '')
  assert.equal(empty.outPath, '')
  assert.equal(empty.hasActivity, false)

  const zero = dashboardTrendChart([{ date: '2026-12-01', inQty: 0, outQty: 0 }])
  assert.equal(zero.hasActivity, false)
  assert.ok(zero.ticks.every(tick => Number.isInteger(tick.value) && Number.isFinite(tick.y)))
  assert.doesNotMatch(zero.inPath, /NaN|Infinity/)
})

test('metric switch uses the matching quantity and document count fields', () => {
  const rows = [
    { date: '2026-12-01', inQty: 100, outQty: 20, inCount: 1, outCount: 2 },
    { date: '2026-12-02', inQty: 50, outQty: 0, inCount: 3, outCount: 0 },
  ]
  const quantity = dashboardTrendChart(rows, 'qty')
  const count = dashboardTrendChart(rows, 'count')
  assert.deepEqual(quantity.inbound.map(point => point.value), [100, 50])
  assert.deepEqual(count.inbound.map(point => point.value), [1, 3])
  assert.deepEqual(count.outbound.map(point => point.value), [2, 0])
  assert.equal(quantity.inbound[0].x, quantity.left)
  assert.equal(quantity.inbound[1].x, quantity.width - quantity.right)
  assert.ok(quantity.inbound[0].y < quantity.outbound[0].y)
})

test('30-day chart limits date labels but retains every data point', () => {
  const rows = Array.from({ length: 30 }, (_, index) => ({
    date: `2026-12-${String(index + 1).padStart(2, '0')}`, inQty: index, outQty: 0,
  }))
  const chart = dashboardTrendChart(rows)
  assert.equal(chart.inbound.length, 30)
  assert.equal(chart.labels.at(-1).date, rows.at(-1).date)
  assert.ok(chart.labels.length <= 8)
})
