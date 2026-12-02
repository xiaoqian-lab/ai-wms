<template>
  <div class="inventory-shell">
    <WmsHeader />
    <div class="inventory-layout">
      <StockCheckSidebar />
      <main class="inventory-main">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/index' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>盘点管理</el-breadcrumb-item>
          <el-breadcrumb-item>盘点单</el-breadcrumb-item>
        </el-breadcrumb>
        <section class="inventory-panel">
          <el-form inline class="inventory-filters" @submit.prevent="search">
            <el-form-item label="盘点单号"><el-input v-model="filters.checkNo" clearable placeholder="请输入盘点单号" /></el-form-item>
            <el-form-item label="单据状态"><el-select v-model="filters.status" clearable placeholder="全部状态"><el-option v-for="(item, status) in statuses" :key="status" :label="item.label" :value="Number(status)" /></el-select></el-form-item>
            <el-form-item label="仓库"><el-select v-model="filters.warehouseId" clearable filterable placeholder="全部仓库"><el-option v-for="item in warehouses" :key="item.warehouseId" :label="item.warehouseName" :value="item.warehouseId" /></el-select></el-form-item>
            <el-form-item label="创建时间"><el-date-picker v-model="filters.beginTime" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" /></el-form-item>
            <el-form-item label="至"><el-date-picker v-model="filters.endTime" type="date" value-format="YYYY-MM-DD" placeholder="结束日期" /></el-form-item>
            <el-form-item><el-button type="primary" native-type="submit">搜索</el-button><el-button @click="reset">重置</el-button></el-form-item>
          </el-form>
          <div class="check-actions"><el-button type="primary" plain @click="openCreate">＋ 新增盘点单</el-button><el-button :disabled="!selected.length || actionBusy" @click="removeChecks(selected)">批量删除待盘点单</el-button></div>
          <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon><el-button text @click="load">重试</el-button></el-alert>
          <el-alert v-if="lookupError" :title="lookupError" type="warning" :closable="false" show-icon><el-button text @click="loadWarehouses">重试</el-button></el-alert>
          <el-table v-loading="loading" :data="rows" row-key="checkId" border empty-text="暂无盘点单" @selection-change="selected=$event">
            <el-table-column type="selection" width="50" :selectable="row => row.status === 0" />
            <el-table-column prop="checkNo" label="盘点单号" min-width="205" />
            <el-table-column prop="warehouseName" label="仓库" min-width="155" />
            <el-table-column label="盘点范围" min-width="180"><template #default="{ row }">{{ scopeLabel(row) }}</template></el-table-column>
            <el-table-column prop="totalItems" label="明细条数" width="120" align="right" />
            <el-table-column label="状态" width="120"><template #default="{ row }"><el-tag :type="statuses[row.status]?.tag || 'info'">{{ statuses[row.status]?.label || row.status }}</el-tag></template></el-table-column>
            <el-table-column prop="createBy" label="制单人" width="130" />
            <el-table-column label="创建时间" width="240"><template #default="{ row }"><span class="inventory-nowrap">{{ formatTime(row.createTime) }}</span></template></el-table-column>
            <el-table-column label="备注" min-width="180" show-overflow-tooltip><template #default="{ row }">{{ row.remark || '—' }}</template></el-table-column>
            <el-table-column label="操作" width="300" fixed="right"><template #default="{ row }">
              <el-button link type="primary" @click="openDetail(row)">详情</el-button>
              <el-button v-if="row.status === 0" link type="primary" :disabled="actionBusy" @click="runAction(row, 'start')">开始</el-button>
              <el-button v-if="row.status === 1" link type="primary" @click="openDetail(row)">录入实盘</el-button>
              <el-button v-if="row.status === 1" link type="success" :disabled="actionBusy" @click="runAction(row, 'submit')">提交</el-button>
              <el-button v-if="row.status === 2" link type="success" :disabled="actionBusy" @click="runAction(row, 'audit')">审核</el-button>
              <el-button v-if="row.status === 2" link type="warning" :disabled="actionBusy" @click="runAction(row, 'reject')">驳回</el-button>
              <el-button v-if="row.status === 3" link type="primary" @click="openInventoryLogs(row)">库存流水</el-button>
              <el-button v-if="row.status < 3" link type="warning" :disabled="actionBusy" @click="runAction(row, 'cancel')">取消</el-button>
              <el-button v-if="row.status === 0" link type="danger" :disabled="actionBusy" @click="removeChecks([row])">删除</el-button>
            </template></el-table-column>
          </el-table>
          <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[10, 20, 50, 100]" :total="total"
                         layout="total, sizes, prev, pager, next, jumper" @size-change="search" @current-change="load" />
        </section>
      </main>
    </div>

    <wms-dialog v-model="creating" class="stock-check-dialog" title="新增盘点单" width="min(680px, 96vw)" :close-on-click-modal="false" :close-on-press-escape="!saving" :show-close="!saving">
      <el-form :model="form" label-width="105px" class="check-editor" @submit.prevent="createCheck">
        <el-form-item label="仓库" required><el-select v-model="form.warehouseId" filterable placeholder="请选择仓库" @change="onWarehouseChange"><el-option v-for="item in warehouses" :key="item.warehouseId" :label="item.warehouseName" :value="item.warehouseId" /></el-select></el-form-item>
        <el-form-item label="盘点范围" required><el-radio-group v-model="form.scope" @change="onScopeChange"><el-radio :value="1">全仓</el-radio><el-radio :value="2">按库区</el-radio><el-radio :value="3">按分类</el-radio><el-radio :value="4">指定商品</el-radio></el-radio-group></el-form-item>
        <el-form-item v-if="form.scope === 2" label="选择库区" required><el-select v-model="form.areaId" filterable :disabled="!form.warehouseId" placeholder="请先选择仓库"><el-option v-for="area in currentAreas" :key="area.areaId" :label="area.areaName" :value="area.areaId" /></el-select></el-form-item>
        <el-form-item v-if="form.scope === 3" label="商品分类" required><el-select v-model="form.categoryId" filterable placeholder="请选择商品分类"><el-option v-for="category in categories" :key="category.categoryId" :label="category.categoryName" :value="category.categoryId" /></el-select></el-form-item>
        <el-form-item v-if="form.scope === 4" label="选择商品" required>
          <div class="goods-picker">
            <div class="goods-picker-head"><el-input v-model="goodsKeyword" clearable placeholder="搜索商品编码或名称" @keydown.enter.prevent="searchGoods" /><el-button @click="searchGoods">搜索</el-button></div>
            <div class="goods-picker-count">已选 {{ selectedGoodsIds.length }} 个商品。仅对所选商品的在库记录生成盘点明细。</div>
            <div class="goods-picker-list" v-loading="goodsLoading">
              <el-checkbox v-for="goods in goodsOptions" :key="goods.goodsId" :title="`${goods.goodsCode} ${goods.goodsName}`" :model-value="selectedGoodsIds.includes(goods.goodsId)" @change="checked => toggleGoods(goods.goodsId, checked)">{{ goods.goodsCode }} {{ goods.goodsName }}</el-checkbox>
              <el-empty v-if="!goodsLoading && !goodsOptions.length" description="暂无商品" :image-size="50" />
            </div>
            <el-pagination v-if="!goodsKeyword.trim() && goodsTotal > goodsPageSize" v-model:current-page="goodsPage" :page-size="goodsPageSize" :total="goodsTotal" layout="prev, pager, next" @current-change="loadGoods" />
            <p class="goods-picker-tip">仅对所选商品的在库记录生成盘点单；实际数量请在“盘点中”录入。</p>
          </div>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" maxlength="500" placeholder="请输入备注" /></el-form-item>
      </el-form>
      <template #footer><el-button type="primary" :loading="saving" @click="createCheck">创建盘点单</el-button><el-button :disabled="saving" @click="creating=false">取消</el-button></template>
    </wms-dialog>

    <wms-dialog v-model="detailVisible" class="stock-check-detail" :title="`盘点单详情 ${detail.checkNo || ''}`" width="min(1150px, 96vw)">
      <el-alert v-if="detailError" :title="detailError" type="error" :closable="false"><el-button text @click="loadDetail">重试</el-button></el-alert>
      <div v-loading="detailLoading">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="盘点单号">{{ detail.checkNo || '—' }}</el-descriptions-item>
          <el-descriptions-item label="状态"><el-tag :type="statuses[detail.status]?.tag || 'info'">{{ statuses[detail.status]?.label || '—' }}</el-tag></el-descriptions-item>
          <el-descriptions-item label="仓库">{{ detail.warehouseName || '—' }}</el-descriptions-item>
          <el-descriptions-item label="盘点范围">{{ scopeLabel(detail) }}</el-descriptions-item>
          <el-descriptions-item label="明细条数">{{ detail.totalItems ?? '—' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatTime(detail.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="制单人">{{ detail.createBy || '—' }}</el-descriptions-item>
          <el-descriptions-item label="备注">{{ detail.remark || '—' }}</el-descriptions-item>
        </el-descriptions>
        <el-alert v-if="detail.status === 2" title="已提交待审核；审核调账后，发生库存变动的明细才会生成盘点流水。" type="info" :closable="false" />
        <el-alert v-if="detail.status === 3" title="审核已完成。可在库存流水中按业务类型“盘点”和本单号查询实际库存变动。" type="success" :closable="false" />
        <h3>盘点明细</h3>
        <el-alert v-if="detail.status === 1" title="逐条填写实盘数量并保存；全部填写后可提交审核。" type="info" :closable="false" />
        <el-table :data="detail.itemList || []" row-key="itemId" border max-height="480" empty-text="暂无明细">
          <el-table-column prop="goodsCode" label="商品编码" min-width="150" />
          <el-table-column prop="goodsName" label="商品名称" min-width="190" show-overflow-tooltip />
          <el-table-column prop="locationCode" label="库位编码" min-width="140" />
          <el-table-column label="批次号" min-width="145"><template #default="{ row }">{{ row.batchNo || '—' }}</template></el-table-column>
          <el-table-column prop="bookQty" label="账面数量" width="120" align="right" />
          <el-table-column label="实盘数量" width="165"><template #default="{ row }"><el-input-number v-if="detail.status === 1" v-model="row.actualQty" :min="0" :max="2147483647" :precision="0" :controls="false" placeholder="请输入" /><span v-else>{{ row.actualQty ?? '—' }}</span></template></el-table-column>
          <el-table-column label="差异数量" width="120" align="right"><template #default="{ row }"><span :class="{ 'inventory-positive': row.diffQty > 0, 'inventory-negative': row.diffQty < 0 }">{{ row.diffQty ?? '—' }}</span></template></el-table-column>
        </el-table>
      </div>
      <template #footer><el-button v-if="detail.status === 1" type="primary" :loading="savingItems" @click="saveItems">保存实盘</el-button><el-button v-if="detail.status === 3" type="primary" @click="openInventoryLogs(detail)">查看库存流水</el-button><el-button :disabled="savingItems" @click="detailVisible=false">关闭</el-button></template>
    </wms-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import WmsHeader from '@/components/WmsHeader.vue'
import StockCheckSidebar from '@/components/StockCheckSidebar.vue'
import { warehouseTree } from '@/api/warehouse'
import { listGoods } from '@/api/goods'
import { listGoodsCategories } from '@/api/goodsCategory'
import { listStockCheck, selectStockCheckById, insertStockCheck, startStockCheck, saveStockCheckItems,
  submitStockCheck, auditStockCheck, rejectStockCheck, cancelStockCheck, deleteStockCheckById, deleteStockChecks } from '@/api/stockCheck'

const statuses = { 0: { label: '待盘点', tag: 'warning' }, 1: { label: '盘点中', tag: 'primary' }, 2: { label: '待审核', tag: 'danger' }, 3: { label: '已完成', tag: 'success' }, 4: { label: '已取消', tag: 'info' } }
const router = useRouter()
const operations = { start: { label: '开始盘点', run: startStockCheck }, submit: { label: '提交审核', run: submitStockCheck },
  audit: { label: '审核并调账', run: auditStockCheck }, reject: { label: '驳回盘点', run: rejectStockCheck }, cancel: { label: '取消盘点', run: cancelStockCheck } }
const filters = ref(emptyFilters()), rows = ref([]), selected = ref([]), pageNum = ref(1), pageSize = ref(10), total = ref(0)
const loading = ref(false), error = ref(''), actionBusy = ref(false), warehouses = ref([]), lookupError = ref('')
const categories = ref([]), creating = ref(false), saving = ref(false), form = ref(emptyForm())
const goodsOptions = ref([]), goodsLoading = ref(false), goodsKeyword = ref(''), goodsPage = ref(1), goodsPageSize = 100, goodsTotal = ref(0), selectedGoodsIds = ref([])
const detailVisible = ref(false), detailLoading = ref(false), detailError = ref(''), detail = ref({}), savingItems = ref(false)
const currentAreas = computed(() => warehouses.value.find(item => item.warehouseId === form.value.warehouseId)?.children || [])
let applied = {}, listVersion = 0, detailVersion = 0, goodsVersion = 0, savedActualQty = new Map()

function emptyFilters() { return { checkNo: '', status: null, warehouseId: null, beginTime: '', endTime: '' } }
function emptyForm() { return { warehouseId: null, scope: 4, areaId: null, categoryId: null, remark: '' } }
function formatTime(value) { return value?.replace('T', ' ') || '—' }
function scopeLabel(row) { return ({ 1: '全仓', 2: `库区 · ${row.areaName || '—'}`, 3: `分类 · ${row.categoryName || '—'}`, 4: '指定商品' })[row.scope] || '—' }
function onWarehouseChange() { form.value.areaId = null }
function onScopeChange() { form.value.areaId = null; form.value.categoryId = null }
function toggleGoods(goodsId, checked) { selectedGoodsIds.value = checked ? [...selectedGoodsIds.value, goodsId] : selectedGoodsIds.value.filter(id => id !== goodsId) }
function openCreate() { form.value = { ...emptyForm(), warehouseId: warehouses.value[0]?.warehouseId ?? null }; selectedGoodsIds.value = []; goodsKeyword.value = ''; goodsPage.value = 1; creating.value = true; loadGoods(); loadCategories() }
async function loadWarehouses() {
  lookupError.value = ''
  try { warehouses.value = await warehouseTree() || [] }
  catch (e) { lookupError.value = `仓库加载失败：${e.message}` }
}
async function loadCategories() {
  try { categories.value = await listGoodsCategories({}) || [] }
  catch (e) { ElMessage.error(`商品分类加载失败：${e.message}`) }
}
async function loadGoods() {
  const version = ++goodsVersion
  goodsLoading.value = true
  try {
    const keyword = goodsKeyword.value.trim()
    const searches = keyword ? [{ goodsName: keyword }, { goodsCode: keyword }] : [{}]
    const pages = await Promise.all(searches.map(params => listGoods({ pageNum: keyword ? 1 : goodsPage.value, pageSize: goodsPageSize, ...params })))
    if (version !== goodsVersion) return
    goodsOptions.value = [...new Map(pages.flatMap(page => page.records || []).map(item => [item.goodsId, item])).values()]
    goodsTotal.value = keyword ? goodsOptions.value.length : pages[0].total || 0
  } catch (e) { if (version === goodsVersion) ElMessage.error(`商品加载失败：${e.message}`) }
  finally { if (version === goodsVersion) goodsLoading.value = false }
}
function searchGoods() { goodsPage.value = 1; loadGoods() }
async function load() {
  const version = ++listVersion
  loading.value = true; error.value = ''; selected.value = []
  try {
    const data = await listStockCheck({ ...applied, pageNum: pageNum.value, pageSize: pageSize.value })
    if (version !== listVersion) return
    rows.value = data.records || []; total.value = data.total || 0
    if (pageNum.value > 1 && !rows.value.length) { pageNum.value = Math.max(1, Math.ceil(total.value / pageSize.value)); await load() }
  } catch (e) { if (version === listVersion) { error.value = e.message; rows.value = []; total.value = 0 } }
  finally { if (version === listVersion) loading.value = false }
}
function search() {
  if (filters.value.beginTime && filters.value.endTime && filters.value.beginTime > filters.value.endTime) { ElMessage.warning('开始日期不能晚于结束日期'); return }
  applied = Object.fromEntries(Object.entries(filters.value).filter(([, value]) => value !== '' && value != null))
  pageNum.value = 1; load()
}
function reset() { filters.value = emptyFilters(); search() }
async function createCheck() {
  if (saving.value) return
  const item = form.value
  if (!item.warehouseId) { ElMessage.warning('请选择仓库'); return }
  if (item.scope === 2 && !item.areaId) { ElMessage.warning('请选择库区'); return }
  if (item.scope === 3 && !item.categoryId) { ElMessage.warning('请选择商品分类'); return }
  if (item.scope === 4 && !selectedGoodsIds.value.length) { ElMessage.warning('请至少选择一个商品'); return }
  saving.value = true
  try {
    await insertStockCheck({ warehouseId: item.warehouseId, scope: item.scope,
      areaId: item.scope === 2 ? item.areaId : null, categoryId: item.scope === 3 ? item.categoryId : null,
      goodsIds: item.scope === 4 ? selectedGoodsIds.value.join(',') : null, remark: item.remark.trim() })
    creating.value = false; ElMessage.success('盘点单已创建'); await load()
  } catch (e) { ElMessage.error(e.message) }
  finally { saving.value = false }
}
async function loadDetail() {
  const version = ++detailVersion
  detailLoading.value = true; detailError.value = ''
  try {
    const data = await selectStockCheckById(detail.value.checkId)
    if (version === detailVersion) {
      detail.value = data
      savedActualQty = new Map((data.itemList || []).map(line => [line.itemId, line.actualQty]))
    }
  }
  catch (e) { if (version === detailVersion) detailError.value = e.message }
  finally { if (version === detailVersion) detailLoading.value = false }
}
function openDetail(row) { detail.value = { checkId: row.checkId, checkNo: row.checkNo }; detailVisible.value = true; loadDetail() }
function openInventoryLogs(row) { router.push({ path: '/inventory-logs', query: { bizType: 5, bizNo: row.checkNo } }) }
async function saveItems() {
  if (savingItems.value || detail.value.status !== 1) return
  const lines = detail.value.itemList || []
  if (lines.some(line => line.actualQty != null && (!Number.isInteger(line.actualQty) || line.actualQty < 0))) { ElMessage.warning('实盘数量必须为非负整数'); return }
  if (lines.some(line => line.actualQty == null && savedActualQty.get(line.itemId) != null)) { ElMessage.warning('已保存的实盘数量不能清空，请输入新的数量'); return }
  const entered = lines.filter(line => line.actualQty != null)
  if (!entered.length) { ElMessage.warning('请先填写实盘数量'); return }
  savingItems.value = true
  try {
    await saveStockCheckItems({ checkId: detail.value.checkId, itemList: entered.map(line => ({ itemId: line.itemId, actualQty: line.actualQty })) })
    ElMessage.success('实盘数量已保存'); await loadDetail()
  } catch (e) { ElMessage.error(e.message) }
  finally { savingItems.value = false }
}
async function runAction(row, key) {
  if (actionBusy.value) return
  const operation = operations[key]
  if (!operation) return
  try { await ElMessageBox.confirm(`确定对盘点单 ${row.checkNo} 执行“${operation.label}”？`, '系统提示', { type: 'warning' }) }
  catch { return }
  actionBusy.value = true
  try {
    await operation.run(row.checkId)
    ElMessage.success(key === 'submit' ? '已提交待审核，审核调账后生成库存流水' : key === 'audit' ? '审核调账成功；有库存变动的明细已生成流水' : `${operation.label}成功`)
    await load()
    if (detailVisible.value && detail.value.checkId === row.checkId) await loadDetail()
  }
  catch (e) { ElMessage.error(e.message) }
  finally { actionBusy.value = false }
}
async function removeChecks(targets) {
  if (actionBusy.value || !targets.length || targets.some(row => row.status !== 0)) return
  try { await ElMessageBox.confirm(`确定删除 ${targets.length} 张待盘点单？`, '系统提示', { type: 'warning' }) }
  catch { return }
  actionBusy.value = true
  try {
    if (targets.length === 1) await deleteStockCheckById(targets[0].checkId)
    else await deleteStockChecks(targets.map(row => row.checkId))
    ElMessage.success('删除成功'); await load()
  } catch (e) { ElMessage.error(e.message) }
  finally { actionBusy.value = false }
}
onMounted(() => { search(); loadWarehouses() })
</script>

<style src="../inventory/inventory.css"></style>
<style scoped>
.check-actions { display: flex; gap: 12px; margin: 0 0 18px; }
.goods-picker { width: 100%; border: 1px solid #e5eaf0; border-radius: 6px; padding: 10px 12px; box-sizing: border-box; }
.goods-picker-head { display: flex; gap: 8px; }
.goods-picker-count, .goods-picker-tip { color: #8a94a6; font-size: 13px; line-height: 20px; }
.goods-picker-count { margin: 8px 0; }
.goods-picker-tip { margin: 8px 0 0; }
.goods-picker-list { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 3px 14px; max-height: 260px; overflow: auto; align-content: start; }
.goods-picker-list .el-checkbox { margin-right: 0; min-width: 0; }
.goods-picker-list :deep(.el-checkbox__label) { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.goods-picker .el-pagination { margin-top: 8px; }
.stock-check-detail h3 { margin: 20px 0 12px; }
.stock-check-detail .el-input-number { width: 135px; }
@media (max-width: 640px) { .goods-picker-list { grid-template-columns: 1fr; } }
</style>
<style>
.stock-check-dialog { --el-dialog-padding-primary: 0; border-radius: 8px; overflow: hidden; }
.stock-check-dialog .el-dialog__header { padding: 18px 20px; margin: 0; border-bottom: 1px solid #e5eaf0; }
.stock-check-dialog .el-dialog__title { font-size: 18px; font-weight: 600; }
.stock-check-dialog .el-dialog__body { padding: 20px 24px 14px; }
.stock-check-dialog .el-dialog__footer { padding: 12px 20px; background: #f8fafc; border-top: 1px solid #e5eaf0; }
.stock-check-dialog .check-editor .el-form-item { margin-bottom: 16px; }
.stock-check-dialog .check-editor .el-form-item__label,
.stock-check-dialog .check-editor .el-input__inner,
.stock-check-dialog .check-editor .el-select__selected-item,
.stock-check-dialog .check-editor .el-radio__label,
.stock-check-dialog .el-dialog__footer .el-button { font-size: 16px; }
.stock-check-dialog .check-editor .el-select,
.stock-check-dialog .check-editor .el-input { width: 100%; }
.stock-check-dialog .goods-picker-head .el-input { flex: 1; }
@media (max-width: 540px) { .stock-check-dialog .el-dialog__body { padding: 16px; } .stock-check-dialog .check-editor .el-form-item__label { width: 82px !important; } }
</style>
