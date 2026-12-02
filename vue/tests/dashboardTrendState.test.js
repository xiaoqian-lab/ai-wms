import test from 'node:test'
import assert from 'node:assert/strict'
import { createDashboardTrendState } from '../src/utils/dashboardTrendState.js'

test('switching trend period keeps the rendered chart until the replacement arrives', async () => {
  let resolveNext
  const oldRows = [{ date: '2026-12-01', inQty: 12 }]
  const nextRows = [{ date: '2026-12-02', inQty: 20 }]
  const state = createDashboardTrendState(days => days === 7
    ? Promise.resolve(oldRows)
    : new Promise(resolve => { resolveNext = resolve }))

  await state.load()
  state.changeDays(30)
  assert.equal(state.loading.value, true)
  assert.deepEqual(state.rows.value, oldRows)
  assert.equal(state.renderedDays.value, 7)

  resolveNext(nextRows)
  await Promise.resolve()
  assert.deepEqual(state.rows.value, nextRows)
  assert.equal(state.renderedDays.value, 30)
})
