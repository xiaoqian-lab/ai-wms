<template>
  <div class="dashboard-shell">
    <a class="skip-link" href="#dashboard-content">跳转到数据看板</a>
    <WmsHeader />

    <main id="dashboard-content" class="dashboard-main" :aria-busy="loading">
      <div class="page-heading">
        <div>
          <h1>数据看板</h1>
          <p>查看当前库存、入出库业务和待办事项</p>
        </div>
        <el-button class="refresh-button" :loading="loading || trendLoading" :disabled="loading || trendLoading" @click="refreshAll">
          <el-icon v-if="!loading && !trendLoading" aria-hidden="true"><RefreshRight /></el-icon>
          刷新数据
        </el-button>
      </div>

      <el-alert v-if="error" class="load-error" type="error" show-icon :closable="false"
                :title="`统计数据加载失败：${error}。请检查仓储服务并重试。`">
        <el-button text @click="loadStats">重新加载</el-button>
      </el-alert>
      <span class="sr-only" aria-live="polite">{{ loading ? '正在加载统计数据…' : error ? '统计数据加载失败' : stats ? '统计数据已更新' : '' }}</span>

      <section class="dashboard-section" aria-labelledby="inventory-title">
        <div class="section-heading"><h2 id="inventory-title">库存概览</h2></div>
        <div class="metric-grid">
          <article v-for="item in inventoryMetrics" :key="item.field" class="metric-card">
            <span class="icon-bubble" :class="item.tone" aria-hidden="true"><el-icon><component :is="item.icon" /></el-icon></span>
            <div class="metric-copy">
              <h3>{{ item.label }}</h3>
              <strong>{{ formatCount(stats?.[item.field]) }}</strong>
            </div>
          </article>
        </div>
      </section>

      <section class="dashboard-section" aria-labelledby="flow-title">
        <div class="section-heading"><h2 id="flow-title">入出库概况</h2><span>已完成单据 · 按制单时间统计</span></div>
        <div class="flow-grid">
          <article v-for="flow in flows" :key="flow.title" class="flow-card">
            <div class="flow-heading">
              <span class="icon-bubble small" :class="flow.tone" aria-hidden="true"><el-icon><component :is="flow.icon" /></el-icon></span>
              <h3>{{ flow.title }}</h3>
            </div>
            <div class="flow-periods">
              <div v-for="period in flow.periods" :key="period.label" class="flow-period">
                <span>{{ period.label }}</span>
                <strong>{{ formatCount(stats?.[period.count]) }}<small>单</small></strong>
                <span class="quantity">数量 {{ formatCount(stats?.[period.qty]) }}</span>
              </div>
            </div>
          </article>
        </div>
      </section>

      <DashboardTrendChart :rows="trendRows" :days="trendDays" :rendered-days="trendRenderedDays"
                           :loading="trendLoading" :error="trendError"
                           @change-days="changeTrendDays" @retry="loadTrend" />

      <section class="dashboard-section" aria-labelledby="todo-title">
        <div class="section-heading"><h2 id="todo-title">待办事项</h2><span>选择已授权的业务进入处理</span></div>
        <div class="todo-grid">
          <component :is="canOpen(todo.path) ? RouterLink : 'article'" v-for="todo in todos" :key="todo.field"
                     :to="canOpen(todo.path) ? todoRoute(todo) : undefined"
                     class="todo-card" :class="{ 'is-link': canOpen(todo.path) }">
            <span class="todo-label">{{ todo.label }}</span>
            <strong :class="{ attention: Number(stats?.[todo.field]) > 0 }">{{ formatCount(stats?.[todo.field]) }}</strong>
            <span class="todo-footer">
              <span>{{ todoHint(todo) }}</span>
              <span v-if="canOpen(todo.path)" class="todo-action">查看单据</span>
            </span>
          </component>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { Box, Download, Grid, PriceTag, RefreshRight, Upload } from '@element-plus/icons-vue'
import WmsHeader from '@/components/WmsHeader.vue'
import DashboardTrendChart from '@/components/DashboardTrendChart.vue'
import { session } from '@/api/auth'
import { dashboardStats, dashboardTrend } from '@/api/dashboard'
import { createDashboardTrendState } from '@/utils/dashboardTrendState'

const numberFormatter = new Intl.NumberFormat('zh-CN')
const stats = ref(null)
const loading = ref(false)
const error = ref('')
const {
  rows: trendRows, days: trendDays, renderedDays: trendRenderedDays,
  loading: trendLoading, error: trendError,
  load: loadTrend, changeDays: changeTrendDays,
} = createDashboardTrendState(dashboardTrend)
const inventoryMetrics = [
  { label: '在库总数量', field: 'totalQty', icon: Box, tone: 'blue' },
  { label: '有库存 SKU 数', field: 'skuCount', icon: PriceTag, tone: 'green' },
  { label: '有存货库位数', field: 'locationCount', icon: Grid, tone: 'amber' },
]
const flows = [
  { title: '入库概况', icon: Download, tone: 'green', periods: [
    { label: '今日入库', count: 'todayInCount', qty: 'todayInQty' },
    { label: '本月入库', count: 'monthInCount', qty: 'monthInQty' },
  ] },
  { title: '出库概况', icon: Upload, tone: 'amber', periods: [
    { label: '今日出库', count: 'todayOutCount', qty: 'todayOutQty' },
    { label: '本月出库', count: 'monthOutCount', qty: 'monthOutQty' },
  ] },
]
const todos = [
  { label: '待审核入库单', field: 'pendingInCount', path: '/stock-in', status: 1 },
  { label: '待审核出库单', field: 'pendingOutCount', path: '/stock-out', status: 1 },
  { label: '待审核调整单', field: 'pendingAdjustCount', path: '/inventory-adjust', status: 1 },
  { label: '进行中盘点单', field: 'checkingCount', path: '/stock-check' },
]
const authorizedPaths = computed(() => new Set((session.user?.menus || [])
  .filter(menu => menu.status !== 0).map(menu => menu.path)))
let requestVersion = 0

function formatCount(value) { return value == null ? '—' : numberFormatter.format(value) }
function canOpen(path) { return authorizedPaths.value.has(path) }
function todoRoute(todo) { return { path: todo.path, query: todo.status == null ? {} : { status: todo.status } } }
function todoHint(todo) {
  if (error.value) return '暂无法获取'
  if (!stats.value) return '等待统计数据'
  return Number(stats.value[todo.field]) > 0 ? '有单据待处理' : '暂无待办'
}
async function loadStats() {
  const version = ++requestVersion
  loading.value = true
  error.value = ''
  try {
    const result = await dashboardStats()
    if (version === requestVersion) stats.value = result
  } catch (e) {
    if (version === requestVersion) error.value = e.message
  } finally {
    if (version === requestVersion) loading.value = false
  }
}
function refreshAll() {
  loadStats()
  loadTrend()
}
onMounted(refreshAll)
</script>

<style scoped>
.dashboard-shell { min-height: 100vh; background: #f3f6fa; color: #202b3a; font: 16px/1.5 "Microsoft YaHei", sans-serif; --el-color-primary: #3289ee; }
.skip-link { position: absolute; z-index: 50; top: -64px; left: 16px; padding: 10px 16px; border-radius: 8px; background: #fff; color: #185aab; box-shadow: 0 4px 14px #20304030; }
.skip-link:focus { top: 12px; }
.dashboard-main { box-sizing: border-box; width: min(100%, 1940px); margin: 0 auto; padding: 28px 30px 56px; }
.page-heading { display: flex; align-items: center; justify-content: space-between; gap: 24px; margin-bottom: 24px; }
.page-heading h1 { margin: 0; font-size: 28px; line-height: 1.3; text-wrap: balance; }
.page-heading p { margin: 5px 0 0; color: #5f6b7c; font-size: 16px; }
.refresh-button { flex: none; min-height: 44px; padding: 0 18px; border-color: #a9cffa; color: #1768bc; background: #eff7ff; font-size: 16px; }
.refresh-button .el-icon { margin-right: 7px; }
.refresh-button:hover { border-color: #3289ee; background: #e1f0ff; }
.dashboard-main :deep(.load-error) { margin-bottom: 22px; font-size: 16px; }
.sr-only { position: absolute; width: 1px; height: 1px; padding: 0; margin: -1px; overflow: hidden; clip: rect(0, 0, 0, 0); white-space: nowrap; border: 0; }
.dashboard-section + .dashboard-section { margin-top: 24px; }
.section-heading { display: flex; align-items: baseline; gap: 16px; margin-bottom: 13px; }
.section-heading h2 { margin: 0; font-size: 19px; line-height: 1.35; text-wrap: balance; }
.section-heading > span { color: #697688; font-size: 14px; }
.metric-grid, .flow-grid, .todo-grid { display: grid; gap: 18px; }
.metric-grid { grid-template-columns: repeat(3, minmax(0, 1fr)); }
.flow-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
.todo-grid { grid-template-columns: repeat(4, minmax(0, 1fr)); }
.metric-card, .flow-card, .todo-card { box-sizing: border-box; min-width: 0; border: 1px solid #dfe6ee; border-radius: 12px; background: #fff; box-shadow: 0 2px 6px rgb(31 51 75 / 6%); }
.metric-card { min-height: 124px; display: flex; align-items: center; gap: 18px; padding: 24px; }
.icon-bubble { width: 54px; height: 54px; flex: none; display: inline-flex; align-items: center; justify-content: center; border-radius: 14px; font-size: 28px; }
.icon-bubble.blue { color: #237fd8; background: #e9f3ff; }
.icon-bubble.green { color: #149b66; background: #e6f7ee; }
.icon-bubble.amber { color: #bd770d; background: #fff3df; }
.icon-bubble.small { width: 48px; height: 48px; font-size: 24px; }
.metric-copy { min-width: 0; }
.metric-copy h3 { margin: 0; color: #586577; font-size: 16px; font-weight: 500; }
.metric-copy strong { display: block; margin-top: 4px; font-size: 32px; line-height: 1.2; font-variant-numeric: tabular-nums; overflow-wrap: anywhere; }
.flow-card { padding: 24px; }
.flow-heading { display: flex; align-items: center; gap: 14px; margin-bottom: 20px; }
.flow-heading h3 { margin: 0; font-size: 21px; }
.flow-periods { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 14px; }
.flow-period { min-width: 0; min-height: 100px; box-sizing: border-box; padding: 15px 17px; border-radius: 9px; background: #f6f8fb; }
.flow-period > span { display: block; color: #5f6b7c; font-size: 16px; }
.flow-period strong { display: block; margin-top: 3px; font-size: 23px; line-height: 1.2; font-variant-numeric: tabular-nums; }
.flow-period small { margin-left: 4px; font-size: 15px; font-weight: 500; }
.flow-period .quantity { margin-top: 4px; font-size: 15px; }
.todo-card { min-height: 138px; display: flex; flex-direction: column; padding: 20px 23px; color: inherit; text-decoration: none; }
.todo-card.is-link { transition: border-color 150ms ease, box-shadow 150ms ease, transform 150ms ease; }
.todo-card.is-link:hover { border-color: #8cbcec; box-shadow: 0 7px 18px rgb(31 91 151 / 14%); transform: translateY(-2px); }
.todo-card.is-link:focus-visible { outline: 2px solid #237fd8; outline-offset: 3px; }
.todo-label { color: #586577; font-size: 16px; }
.todo-card strong { display: block; margin-top: 5px; font-size: 30px; line-height: 1.2; font-variant-numeric: tabular-nums; }
.todo-card strong.attention { color: #b86e00; }
.todo-footer { display: flex; align-items: baseline; justify-content: space-between; gap: 8px; margin-top: auto; color: #687587; font-size: 14px; }
.todo-action { color: #1768bc; white-space: nowrap; }
.todo-card.is-link:hover .todo-action { text-decoration: underline; }
@media (max-width: 1160px) { .todo-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } }
@media (max-width: 800px) { .dashboard-main { padding: 22px 18px 42px; } .metric-grid, .flow-grid { grid-template-columns: 1fr; } .metric-card { min-height: 104px; } }
@media (max-width: 520px) { .page-heading { align-items: flex-start; } .page-heading h1 { font-size: 24px; } .page-heading p { max-width: 19ch; } .flow-periods { gap: 8px; } .flow-card { padding: 18px; } .todo-grid { grid-template-columns: 1fr; } .section-heading { display: block; } .section-heading > span { display: block; margin-top: 3px; } }
@media (prefers-reduced-motion: reduce) { .todo-card.is-link { transition: none; } .todo-card.is-link:hover { transform: none; } }
</style>
