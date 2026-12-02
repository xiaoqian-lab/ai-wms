<template>
  <div class="inventory-shell">
    <WmsHeader />
    <div class="inventory-layout">
      <InventorySidebar />
      <main class="inventory-main">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/index' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>库存管理</el-breadcrumb-item>
          <el-breadcrumb-item>库存冻结</el-breadcrumb-item>
        </el-breadcrumb>
        <section class="inventory-panel">
          <el-form inline class="inventory-filters" @submit.prevent="search">
            <el-form-item label="冻结单号"><el-input v-model="filters.freezeNo" clearable placeholder="请输入冻结单号" /></el-form-item>
            <el-form-item label="冻结类型"><el-select v-model="filters.freezeType" clearable placeholder="全部类型"><el-option v-for="(item, type) in freezeTypes" :key="type" :label="item.label" :value="Number(type)" /></el-select></el-form-item>
            <el-form-item label="状态"><el-select v-model="filters.status" clearable placeholder="全部状态"><el-option v-for="(item, status) in statuses" :key="status" :label="item.label" :value="Number(status)" /></el-select></el-form-item>
            <el-form-item label="仓库"><el-select v-model="filters.warehouseId" clearable filterable placeholder="全部仓库"><el-option v-for="item in warehouses" :key="item.warehouseId" :label="item.warehouseName" :value="item.warehouseId" /></el-select></el-form-item>
            <el-form-item label="商品"><el-input v-model="filters.goodsKeyword" clearable placeholder="编码 / 名称" /></el-form-item>
            <el-form-item label="创建时间"><el-date-picker v-model="filters.beginTime" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" /></el-form-item>
            <el-form-item label="至"><el-date-picker v-model="filters.endTime" type="date" value-format="YYYY-MM-DD" placeholder="结束日期" /></el-form-item>
            <el-form-item><el-button type="primary" native-type="submit">搜索</el-button><el-button @click="reset">重置</el-button></el-form-item>
          </el-form>
          <div class="freeze-actions"><el-button type="primary" plain @click="openCreate">＋ 新增冻结</el-button></div>
          <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon><el-button text @click="load">重试</el-button></el-alert>
          <el-alert v-if="lookupError" :title="lookupError" type="warning" :closable="false" show-icon><el-button text @click="loadWarehouses">重试</el-button></el-alert>
          <el-table v-loading="loading" :data="rows" row-key="freezeId" border empty-text="暂无冻结记录">
            <el-table-column prop="freezeNo" label="冻结单号" min-width="210" />
            <el-table-column label="冻结类型" width="125"><template #default="{ row }"><el-tag :type="freezeTypes[row.freezeType]?.tag || 'info'">{{ freezeTypes[row.freezeType]?.label || row.freezeType }}</el-tag></template></el-table-column>
            <el-table-column prop="warehouseName" label="仓库" min-width="145" />
            <el-table-column prop="locationCode" label="库位编码" min-width="145" />
            <el-table-column prop="goodsCode" label="商品编码" min-width="145" />
            <el-table-column prop="goodsName" label="商品名称" min-width="190" show-overflow-tooltip />
            <el-table-column label="批次号" min-width="155"><template #default="{ row }">{{ row.batchNo || '—' }}</template></el-table-column>
            <el-table-column prop="qty" label="冻结数量" width="125" align="right" />
            <el-table-column prop="unfreezeQty" label="已解冻" width="115" align="right" />
            <el-table-column label="剩余冻结" width="125" align="right"><template #default="{ row }">{{ row.qty - row.unfreezeQty }}</template></el-table-column>
            <el-table-column prop="reason" label="冻结原因" min-width="190" show-overflow-tooltip />
            <el-table-column label="状态" width="120"><template #default="{ row }"><el-tag :type="statuses[row.status]?.tag || 'info'">{{ statuses[row.status]?.label || row.status }}</el-tag></template></el-table-column>
            <el-table-column prop="createBy" label="冻结人" width="125" />
            <el-table-column label="创建时间" width="240"><template #default="{ row }"><span class="inventory-nowrap">{{ formatTime(row.createTime) }}</span></template></el-table-column>
            <el-table-column label="操作" width="165" fixed="right"><template #default="{ row }">
              <el-button link type="primary" @click="openDetail(row)">详情</el-button>
              <el-button v-if="row.status === 0 && row.qty > row.unfreezeQty" link type="success" :disabled="actionBusy" @click="openUnfreeze(row)">解冻</el-button>
            </template></el-table-column>
          </el-table>
          <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[10, 20, 50, 100]" :total="total"
                         layout="total, sizes, prev, pager, next, jumper" @size-change="search" @current-change="load" />
        </section>
      </main>
    </div>

    <wms-dialog v-model="detailVisible" :title="`冻结详情 ${detail.freezeNo || ''}`" width="min(900px, 96vw)">
      <el-alert v-if="detailError" :title="detailError" type="error" :closable="false"><el-button text @click="loadDetail">重试</el-button></el-alert>
      <el-descriptions v-loading="detailLoading" :column="2" border>
        <el-descriptions-item label="冻结单号">{{ detail.freezeNo || '—' }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statuses[detail.status]?.label || '—' }}</el-descriptions-item>
        <el-descriptions-item label="冻结类型">{{ freezeTypes[detail.freezeType]?.label || '—' }}</el-descriptions-item>
        <el-descriptions-item label="仓库">{{ detail.warehouseName || '—' }}</el-descriptions-item>
        <el-descriptions-item label="库位">{{ detail.locationCode || '—' }}</el-descriptions-item>
        <el-descriptions-item label="商品">{{ [detail.goodsCode, detail.goodsName].filter(Boolean).join(' · ') || '—' }}</el-descriptions-item>
        <el-descriptions-item label="批次号">{{ detail.batchNo || '—' }}</el-descriptions-item>
        <el-descriptions-item label="冻结数量">{{ detail.qty ?? '—' }}</el-descriptions-item>
        <el-descriptions-item label="已解冻">{{ detail.unfreezeQty ?? '—' }}</el-descriptions-item>
        <el-descriptions-item label="剩余冻结">{{ detail.qty != null ? detail.qty - (detail.unfreezeQty || 0) : '—' }}</el-descriptions-item>
        <el-descriptions-item label="冻结原因" :span="2">{{ detail.reason || '—' }}</el-descriptions-item>
        <el-descriptions-item label="冻结人">{{ detail.createBy || '—' }}</el-descriptions-item>
        <el-descriptions-item label="冻结时间"><span class="inventory-nowrap">{{ formatTime(detail.createTime) }}</span></el-descriptions-item>
        <el-descriptions-item label="最后解冻人">{{ detail.unfreezeBy || '—' }}</el-descriptions-item>
        <el-descriptions-item label="最后解冻时间"><span class="inventory-nowrap">{{ formatTime(detail.unfreezeTime) }}</span></el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark || '—' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer><el-button @click="detailVisible=false">关闭</el-button></template>
    </wms-dialog>

    <wms-dialog v-model="creating" class="stock-freeze-dialog" title="新增库存冻结" width="min(560px, 96vw)" :close-on-click-modal="false" :close-on-press-escape="!saving" :show-close="!saving">
      <el-form :model="form" label-width="100px" class="freeze-editor" @submit.prevent="saveFreeze">
        <el-form-item label="冻结类型" required><el-select v-model="form.freezeType" placeholder="请选择类型"><el-option v-for="(item, type) in freezeTypes" :key="type" :label="item.label" :value="Number(type)" /></el-select></el-form-item>
        <el-form-item label="仓库" required><el-select v-model="form.warehouseId" filterable placeholder="请选择仓库" @change="onWarehouseChange"><el-option v-for="item in warehouses" :key="item.warehouseId" :label="item.warehouseName" :value="item.warehouseId" /></el-select></el-form-item>
        <el-form-item label="商品" required><el-select v-model="form.goodsId" filterable remote :remote-method="loadGoods" :loading="goodsLoading" :disabled="!form.warehouseId" placeholder="先选仓库" @change="onGoodsChange"><el-option v-for="item in goodsOptions" :key="item.goodsId" :label="`${item.goodsCode} · ${item.goodsName}`" :value="item.goodsId" /></el-select></el-form-item>
        <el-form-item label="库存批次" required><el-select v-model="form.inventoryId" filterable :loading="sourcesLoading" :disabled="!form.goodsId" placeholder="请选择库位与批次" @change="onSourceChange"><el-option v-for="item in sourceOptions" :key="item.inventoryId" :label="`${item.locationCode} · ${item.batchNo || '无批次'} · 可用 ${availableQty(item)}`" :value="item.inventoryId" /></el-select></el-form-item>
        <el-form-item label="冻结数量" required><el-input-number v-model="form.qty" :min="1" :max="2147483647" :precision="0" :controls="false" placeholder="请输入冻结数量" /></el-form-item>
        <el-form-item label="冻结原因"><el-input v-model="form.reason" maxlength="500" placeholder="请输入冻结原因" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" maxlength="500" placeholder="请输入备注" /></el-form-item>
      </el-form>
      <template #footer><el-button type="primary" :loading="saving" @click="saveFreeze">确认冻结</el-button><el-button :disabled="saving" @click="creating=false">取消</el-button></template>
    </wms-dialog>

    <wms-dialog v-model="unfreezing" class="stock-freeze-dialog" :title="`解冻 ${unfreezeTarget?.freezeNo || ''}`" width="min(480px, 96vw)" :close-on-click-modal="false" :close-on-press-escape="!actionBusy" :show-close="!actionBusy">
      <p class="remaining-note">剩余冻结 {{ unfreezeTarget ? unfreezeTarget.qty - unfreezeTarget.unfreezeQty : 0 }} 件</p>
      <el-form label-width="105px" @submit.prevent="confirmUnfreeze">
        <el-form-item label="本次解冻数量" required><el-input-number v-model="thisUnfreezeQty" :min="1" :max="Math.max(1, (unfreezeTarget?.qty || 0) - (unfreezeTarget?.unfreezeQty || 0))" :precision="0" :controls="false" /></el-form-item>
      </el-form>
      <template #footer><el-button type="primary" :loading="actionBusy" @click="confirmUnfreeze">确认解冻</el-button><el-button :disabled="actionBusy" @click="unfreezing=false">取消</el-button></template>
    </wms-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import WmsHeader from '@/components/WmsHeader.vue'
import InventorySidebar from '@/components/InventorySidebar.vue'
import { warehouseTree } from '@/api/warehouse'
import { listGoods } from '@/api/goods'
import { selectInventoryListByGoodsId } from '@/api/inventory'
import { listStockFreeze, selectStockFreezeById, insertStockFreeze, unfreezeStockFreeze } from '@/api/stockFreeze'

const freezeTypes = { 1: { label: '质量存疑', tag: 'warning' }, 2: { label: '客诉', tag: 'danger' },
  3: { label: '待报废', tag: 'danger' }, 4: { label: '其他', tag: 'info' } }
const statuses = { 0: { label: '冻结中', tag: 'warning' }, 1: { label: '已解冻', tag: 'success' } }
const filters = ref(emptyFilters()), rows = ref([]), pageNum = ref(1), pageSize = ref(10), total = ref(0)
const loading = ref(false), error = ref(''), warehouses = ref([]), lookupError = ref('')
const goodsOptions = ref([]), goodsLoading = ref(false), sourceOptions = ref([]), sourcesLoading = ref(false)
const creating = ref(false), saving = ref(false), form = ref(emptyForm())
const detailVisible = ref(false), detailLoading = ref(false), detailError = ref(''), detail = ref({})
const unfreezing = ref(false), unfreezeTarget = ref(null), thisUnfreezeQty = ref(null), actionBusy = ref(false)
let applied = {}, listVersion = 0, detailVersion = 0, goodsVersion = 0, sourcesVersion = 0

function emptyFilters() { return { freezeNo: '', freezeType: null, status: null, warehouseId: null,
  goodsKeyword: '', beginTime: '', endTime: '' } }
function emptyForm() { return { freezeType: null, warehouseId: null, goodsId: null, inventoryId: null,
  locationId: null, batchNo: '', qty: null, reason: '', remark: '' } }
function formatTime(value) { return value?.replace('T', ' ') || '—' }
function availableQty(item) { return item ? (item.availableQty ?? item.qty - item.frozenQty) : 0 }

async function load() {
  const version = ++listVersion
  loading.value = true; error.value = ''
  try {
    const page = await listStockFreeze({ ...applied, pageNum: pageNum.value, pageSize: pageSize.value })
    if (version !== listVersion) return
    rows.value = page.records || []; total.value = page.total || 0
    if (pageNum.value > 1 && !rows.value.length) { pageNum.value = Math.max(1, Math.ceil(total.value / pageSize.value)); await load() }
  } catch (e) { if (version === listVersion) { error.value = e.message; rows.value = []; total.value = 0 } }
  finally { if (version === listVersion) loading.value = false }
}
function search() {
  if (filters.value.beginTime && filters.value.endTime && filters.value.beginTime > filters.value.endTime) {
    ElMessage.warning('开始日期不能晚于结束日期'); return
  }
  applied = Object.fromEntries(Object.entries(filters.value).filter(([, value]) => value !== '' && value != null))
  pageNum.value = 1; load()
}
function reset() { filters.value = emptyFilters(); search() }
async function loadWarehouses() {
  lookupError.value = ''
  try { warehouses.value = await warehouseTree() || [] }
  catch (e) { lookupError.value = `仓库加载失败：${e.message}` }
}
async function loadGoods(query = '') {
  const version = ++goodsVersion
  goodsLoading.value = true
  try {
    const text = query.trim()
    const searches = text ? [{ goodsCode: text }, { goodsName: text }] : [{}]
    const pages = await Promise.all(searches.map(params => listGoods({ pageNum: 1, pageSize: 100, ...params })))
    if (version !== goodsVersion) return
    goodsOptions.value = [...new Map(pages.flatMap(page => page.records || []).map(item => [item.goodsId, item])).values()]
  } catch (e) { if (version === goodsVersion) ElMessage.error(`商品加载失败：${e.message}`) }
  finally { if (version === goodsVersion) goodsLoading.value = false }
}
async function loadSources() {
  const version = ++sourcesVersion
  sourceOptions.value = []
  if (!form.value.warehouseId || !form.value.goodsId) return
  const warehouseId = form.value.warehouseId
  sourcesLoading.value = true
  try {
    const list = await selectInventoryListByGoodsId(form.value.goodsId)
    if (version !== sourcesVersion) return
    sourceOptions.value = (list || []).filter(item => item.warehouseId === warehouseId && availableQty(item) > 0)
  } catch (e) { if (version === sourcesVersion) ElMessage.error(`库存加载失败：${e.message}`) }
  finally { if (version === sourcesVersion) sourcesLoading.value = false }
}
function clearSource() { ++sourcesVersion; sourceOptions.value = []; form.value.inventoryId = null; form.value.locationId = null; form.value.batchNo = '' }
function onWarehouseChange() { clearSource(); form.value.goodsId = null; ++goodsVersion; goodsOptions.value = []; loadGoods() }
function onGoodsChange() { clearSource(); loadSources() }
function onSourceChange(inventoryId) {
  const source = sourceOptions.value.find(item => item.inventoryId === inventoryId)
  form.value.locationId = source?.locationId ?? null
  form.value.batchNo = source?.batchNo ?? ''
}
function openCreate() { ++sourcesVersion; ++goodsVersion; form.value = emptyForm(); goodsOptions.value = []; sourceOptions.value = []; creating.value = true; loadGoods() }
async function saveFreeze() {
  if (saving.value) return
  const item = form.value
  const source = sourceOptions.value.find(row => row.inventoryId === item.inventoryId)
  if (!item.freezeType || !item.warehouseId || !item.goodsId || !source || !item.locationId) {
    ElMessage.warning('请选择冻结类型、仓库、商品和库存批次'); return
  }
  if (!Number.isInteger(item.qty) || item.qty < 1 || item.qty > availableQty(source)) {
    ElMessage.warning('冻结数量必须为正整数且不能超过可用库存'); return
  }
  saving.value = true
  try {
    await insertStockFreeze({ freezeType: item.freezeType, warehouseId: item.warehouseId,
      goodsId: item.goodsId, locationId: item.locationId, batchNo: item.batchNo,
      qty: item.qty, reason: item.reason.trim(), remark: item.remark.trim() })
    creating.value = false; ElMessage.success('库存冻结成功'); await load()
  } catch (e) { ElMessage.error(e.message) }
  finally { saving.value = false }
}
async function loadDetail() {
  const version = ++detailVersion
  detailLoading.value = true; detailError.value = ''
  try { const data = await selectStockFreezeById(detail.value.freezeId); if (version === detailVersion) detail.value = data }
  catch (e) { if (version === detailVersion) detailError.value = e.message }
  finally { if (version === detailVersion) detailLoading.value = false }
}
function openDetail(row) { detail.value = { freezeId: row.freezeId, freezeNo: row.freezeNo }; detailVisible.value = true; loadDetail() }
function openUnfreeze(row) { unfreezeTarget.value = row; thisUnfreezeQty.value = null; unfreezing.value = true }
async function confirmUnfreeze() {
  if (actionBusy.value || !unfreezeTarget.value) return
  const remaining = unfreezeTarget.value.qty - unfreezeTarget.value.unfreezeQty
  if (!Number.isInteger(thisUnfreezeQty.value) || thisUnfreezeQty.value < 1 || thisUnfreezeQty.value > remaining) {
    ElMessage.warning('解冻数量必须为正整数且不能超过剩余冻结数量'); return
  }
  actionBusy.value = true
  try {
    await unfreezeStockFreeze(unfreezeTarget.value.freezeId, thisUnfreezeQty.value)
    unfreezing.value = false; ElMessage.success('解冻成功'); await load()
    if (detailVisible.value && detail.value.freezeId === unfreezeTarget.value.freezeId) await loadDetail()
  } catch (e) { ElMessage.error(e.message) }
  finally { actionBusy.value = false }
}
onMounted(() => { search(); loadWarehouses() })
</script>

<style src="../inventory/inventory.css"></style>
<style scoped>
.freeze-actions { display: flex; margin-bottom: 18px; }
.remaining-note { margin: 0 0 20px; color: #475569; font-size: 16px; }
</style>
<style>
.stock-freeze-dialog { --el-dialog-padding-primary: 0; border-radius: 8px; overflow: hidden; }
.stock-freeze-dialog .el-dialog__header { padding: 18px 20px; margin: 0; border-bottom: 1px solid #e5eaf0; }
.stock-freeze-dialog .el-dialog__title { font-size: 18px; font-weight: 600; }
.stock-freeze-dialog .el-dialog__body { padding: 20px 24px 14px; }
.stock-freeze-dialog .el-dialog__footer { padding: 12px 20px; background: #f8fafc; border-top: 1px solid #e5eaf0; }
.stock-freeze-dialog .freeze-editor .el-form-item { margin-bottom: 16px; }
.stock-freeze-dialog .el-form-item__label, .stock-freeze-dialog .el-input__inner,
.stock-freeze-dialog .el-select__selected-item, .stock-freeze-dialog .el-dialog__footer .el-button { font-size: 16px; }
.stock-freeze-dialog .el-select, .stock-freeze-dialog .el-input, .stock-freeze-dialog .el-input-number { width: 100%; }
.stock-freeze-dialog .el-input-number .el-input__inner { text-align: left; }
</style>
