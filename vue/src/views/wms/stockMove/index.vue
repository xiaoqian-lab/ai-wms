<template>
  <div class="inventory-shell">
    <WmsHeader />
    <div class="inventory-layout">
      <InventorySidebar />
      <main class="inventory-main">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/index' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>库存管理</el-breadcrumb-item>
          <el-breadcrumb-item>移库管理</el-breadcrumb-item>
        </el-breadcrumb>
        <section class="inventory-panel">
          <el-form inline class="inventory-filters" @submit.prevent="search">
            <el-form-item label="移库单号"><el-input v-model="filters.moveNo" clearable placeholder="请输入移库单号" /></el-form-item>
            <el-form-item label="单据状态"><el-select v-model="filters.status" clearable placeholder="全部状态"><el-option v-for="(item, status) in statuses" :key="status" :label="item.label" :value="Number(status)" /></el-select></el-form-item>
            <el-form-item label="仓库"><el-select v-model="filters.warehouseId" clearable filterable placeholder="全部仓库"><el-option v-for="item in warehouses" :key="item.warehouseId" :label="item.warehouseName" :value="item.warehouseId" /></el-select></el-form-item>
            <el-form-item label="商品"><el-input v-model="filters.goodsKeyword" clearable placeholder="编码 / 名称" /></el-form-item>
            <el-form-item label="创建时间"><el-date-picker v-model="filters.beginDate" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" /></el-form-item>
            <el-form-item label="至"><el-date-picker v-model="filters.endDate" type="date" value-format="YYYY-MM-DD" placeholder="结束日期" /></el-form-item>
            <el-form-item><el-button type="primary" native-type="submit">搜索</el-button><el-button @click="reset">重置</el-button></el-form-item>
          </el-form>
          <div class="move-actions"><el-button type="primary" plain @click="openEditor()">＋ 新增移库单</el-button><el-button :disabled="!selected.length || actionBusy" @click="removeMoves(selected)">批量删除待移库单</el-button></div>
          <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon><el-button text @click="load">重试</el-button></el-alert>
          <el-alert v-if="lookupError" :title="lookupError" type="warning" :closable="false" show-icon><el-button text @click="loadWarehouses">重试</el-button></el-alert>
          <el-table v-loading="loading" :data="rows" row-key="moveId" border empty-text="暂无移库单" @selection-change="selected=$event">
            <el-table-column type="selection" width="50" :selectable="row => row.status === 0" />
            <el-table-column prop="moveNo" label="移库单号" min-width="205" />
            <el-table-column prop="warehouseName" label="仓库" min-width="145" />
            <el-table-column prop="fromLocationCode" label="源库位" min-width="145" />
            <el-table-column prop="toLocationCode" label="目标库位" min-width="145" />
            <el-table-column prop="goodsCode" label="商品编码" min-width="145" />
            <el-table-column prop="goodsName" label="商品名称" min-width="190" show-overflow-tooltip />
            <el-table-column label="批次号" min-width="150"><template #default="{ row }">{{ row.batchNo || '—' }}</template></el-table-column>
            <el-table-column prop="qty" label="移库数量" width="125" align="right" />
            <el-table-column label="状态" width="115"><template #default="{ row }"><el-tag :type="statuses[row.status]?.tag || 'info'">{{ statuses[row.status]?.label || row.status }}</el-tag></template></el-table-column>
            <el-table-column prop="createBy" label="制单人" width="130" />
            <el-table-column label="创建时间" width="240"><template #default="{ row }"><span class="inventory-nowrap">{{ formatTime(row.createTime) }}</span></template></el-table-column>
            <el-table-column label="操作" width="280" fixed="right"><template #default="{ row }">
              <el-button link type="primary" @click="openDetail(row)">详情</el-button>
              <el-button v-if="row.status === 0" link type="primary" :disabled="actionBusy" @click="openEditor(row)">修改</el-button>
              <el-button v-if="row.status === 0" link type="success" :disabled="actionBusy" @click="runAction(row, 'execute')">执行</el-button>
              <el-button v-if="row.status === 0" link type="warning" :disabled="actionBusy" @click="runAction(row, 'cancel')">取消</el-button>
              <el-button v-if="row.status === 0" link type="danger" :disabled="actionBusy" @click="removeMoves([row])">删除</el-button>
            </template></el-table-column>
          </el-table>
          <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[10, 20, 50, 100]" :total="total"
                         layout="total, sizes, prev, pager, next, jumper" @size-change="search" @current-change="load" />
        </section>
      </main>
    </div>

    <wms-dialog v-model="detailVisible" :title="`移库单详情 ${detail.moveNo || ''}`" width="min(900px, 96vw)">
      <el-alert v-if="detailError" :title="detailError" type="error" :closable="false"><el-button text @click="loadDetail">重试</el-button></el-alert>
      <el-descriptions v-loading="detailLoading" :column="2" border>
        <el-descriptions-item label="移库单号">{{ detail.moveNo || '—' }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statuses[detail.status]?.label || '—' }}</el-descriptions-item>
        <el-descriptions-item label="仓库">{{ detail.warehouseName || '—' }}</el-descriptions-item>
        <el-descriptions-item label="商品">{{ [detail.goodsCode, detail.goodsName].filter(Boolean).join(' · ') || '—' }}</el-descriptions-item>
        <el-descriptions-item label="源库位">{{ detail.fromLocationCode || '—' }}</el-descriptions-item>
        <el-descriptions-item label="目标库位">{{ detail.toLocationCode || '—' }}</el-descriptions-item>
        <el-descriptions-item label="批次号">{{ detail.batchNo || '—' }}</el-descriptions-item>
        <el-descriptions-item label="移库数量">{{ detail.qty ?? '—' }}</el-descriptions-item>
        <el-descriptions-item label="制单人">{{ detail.createBy || '—' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(detail.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark || '—' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer><el-button @click="detailVisible=false">关闭</el-button></template>
    </wms-dialog>

    <wms-dialog v-model="editing" class="stock-move-dialog" :title="form.moveId ? `修改移库单 ${form.moveNo}` : '新增移库单'" width="min(520px, 96vw)" :close-on-click-modal="false" :close-on-press-escape="!saving" :show-close="!saving">
      <el-form :model="form" label-width="94px" class="move-editor" @submit.prevent="saveMove">
        <el-form-item label="仓库" required><el-select v-model="form.warehouseId" filterable placeholder="请选择仓库" @change="onWarehouseChange"><el-option v-for="item in warehouses" :key="item.warehouseId" :label="item.warehouseName" :value="item.warehouseId" /></el-select></el-form-item>
        <el-form-item label="商品" required><el-select v-model="form.goodsId" filterable remote :remote-method="loadGoods" :loading="goodsLoading" :disabled="!form.warehouseId" placeholder="先选仓库" @change="onGoodsChange"><el-option v-for="item in goodsOptions" :key="item.goodsId" :label="`${item.goodsCode} · ${item.goodsName}`" :value="item.goodsId" /></el-select></el-form-item>
        <el-form-item label="源库存" required><el-select v-model="form.sourceInventoryId" filterable :loading="sourcesLoading" :disabled="!form.goodsId" placeholder="请选择源库存" @change="onSourceChange"><el-option v-for="item in sourceOptions" :key="item.inventoryId" :label="`${item.locationCode} · ${item.batchNo || '无批次'} · 可用 ${availableQty(item)}`" :value="item.inventoryId" /></el-select></el-form-item>
        <el-form-item label="移库数量" required><el-input-number v-model="form.qty" :min="1" :max="2147483647" :precision="0" :controls="false" placeholder="请先选择源库存" /></el-form-item>
        <el-form-item label="目标库位" required><el-select v-model="form.toLocationId" filterable :disabled="!form.fromLocationId" placeholder="先选仓库和源库存"><el-option v-for="item in targetLocations" :key="item.locationId" :label="item.locationCode" :value="item.locationId" /></el-select></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" maxlength="500" placeholder="请输入备注" /></el-form-item>
      </el-form>
      <template #footer><el-button type="primary" :loading="saving" @click="saveMove">保存</el-button><el-button :disabled="saving" @click="editing=false">取消</el-button></template>
    </wms-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import WmsHeader from '@/components/WmsHeader.vue'
import InventorySidebar from '@/components/InventorySidebar.vue'
import { warehouseTree } from '@/api/warehouse'
import { listGoods } from '@/api/goods'
import { selectInventoryListByGoodsId } from '@/api/inventory'
import { inventoryLocations } from '@/utils/inventoryLocations'
import { listStockMove, selectStockMoveById, insertStockMove, updateStockMove,
  deleteStockMoveById, deleteStockMoves, cancelStockMove, executeStockMove } from '@/api/stockMove'

const statuses = { 0: { label: '待移库', tag: 'warning' }, 1: { label: '已完成', tag: 'success' }, 2: { label: '已取消', tag: 'info' } }
const operations = { execute: { label: '执行移库', run: executeStockMove }, cancel: { label: '取消移库', run: cancelStockMove } }
const filters = ref(emptyFilters()), rows = ref([]), selected = ref([]), pageNum = ref(1), pageSize = ref(10), total = ref(0)
const loading = ref(false), error = ref(''), actionBusy = ref(false)
const warehouses = ref([]), lookupError = ref(''), goodsOptions = ref([]), goodsLoading = ref(false)
const sourceOptions = ref([]), sourcesLoading = ref(false)
const detailVisible = ref(false), detailLoading = ref(false), detailError = ref(''), detail = ref({})
const editing = ref(false), saving = ref(false), form = ref(emptyMove())
const targetLocations = computed(() => inventoryLocations(warehouses.value, form.value.warehouseId)
  .filter(item => item.locationId !== form.value.fromLocationId))
let applied = {}, listVersion = 0, detailVersion = 0, editorVersion = 0, goodsVersion = 0, sourcesVersion = 0

function emptyFilters() { return { moveNo: '', status: null, warehouseId: null, goodsKeyword: '', beginDate: '', endDate: '' } }
function emptyMove() { return { moveId: null, moveNo: '', warehouseId: null, goodsId: null, sourceInventoryId: null,
  fromLocationId: null, toLocationId: null, batchNo: '', qty: null, remark: '' } }
function formatTime(value) { return value?.replace('T', ' ') || '—' }
function availableQty(item) { return item ? (item.availableQty ?? item.qty - item.frozenQty) : 0 }
function onWarehouseChange() { form.value.sourceInventoryId = null; form.value.fromLocationId = null; form.value.toLocationId = null; form.value.batchNo = ''; refreshSources() }
function onGoodsChange() { form.value.sourceInventoryId = null; form.value.fromLocationId = null; form.value.toLocationId = null; form.value.batchNo = ''; refreshSources() }
function onSourceChange(inventoryId) {
  const source = sourceOptions.value.find(item => item.inventoryId === inventoryId)
  form.value.fromLocationId = source?.locationId ?? null
  form.value.batchNo = source?.batchNo ?? ''
  form.value.toLocationId = null
}
async function loadWarehouses() {
  lookupError.value = ''
  try { warehouses.value = await warehouseTree() || [] }
  catch (e) { lookupError.value = `仓库与库位加载失败：${e.message}` }
}
async function loadGoods(query = '') {
  const version = ++goodsVersion
  goodsLoading.value = true
  try {
    const searches = query.trim() ? [{ goodsName: query.trim() }, { goodsCode: query.trim() }] : [{}]
    const pages = await Promise.all(searches.map(params => listGoods({ pageNum: 1, pageSize: 100, ...params })))
    if (version !== goodsVersion) return
    const current = goodsOptions.value.find(item => item.goodsId === form.value.goodsId)
    goodsOptions.value = [...new Map(pages.flatMap(page => page.records || []).map(item => [item.goodsId, item])).values()]
    if (current && !goodsOptions.value.some(item => item.goodsId === current.goodsId)) goodsOptions.value.unshift(current)
  } catch (e) { if (version === goodsVersion) ElMessage.error(`商品加载失败：${e.message}`) }
  finally { if (version === goodsVersion) goodsLoading.value = false }
}
async function refreshSources() {
  const version = ++sourcesVersion
  sourceOptions.value = []
  if (!form.value.warehouseId || !form.value.goodsId) return
  const { warehouseId, goodsId } = form.value
  sourcesLoading.value = true
  try {
    const inventories = await selectInventoryListByGoodsId(goodsId)
    if (version !== sourcesVersion) return
    sourceOptions.value = (inventories || []).filter(item => item.warehouseId === warehouseId && availableQty(item) > 0)
    const current = sourceOptions.value.find(item => item.locationId === form.value.fromLocationId && item.batchNo === form.value.batchNo)
    form.value.sourceInventoryId = current?.inventoryId ?? null
  } catch (e) { if (version === sourcesVersion) ElMessage.error(`源库存加载失败：${e.message}`) }
  finally { if (version === sourcesVersion) sourcesLoading.value = false }
}
async function load() {
  const version = ++listVersion
  loading.value = true; error.value = ''; selected.value = []
  try {
    const data = await listStockMove({ ...applied, pageNum: pageNum.value, pageSize: pageSize.value })
    if (version !== listVersion) return
    rows.value = data.records || []; total.value = data.total || 0
    if (pageNum.value > 1 && !rows.value.length) { pageNum.value = Math.max(1, Math.ceil(total.value / pageSize.value)); await load() }
  } catch (e) { if (version === listVersion) { error.value = e.message; rows.value = []; total.value = 0 } }
  finally { if (version === listVersion) loading.value = false }
}
function search() {
  if (filters.value.beginDate && filters.value.endDate && filters.value.beginDate > filters.value.endDate) { ElMessage.warning('开始日期不能晚于结束日期'); return }
  const { beginDate, endDate, ...rest } = filters.value
  applied = Object.fromEntries(Object.entries(rest).filter(([, value]) => value !== '' && value != null))
  if (beginDate) applied.beginTime = `${beginDate} 00:00:00`
  if (endDate) applied.endTime = `${endDate} 23:59:59`
  pageNum.value = 1; load()
}
function reset() { filters.value = emptyFilters(); search() }
async function loadDetail() {
  const version = ++detailVersion
  detailLoading.value = true; detailError.value = ''
  try { const data = await selectStockMoveById(detail.value.moveId); if (version === detailVersion) detail.value = data }
  catch (e) { if (version === detailVersion) detailError.value = e.message }
  finally { if (version === detailVersion) detailLoading.value = false }
}
function openDetail(row) { detail.value = { moveId: row.moveId, moveNo: row.moveNo }; detailVisible.value = true; loadDetail() }
async function openEditor(row) {
  const version = ++editorVersion
  ++sourcesVersion
  form.value = emptyMove(); goodsOptions.value = []; sourceOptions.value = []; editing.value = true
  if (!row) { loadGoods(); return }
  saving.value = true
  try {
    const data = await selectStockMoveById(row.moveId)
    if (version !== editorVersion || !editing.value) return
    if (data.status !== 0) { editing.value = false; ElMessage.warning('只有待移库单可以修改'); load(); return }
    form.value = { moveId: data.moveId, moveNo: data.moveNo, warehouseId: data.warehouseId,
      goodsId: data.goodsId, sourceInventoryId: null, fromLocationId: data.fromLocationId,
      toLocationId: data.toLocationId, batchNo: data.batchNo || '', qty: data.qty, remark: data.remark || '' }
    goodsOptions.value = [{ goodsId: data.goodsId, goodsCode: data.goodsCode, goodsName: data.goodsName }]
    await refreshSources()
  } catch (e) { if (version === editorVersion) { editing.value = false; ElMessage.error(e.message) } }
  finally { if (version === editorVersion) saving.value = false }
}
async function saveMove() {
  if (saving.value) return
  const item = form.value
  if (!item.warehouseId || !item.goodsId || !item.sourceInventoryId || !item.toLocationId) { ElMessage.warning('请选择仓库、商品、源库存和目标库位'); return }
  if (!Number.isInteger(item.qty) || item.qty < 1 || item.qty > availableQty(sourceOptions.value.find(source => source.inventoryId === item.sourceInventoryId))) {
    ElMessage.warning('移库数量必须为正整数且不能超过源库存可用数量'); return
  }
  saving.value = true
  try {
    const data = { moveId: item.moveId, warehouseId: item.warehouseId, goodsId: item.goodsId,
      fromLocationId: item.fromLocationId, toLocationId: item.toLocationId, batchNo: item.batchNo,
      qty: item.qty, remark: item.remark.trim() }
    if (item.moveId) await updateStockMove(data)
    else await insertStockMove(data)
    editing.value = false; ElMessage.success('移库单已保存'); await load()
  } catch (e) { ElMessage.error(e.message) }
  finally { saving.value = false }
}
async function runAction(row, key) {
  if (actionBusy.value) return
  const operation = operations[key]
  if (!operation) return
  try { await ElMessageBox.confirm(`确定对移库单 ${row.moveNo} 执行“${operation.label}”？`, '系统提示', { type: 'warning' }) }
  catch { return }
  actionBusy.value = true
  try { await operation.run(row.moveId); ElMessage.success(`${operation.label}成功`); await load() }
  catch (e) { ElMessage.error(e.message) }
  finally { actionBusy.value = false }
}
async function removeMoves(targets) {
  if (actionBusy.value || !targets.length || targets.some(row => row.status !== 0)) return
  try { await ElMessageBox.confirm(`确定删除 ${targets.length} 张待移库单？`, '系统提示', { type: 'warning' }) }
  catch { return }
  actionBusy.value = true
  try {
    if (targets.length === 1) await deleteStockMoveById(targets[0].moveId)
    else await deleteStockMoves(targets.map(row => row.moveId))
    ElMessage.success('删除成功'); await load()
  } catch (e) { ElMessage.error(e.message) }
  finally { actionBusy.value = false }
}
onMounted(() => { search(); loadWarehouses() })
</script>

<style src="../inventory/inventory.css"></style>
<style scoped>
.move-actions { display: flex; gap: 12px; margin: 0 0 18px; }
</style>
<style>
.stock-move-dialog { --el-dialog-padding-primary: 0; border-radius: 8px; overflow: hidden; }
.stock-move-dialog .el-dialog__header { padding: 18px 20px; margin: 0; border-bottom: 1px solid #e5eaf0; }
.stock-move-dialog .el-dialog__title { font-size: 18px; font-weight: 600; }
.stock-move-dialog .el-dialog__body { padding: 20px 24px 14px; }
.stock-move-dialog .el-dialog__footer { padding: 12px 20px; background: #f8fafc; border-top: 1px solid #e5eaf0; }
.stock-move-dialog .move-editor .el-form-item { margin-bottom: 16px; }
.stock-move-dialog .move-editor .el-form-item__label,
.stock-move-dialog .move-editor .el-input__inner,
.stock-move-dialog .move-editor .el-select__selected-item,
.stock-move-dialog .el-dialog__footer .el-button { font-size: 16px; }
.stock-move-dialog .move-editor .el-select,
.stock-move-dialog .move-editor .el-input,
.stock-move-dialog .move-editor .el-input-number { width: 100%; }
.stock-move-dialog .move-editor .el-input-number .el-input__inner { text-align: left; }
@media (max-width: 540px) { .stock-move-dialog .el-dialog__body { padding: 16px; } .stock-move-dialog .move-editor .el-form-item__label { width: 82px !important; } }
</style>
