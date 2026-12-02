<template>
  <div class="inventory-shell">
    <WmsHeader />
    <div class="inventory-layout">
      <InventorySidebar />
      <main class="inventory-main">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/index' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>库存管理</el-breadcrumb-item>
          <el-breadcrumb-item>库存调整</el-breadcrumb-item>
        </el-breadcrumb>
        <section class="inventory-panel">
          <el-form inline class="inventory-filters" @submit.prevent="search">
            <el-form-item label="调整单号"><el-input v-model="filters.adjustNo" clearable placeholder="请输入调整单号" /></el-form-item>
            <el-form-item label="调整类型"><el-select v-model="filters.adjustType" clearable placeholder="全部类型"><el-option v-for="(name, type) in adjustTypes" :key="type" :label="name" :value="Number(type)" /></el-select></el-form-item>
            <el-form-item label="单据状态"><el-select v-model="filters.status" clearable placeholder="全部状态"><el-option v-for="(item, status) in statuses" :key="status" :label="item.label" :value="Number(status)" /></el-select></el-form-item>
            <el-form-item label="仓库"><el-select v-model="filters.warehouseId" clearable filterable placeholder="全部仓库"><el-option v-for="item in warehouses" :key="item.warehouseId" :label="item.warehouseName" :value="item.warehouseId" /></el-select></el-form-item>
            <el-form-item label="商品"><el-input v-model="filters.goodsKeyword" clearable placeholder="编码 / 名称" /></el-form-item>
            <el-form-item label="创建时间"><el-date-picker v-model="filters.beginDate" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" /></el-form-item>
            <el-form-item label="至"><el-date-picker v-model="filters.endDate" type="date" value-format="YYYY-MM-DD" placeholder="结束日期" /></el-form-item>
            <el-form-item><el-button type="primary" native-type="submit">搜索</el-button><el-button @click="reset">重置</el-button></el-form-item>
          </el-form>
          <div class="adjust-actions">
            <el-button type="primary" plain @click="openEditor()">＋ 新增调整单</el-button>
            <el-button :disabled="!selected.length || !!actionBusy" @click="removeDrafts(selected)">批量删除草稿</el-button>
          </div>
          <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon><el-button text @click="load">重试</el-button></el-alert>
          <el-alert v-if="lookupError" :title="lookupError" type="warning" :closable="false" show-icon><el-button text @click="loadWarehouses">重试</el-button></el-alert>
          <el-table v-loading="loading" :data="rows" row-key="adjustId" border empty-text="暂无调整单" @selection-change="selected=$event">
            <el-table-column type="selection" width="50" :selectable="row => row.status === 0" />
            <el-table-column prop="adjustNo" label="调整单号" min-width="205" />
            <el-table-column label="调整类型" width="125"><template #default="{ row }"><el-tag :type="adjustTypeTag(row.adjustType)" effect="light">{{ adjustTypes[row.adjustType] || row.adjustType }}</el-tag></template></el-table-column>
            <el-table-column prop="warehouseName" label="仓库" min-width="145" />
            <el-table-column prop="locationCode" label="库位编码" min-width="145" />
            <el-table-column prop="goodsCode" label="商品编码" min-width="145" />
            <el-table-column prop="goodsName" label="商品名称" min-width="190" show-overflow-tooltip />
            <el-table-column label="批次号" min-width="145"><template #default="{ row }">{{ row.batchNo || '—' }}</template></el-table-column>
            <el-table-column label="调整数量" width="125" align="right"><template #default="{ row }"><span :class="row.qty < 0 ? 'inventory-negative' : 'inventory-positive'">{{ row.qty > 0 ? '+' : '' }}{{ row.qty }}</span></template></el-table-column>
            <el-table-column prop="reason" label="调整原因" min-width="190" show-overflow-tooltip />
            <el-table-column label="状态" width="120"><template #default="{ row }"><el-tag :type="statuses[row.status]?.tag || 'info'">{{ statuses[row.status]?.label || row.status }}</el-tag></template></el-table-column>
            <el-table-column prop="createBy" label="制单人" width="130" />
            <el-table-column label="创建时间" width="240"><template #default="{ row }"><span class="inventory-nowrap">{{ formatTime(row.createTime) }}</span></template></el-table-column>
            <el-table-column label="操作" width="365" fixed="right"><template #default="{ row }">
              <el-button link type="primary" @click="openDetail(row)">详情</el-button>
              <el-button v-if="row.status === 0" link type="primary" :disabled="!!actionBusy" @click="openEditor(row)">修改</el-button>
              <el-button v-if="row.status === 0" link type="primary" :disabled="!!actionBusy" @click="runAction(row, 'submit')">提交</el-button>
              <el-button v-if="row.status === 1" link type="primary" :disabled="!!actionBusy" @click="runAction(row, 'audit')">审核通过</el-button>
              <el-button v-if="row.status === 1" link type="warning" :disabled="!!actionBusy" @click="runAction(row, 'reject')">驳回</el-button>
              <el-button v-if="row.status === 2" link type="success" :disabled="!!actionBusy" @click="runAction(row, 'execute')">执行</el-button>
              <el-button v-if="row.status === 0 || row.status === 1" link type="warning" :disabled="!!actionBusy" @click="runAction(row, 'cancel')">取消</el-button>
              <el-button v-if="row.status === 0" link type="danger" :disabled="!!actionBusy" @click="removeDrafts([row])">删除</el-button>
            </template></el-table-column>
          </el-table>
          <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[10, 20, 50, 100]" :total="total"
                         layout="total, sizes, prev, pager, next, jumper" @size-change="search" @current-change="load" />
        </section>
      </main>
    </div>

    <wms-dialog v-model="detailVisible" :title="`调整单详情 ${detail.adjustNo || ''}`" width="min(900px, 96vw)">
      <el-alert v-if="detailError" :title="detailError" type="error" :closable="false"><el-button text @click="loadDetail">重试</el-button></el-alert>
      <el-descriptions v-loading="detailLoading" :column="2" border>
        <el-descriptions-item label="调整单号">{{ detail.adjustNo || '—' }}</el-descriptions-item>
        <el-descriptions-item label="调整类型"><el-tag v-if="detail.adjustType != null" :type="adjustTypeTag(detail.adjustType)" effect="light">{{ adjustTypes[detail.adjustType] || detail.adjustType }}</el-tag><span v-else>—</span></el-descriptions-item>
        <el-descriptions-item label="仓库">{{ detail.warehouseName || '—' }}</el-descriptions-item>
        <el-descriptions-item label="库位编码">{{ detail.locationCode || '—' }}</el-descriptions-item>
        <el-descriptions-item label="商品">{{ [detail.goodsCode, detail.goodsName].filter(Boolean).join(' · ') || '—' }}</el-descriptions-item>
        <el-descriptions-item label="批次号">{{ detail.batchNo || '—' }}</el-descriptions-item>
        <el-descriptions-item label="调整数量">{{ detail.qty ?? '—' }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statuses[detail.status]?.label || '—' }}</el-descriptions-item>
        <el-descriptions-item label="调整原因">{{ detail.reason || '—' }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detail.remark || '—' }}</el-descriptions-item>
        <el-descriptions-item label="制单人">{{ detail.createBy || '—' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(detail.createTime) }}</el-descriptions-item>
      </el-descriptions>
      <template #footer><el-button @click="detailVisible=false">关闭</el-button></template>
    </wms-dialog>

    <wms-dialog v-model="editing" class="stock-adjust-dialog" :title="form.adjustId ? `修改调整单 ${form.adjustNo}` : '新增调整单'" width="min(520px, 96vw)" :close-on-click-modal="false" :close-on-press-escape="!saving" :show-close="!saving">
      <el-form :model="form" label-width="94px" class="adjust-editor" @submit.prevent="saveDraft">
        <el-form-item label="调整类型" required>
          <div class="adjust-field"><el-select v-model="form.adjustType" placeholder="请选择调整类型" @change="onTypeChange"><el-option v-for="(name, type) in adjustTypes" :key="type" :label="name" :value="Number(type)" /></el-select><span class="type-hint">报损、库存盘亏填负数；报溢、赠品、盘盈填正数</span></div>
        </el-form-item>
        <el-form-item label="仓库" required><el-select v-model="form.warehouseId" filterable placeholder="请选择仓库" @change="onWarehouseChange"><el-option v-for="item in warehouses" :key="item.warehouseId" :label="item.warehouseName" :value="item.warehouseId" /></el-select></el-form-item>
        <el-form-item label="库位" required><el-select v-model="form.locationId" filterable placeholder="请选择库位" :disabled="!form.warehouseId" @change="onLocationChange"><el-option v-for="item in formLocations" :key="item.locationId" :label="item.locationCode" :value="item.locationId" /></el-select></el-form-item>
        <el-form-item label="商品" required><el-select v-model="form.goodsId" filterable remote :remote-method="loadGoods" :loading="goodsLoading" placeholder="请选择商品" @change="onGoodsChange"><el-option v-for="item in goodsOptions" :key="item.goodsId" :label="`${item.goodsCode} · ${item.goodsName}`" :value="item.goodsId" /></el-select></el-form-item>
        <el-form-item label="批次号" required><el-select v-model="form.batchNo" filterable allow-create default-first-option :loading="batchesLoading" placeholder="请选择或输入批次号" :disabled="!form.goodsId"><el-option label="无批次" :value="NO_BATCH" /><el-option v-for="batch in batchOptions" :key="batch" :label="batch" :value="batch" /></el-select></el-form-item>
        <el-form-item label="调整数量" required><el-input-number v-model="form.qty" :min="-2147483647" :max="2147483647" :precision="0" :controls="false" placeholder="请输入数量" /></el-form-item>
        <el-form-item label="调整原因" required><el-input v-model="form.reason" maxlength="500" placeholder="请输入调整原因（报损等正确填写）" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" maxlength="500" placeholder="请输入备注" /></el-form-item>
      </el-form>
      <template #footer><el-button type="primary" :loading="saving" @click="saveDraft">保存草稿</el-button><el-button :disabled="saving" @click="editing=false">取消</el-button></template>
    </wms-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import WmsHeader from '@/components/WmsHeader.vue'
import InventorySidebar from '@/components/InventorySidebar.vue'
import { warehouseTree } from '@/api/warehouse'
import { listGoods } from '@/api/goods'
import { selectInventoryListByGoodsId } from '@/api/inventory'
import { inventoryLocations } from '@/utils/inventoryLocations'
import { listStockAdjust, selectStockAdjustById, insertStockAdjust, updateStockAdjust, deleteStockAdjustById,
  deleteStockAdjusts, submitStockAdjust, auditStockAdjust, rejectStockAdjust, cancelStockAdjust, executeStockAdjust } from '@/api/stockAdjust'

const adjustTypes = { 1: '报损', 2: '报溢', 3: '赠品', 4: '盘盈', 5: '盘亏', 6: '其他' }
function adjustTypeTag(type) { return [1, 5].includes(type) ? 'danger' : [2, 3, 4].includes(type) ? 'success' : 'info' }
const statuses = { 0: { label: '草稿', tag: 'info' }, 1: { label: '待审核', tag: 'warning' },
  2: { label: '已审核', tag: 'primary' }, 3: { label: '已执行', tag: 'success' }, 4: { label: '已取消', tag: 'info' } }
const operations = { submit: { label: '提交审核', run: submitStockAdjust }, audit: { label: '审核通过', run: auditStockAdjust },
  reject: { label: '驳回', run: rejectStockAdjust }, cancel: { label: '取消', run: cancelStockAdjust },
  execute: { label: '执行调整', run: executeStockAdjust } }
const NO_BATCH = '__NO_BATCH__'

const filters = ref(emptyFilters()), rows = ref([]), selected = ref([])
const pageNum = ref(1), pageSize = ref(10), total = ref(0), loading = ref(false), error = ref('')
const warehouses = ref([]), lookupError = ref(''), goodsOptions = ref([]), goodsLoading = ref(false)
const batchOptions = ref([]), batchesLoading = ref(false)
const detailVisible = ref(false), detailLoading = ref(false), detailError = ref(''), detail = ref({})
const editing = ref(false), saving = ref(false), form = ref(emptyDraft()), actionBusy = ref(false)
const formLocations = computed(() => inventoryLocations(warehouses.value, form.value.warehouseId))
let applied = {}, listVersion = 0, detailVersion = 0, editorVersion = 0, goodsVersion = 0, batchVersion = 0

function emptyFilters() { return { adjustNo: '', adjustType: null, status: null, warehouseId: null, goodsKeyword: '', beginDate: '', endDate: '' } }
function emptyDraft() { return { adjustId: null, adjustNo: '', adjustType: null, warehouseId: null, locationId: null, goodsId: null, batchNo: null, qty: null, reason: '', remark: '' } }
function formatTime(value) { return value?.replace('T', ' ') || '—' }
function onWarehouseChange() { form.value.locationId = null; form.value.batchNo = null; batchOptions.value = []; ++batchVersion }
function onLocationChange() { form.value.batchNo = null; loadBatches() }
function onGoodsChange() { form.value.batchNo = null; loadBatches() }
function onTypeChange() {
  if ([1, 5].includes(form.value.adjustType) && form.value.qty > 0) form.value.qty = -form.value.qty
  if ([2, 3, 4].includes(form.value.adjustType) && form.value.qty < 0) form.value.qty = -form.value.qty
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
    const searches = query.trim()
      ? [{ goodsName: query.trim() }, { goodsCode: query.trim() }]
      : [{}]
    const pages = await Promise.all(searches.map(params => listGoods({ pageNum: 1, pageSize: 100, ...params })))
    if (version !== goodsVersion) return
    const current = goodsOptions.value.find(item => item.goodsId === form.value.goodsId)
    goodsOptions.value = [...new Map(pages.flatMap(page => page.records || []).map(item => [item.goodsId, item])).values()]
    if (current && !goodsOptions.value.some(item => item.goodsId === current.goodsId)) goodsOptions.value.unshift(current)
  } catch (e) { if (version === goodsVersion) ElMessage.error(`商品加载失败：${e.message}`) }
  finally { if (version === goodsVersion) goodsLoading.value = false }
}
async function loadBatches() {
  const version = ++batchVersion
  batchOptions.value = []
  if (!form.value.warehouseId || !form.value.locationId || !form.value.goodsId) return
  const { warehouseId, locationId, goodsId } = form.value
  batchesLoading.value = true
  try {
    const inventories = await selectInventoryListByGoodsId(goodsId)
    if (version !== batchVersion) return
    batchOptions.value = [...new Set((inventories || [])
      .filter(item => item.warehouseId === warehouseId && item.locationId === locationId && item.batchNo)
      .map(item => item.batchNo))]
  } catch (e) { if (version === batchVersion) ElMessage.error(`批次加载失败：${e.message}`) }
  finally { if (version === batchVersion) batchesLoading.value = false }
}
async function load() {
  const version = ++listVersion
  loading.value = true
  error.value = ''
  selected.value = []
  try {
    const data = await listStockAdjust({ ...applied, pageNum: pageNum.value, pageSize: pageSize.value })
    if (version !== listVersion) return
    rows.value = data.records || []
    total.value = data.total || 0
    if (pageNum.value > 1 && !rows.value.length) {
      pageNum.value = Math.max(1, Math.ceil(total.value / pageSize.value))
      await load()
    }
  } catch (e) { if (version === listVersion) { error.value = e.message; rows.value = []; total.value = 0 } }
  finally { if (version === listVersion) loading.value = false }
}
function search() {
  if (filters.value.beginDate && filters.value.endDate && filters.value.beginDate > filters.value.endDate) {
    ElMessage.warning('开始日期不能晚于结束日期')
    return
  }
  const { beginDate, endDate, ...rest } = filters.value
  applied = Object.fromEntries(Object.entries(rest).filter(([, value]) => value !== '' && value != null))
  if (beginDate) applied.beginTime = `${beginDate} 00:00:00`
  if (endDate) applied.endTime = `${endDate} 23:59:59`
  pageNum.value = 1
  load()
}
function reset() { filters.value = emptyFilters(); search() }
async function loadDetail() {
  const version = ++detailVersion
  detailLoading.value = true
  detailError.value = ''
  try { const data = await selectStockAdjustById(detail.value.adjustId); if (version === detailVersion) detail.value = data }
  catch (e) { if (version === detailVersion) detailError.value = e.message }
  finally { if (version === detailVersion) detailLoading.value = false }
}
function openDetail(row) { detail.value = { adjustId: row.adjustId, adjustNo: row.adjustNo }; detailVisible.value = true; loadDetail() }
async function openEditor(row) {
  const version = ++editorVersion
  form.value = emptyDraft()
  editing.value = true
  goodsOptions.value = []
  batchOptions.value = []
  ++batchVersion
  if (!row) { loadGoods(); return }
  saving.value = true
  try {
    const data = await selectStockAdjustById(row.adjustId)
    if (version !== editorVersion || !editing.value) return
    if (data.status !== 0) { editing.value = false; ElMessage.warning('只有草稿调整单可以修改'); load(); return }
    form.value = { adjustId: data.adjustId, adjustNo: data.adjustNo, adjustType: data.adjustType,
      warehouseId: data.warehouseId, locationId: data.locationId, goodsId: data.goodsId,
      batchNo: data.batchNo || NO_BATCH, qty: data.qty, reason: data.reason || '', remark: data.remark || '' }
    goodsOptions.value = [{ goodsId: data.goodsId, goodsCode: data.goodsCode, goodsName: data.goodsName }]
    loadBatches()
  } catch (e) { if (version === editorVersion) { editing.value = false; ElMessage.error(e.message) } }
  finally { if (version === editorVersion) saving.value = false }
}
async function saveDraft() {
  if (saving.value) return
  const item = form.value
  if (!item.adjustType || !item.warehouseId || !item.locationId || !item.goodsId) { ElMessage.warning('请填写调整类型、仓库、库位和商品'); return }
  if (item.batchNo == null || !item.batchNo.trim()) { ElMessage.warning('请选择或输入批次号'); return }
  if (!item.reason.trim()) { ElMessage.warning('请输入调整原因'); return }
  if (!Number.isInteger(item.qty) || item.qty === 0 || Math.abs(item.qty) > 2147483647) { ElMessage.warning('调整数量必须为非零整数'); return }
  if (([1, 5].includes(item.adjustType) && item.qty > 0) || ([2, 3, 4].includes(item.adjustType) && item.qty < 0)) {
    ElMessage.warning('调整数量的正负号与调整类型不符'); return
  }
  saving.value = true
  try {
    const data = { adjustId: item.adjustId, adjustType: item.adjustType, warehouseId: item.warehouseId,
      locationId: item.locationId, goodsId: item.goodsId, batchNo: item.batchNo === NO_BATCH ? '' : item.batchNo.trim(), qty: item.qty,
      reason: item.reason.trim(), remark: item.remark.trim() }
    if (item.adjustId) await updateStockAdjust(data)
    else await insertStockAdjust(data)
    editing.value = false
    ElMessage.success('草稿已保存')
    await load()
  } catch (e) { ElMessage.error(e.message) }
  finally { saving.value = false }
}
async function runAction(row, key) {
  if (actionBusy.value) return
  const operation = operations[key]
  if (!operation) return
  try { await ElMessageBox.confirm(`确定对调整单 ${row.adjustNo} 执行“${operation.label}”？`, '系统提示', { type: 'warning' }) }
  catch { return }
  actionBusy.value = true
  try { await operation.run(row.adjustId); ElMessage.success(`${operation.label}成功`); await load() }
  catch (e) { ElMessage.error(e.message) }
  finally { actionBusy.value = false }
}
async function removeDrafts(targets) {
  if (actionBusy.value || !targets.length || targets.some(row => row.status !== 0)) return
  try { await ElMessageBox.confirm(`确定删除 ${targets.length} 张草稿调整单？`, '系统提示', { type: 'warning' }) }
  catch { return }
  actionBusy.value = true
  try {
    if (targets.length === 1) await deleteStockAdjustById(targets[0].adjustId)
    else await deleteStockAdjusts(targets.map(row => row.adjustId))
    ElMessage.success('删除成功')
    await load()
  } catch (e) { ElMessage.error(e.message) }
  finally { actionBusy.value = false }
}
const route = useRoute()
onMounted(() => {
  if (route.query.status === '1') filters.value.status = 1
  search()
  loadWarehouses()
})
</script>

<style src="../inventory/inventory.css"></style>
<style scoped>
.adjust-actions { display: flex; gap: 12px; margin: 0 0 18px; }
.adjust-field { width: 100%; }
.type-hint { display: block; color: #94a3b8; font-size: 13px; line-height: 20px; margin-top: 4px; }
</style>
<style>
.stock-adjust-dialog { --el-dialog-padding-primary: 0; border-radius: 8px; overflow: hidden; }
.stock-adjust-dialog .el-dialog__header { padding: 18px 20px; margin: 0; border-bottom: 1px solid #e5eaf0; }
.stock-adjust-dialog .el-dialog__title { font-size: 18px; font-weight: 600; }
.stock-adjust-dialog .el-dialog__body { padding: 20px 24px 14px; }
.stock-adjust-dialog .el-dialog__footer { padding: 12px 20px; background: #f8fafc; border-top: 1px solid #e5eaf0; }
.stock-adjust-dialog .adjust-editor .el-form-item { margin-bottom: 16px; }
.stock-adjust-dialog .adjust-editor .el-form-item__label,
.stock-adjust-dialog .adjust-editor .el-input__inner,
.stock-adjust-dialog .adjust-editor .el-select__selected-item,
.stock-adjust-dialog .el-dialog__footer .el-button { font-size: 16px; }
.stock-adjust-dialog .adjust-editor .el-select,
.stock-adjust-dialog .adjust-editor .el-input,
.stock-adjust-dialog .adjust-editor .el-input-number { width: 100%; }
.stock-adjust-dialog .adjust-editor .el-input-number .el-input__inner { text-align: left; }
@media (max-width: 540px) { .stock-adjust-dialog .el-dialog__body { padding: 16px; } .stock-adjust-dialog .adjust-editor .el-form-item__label { width: 82px !important; } }
</style>
