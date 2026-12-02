<template>
  <section class="trend-section" aria-labelledby="trend-title">
    <div class="trend-heading">
      <div>
        <h2 id="trend-title">出入库趋势</h2>
        <p>已完成单据 · 按制单日期统计</p>
      </div>
      <div class="trend-controls">
        <div class="button-group" aria-label="统计周期">
          <button v-for="period in [7, 30]" :key="period" type="button"
                  :aria-pressed="days === period" :class="{ selected: days === period }"
                  @click="emit('change-days', period)">近 {{ period }} 天</button>
        </div>
        <div class="button-group" aria-label="统计指标">
          <button type="button" :aria-pressed="metric === 'qty'" :class="{ selected: metric === 'qty' }"
                  @click="metric = 'qty'">数量</button>
          <button type="button" :aria-pressed="metric === 'count'" :class="{ selected: metric === 'count' }"
                  @click="metric = 'count'">单量</button>
        </div>
      </div>
    </div>

    <div class="trend-card" :aria-busy="loading">
      <p v-if="loading && rows.length" class="trend-updating" role="status">正在加载近 {{ days }} 天，当前显示近 {{ renderedDays }} 天</p>
      <p v-if="error" class="trend-error" role="alert">趋势数据加载失败：{{ error }}
        <button type="button" @click="emit('retry')">重试</button>
      </p>
      <p v-if="loading && !rows.length" class="trend-message" role="status">正在加载趋势数据…</p>
      <p v-else-if="!loading && !rows.length && !error" class="trend-message">暂无趋势数据</p>
      <template v-if="rows.length">
        <div class="trend-legend" aria-hidden="true">
          <span><i class="legend-line inbound" />入库{{ metric === 'qty' ? '数量' : '单量' }}</span>
          <span><i class="legend-line outbound" />出库{{ metric === 'qty' ? '数量' : '单量' }}</span>
        </div>
        <div class="chart-scroll">
          <svg class="trend-chart" :viewBox="`0 0 ${chart.width} ${chart.height}`" role="img"
               :aria-label="`近 ${renderedDays} 天每日入出库${metric === 'qty' ? '数量' : '单量'}趋势，详细数值见下方数据表`">
            <g v-for="tick in chart.ticks" :key="tick.value">
              <line class="grid-line" :x1="chart.left" :x2="chart.width - chart.right" :y1="tick.y" :y2="tick.y" />
              <text class="axis-label" :x="chart.left - 12" :y="tick.y + 5" text-anchor="end">{{ tick.value }}</text>
            </g>
            <text v-for="point in chart.labels" :key="point.date" class="axis-label"
                  :x="point.x" :y="chart.height - 17" text-anchor="middle">{{ shortDate(point.date) }}</text>
            <path class="series-line inbound" :d="chart.inPath" />
            <path class="series-line outbound" :d="chart.outPath" />
            <g v-for="point in chart.inbound" :key="`in-${point.date}`">
              <circle class="series-point inbound" :cx="point.x" :cy="point.y" r="4">
                <title>{{ point.date }} 入库{{ metric === 'qty' ? '数量' : '单量' }} {{ point.value }}</title>
              </circle>
            </g>
            <g v-for="point in chart.outbound" :key="`out-${point.date}`">
              <circle class="series-point outbound" :cx="point.x" :cy="point.y" r="4">
                <title>{{ point.date }} 出库{{ metric === 'qty' ? '数量' : '单量' }} {{ point.value }}</title>
              </circle>
            </g>
          </svg>
        </div>
        <p v-if="!chart.hasActivity" class="zero-note">所选时间内暂无已完成的出入库单据</p>
        <details class="trend-details">
          <summary>查看每日数据</summary>
          <div class="table-scroll">
            <table>
              <thead><tr><th scope="col">日期</th><th scope="col">入库数量</th><th scope="col">出库数量</th><th scope="col">入库单量</th><th scope="col">出库单量</th></tr></thead>
              <tbody><tr v-for="row in rows" :key="row.date">
                <th scope="row">{{ row.date }}</th><td>{{ formatNumber(row.inQty) }}</td><td>{{ formatNumber(row.outQty) }}</td>
                <td>{{ formatNumber(row.inCount) }}</td><td>{{ formatNumber(row.outCount) }}</td>
              </tr></tbody>
            </table>
          </div>
        </details>
      </template>
    </div>
  </section>
</template>

<script setup>
import { computed, ref } from 'vue'
import { dashboardTrendChart } from '@/utils/dashboardTrendChart'

const props = defineProps({
  rows: { type: Array, default: () => [] },
  days: { type: Number, required: true },
  renderedDays: { type: Number, required: true },
  loading: { type: Boolean, default: false },
  error: { type: String, default: '' },
})
const emit = defineEmits(['change-days', 'retry'])
const metric = ref('qty')
const chart = computed(() => dashboardTrendChart(props.rows, metric.value))
const numberFormatter = new Intl.NumberFormat('zh-CN')
function formatNumber(value) { return numberFormatter.format(Number(value) || 0) }
function shortDate(value) { return `${Number(value.slice(5, 7))}/${Number(value.slice(8, 10))}` }
</script>

<style scoped>
.trend-section { margin: 24px 0; }
.trend-heading { display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 14px 24px; margin-bottom: 13px; }
.trend-heading h2 { margin: 0; font-size: 19px; line-height: 1.35; }
.trend-heading p { margin: 3px 0 0; color: #697688; font-size: 14px; }
.trend-controls { display: flex; flex-wrap: wrap; gap: 12px; }
.button-group { display: inline-flex; padding: 3px; border: 1px solid #d7e2ed; border-radius: 9px; background: #f3f6fa; }
.button-group button { min-height: 38px; padding: 6px 15px; border: 0; border-radius: 6px; background: transparent; color: #536274; font: inherit; font-size: 16px; cursor: pointer; }
.button-group button.selected { background: #fff; color: #1768bc; box-shadow: 0 1px 5px #213d6129; font-weight: 600; }
.button-group button:focus-visible, .trend-error button:focus-visible, summary:focus-visible { outline: 2px solid #237fd8; outline-offset: 2px; }
.trend-card { position: relative; box-sizing: border-box; min-width: 0; padding: 22px 24px 18px; border: 1px solid #dfe6ee; border-radius: 12px; background: #fff; box-shadow: 0 2px 6px rgb(31 51 75 / 6%); }
.trend-updating { position: absolute; top: 14px; right: 24px; z-index: 1; margin: 0; padding: 5px 9px; border-radius: 6px; background: #eff7ff; color: #1768bc; font-size: 14px; }
.trend-legend { display: flex; gap: 22px; color: #536274; font-size: 15px; }
.trend-legend span { display: inline-flex; align-items: center; gap: 8px; }
.legend-line { display: inline-block; width: 22px; height: 3px; border-radius: 2px; }
.inbound { stroke: #149b66; background: #149b66; }
.outbound { stroke: #c47b17; background: #c47b17; }
.chart-scroll, .table-scroll { overflow-x: auto; }
.trend-chart { display: block; width: 100%; min-width: 690px; margin-top: 10px; overflow: visible; }
.grid-line { stroke: #e8edf3; stroke-width: 1; }
.axis-label { fill: #667589; font: 15px "Microsoft YaHei", sans-serif; }
.series-line { fill: none; stroke-width: 3; stroke-linecap: round; stroke-linejoin: round; }
.series-point { fill: #fff; stroke-width: 2.5; }
.trend-message { margin: 24px 0; color: #697688; text-align: center; }
.trend-error { margin: 0 0 12px; color: #b42318; }
.trend-error button { margin-left: 10px; padding: 5px 8px; border: 0; background: transparent; color: #1768bc; font: inherit; cursor: pointer; text-decoration: underline; }
.zero-note { margin: -8px 0 12px; color: #697688; text-align: center; }
.trend-details { padding-top: 10px; border-top: 1px solid #edf0f3; }
.trend-details summary { width: fit-content; color: #1768bc; cursor: pointer; font-size: 16px; }
.trend-details table { width: 100%; min-width: 640px; margin-top: 12px; border-collapse: collapse; font-size: 16px; }
.trend-details th, .trend-details td { padding: 9px 12px; border-bottom: 1px solid #edf0f3; text-align: right; white-space: nowrap; }
.trend-details th:first-child { text-align: left; }
.trend-details thead { color: #536274; background: #f6f8fb; }
@media (max-width: 600px) { .trend-card { padding: 18px 14px; } .trend-controls { gap: 8px; } .button-group button { padding: 6px 11px; } }
</style>
