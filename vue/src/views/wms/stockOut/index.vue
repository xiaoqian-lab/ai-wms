<template>
  <div class="stock-in-shell">
    <WmsHeader />
    <div class="layout">
      <OutboundSidebar />
      <main>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{path:'/index'}">首页</el-breadcrumb-item>
          <el-breadcrumb-item>出库管理</el-breadcrumb-item>
          <el-breadcrumb-item>出库单</el-breadcrumb-item>
        </el-breadcrumb>
        <section class="panel">
          <div class="heading"><div><h1>出库单</h1><p>创建草稿、审核并执行出库</p></div><span>共 {{ total }} 张出库单</span></div>
          <el-form inline class="filters" @submit.prevent="search">
            <el-form-item label="出库单号"><el-input v-model="filters.stockOutNo" clearable placeholder="请输入出库单号" /></el-form-item>
            <el-form-item label="出库类型"><el-select v-model="filters.outType" clearable placeholder="全部类型" style="width:150px"><el-option v-for="(label, value) in outTypes" :key="value" :label="label" :value="Number(value)" /></el-select></el-form-item>
            <el-form-item label="单据状态"><el-select v-model="filters.status" clearable placeholder="全部状态" style="width:150px"><el-option v-for="(item, value) in statuses" :key="value" :label="item.label" :value="Number(value)" /></el-select></el-form-item>
            <el-form-item label="仓库"><el-select v-model="filters.warehouseId" clearable filterable placeholder="全部仓库" style="width:180px"><el-option v-for="warehouse in warehouses" :key="warehouse.warehouseId" :label="warehouse.warehouseName" :value="warehouse.warehouseId" /></el-select></el-form-item>
            <el-form-item label="创建日期"><el-date-picker v-model="filters.createTimeStart" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" style="width:165px" /></el-form-item>
            <el-form-item label="至"><el-date-picker v-model="filters.createTimeEnd" type="date" value-format="YYYY-MM-DD" placeholder="结束日期" style="width:165px" /></el-form-item>
            <el-form-item><el-button type="primary" native-type="submit">搜索</el-button><el-button @click="reset">重置</el-button></el-form-item>
          </el-form>
          <div class="actions"><el-button type="primary" plain @click="openEditor()">＋ 新增出库单</el-button><el-button :disabled="!selected.length || selected.some(row => row.status !== 0) || !!actionBusy" @click="removeDrafts(selected)">批量删除草稿</el-button></div>
          <el-alert v-if="error" :title="error" type="error" show-icon :closable="false"><el-button text @click="load">重试</el-button></el-alert>
          <el-alert v-if="lookupError" :title="'仓库数据加载失败：' + lookupError" type="warning" show-icon :closable="false"><el-button text @click="loadWarehouses">重试</el-button></el-alert>
          <el-table v-loading="loading" :data="rows" row-key="stockOutId" stripe @selection-change="selected=$event" empty-text="暂无出库单">
            <el-table-column type="selection" width="50" :selectable="row => row.status === 0" />
            <el-table-column prop="stockOutNo" label="出库单号" min-width="205" />
            <el-table-column label="出库类型" width="145"><template #default="{row}">{{ outTypes[row.outType] || row.outType }}</template></el-table-column>
            <el-table-column label="供应商/客户" min-width="190" show-overflow-tooltip><template #default="{row}">{{ row.bizName || '—' }}</template></el-table-column>
            <el-table-column label="仓库" min-width="145"><template #default="{row}">{{ row.warehouseName || warehouseName(row.warehouseId) }}</template></el-table-column>
            <el-table-column prop="totalQty" label="总数量" width="105" />
            <el-table-column label="状态" width="120"><template #default="{row}"><el-tag :type="statuses[row.status]?.tag || 'info'">{{ statuses[row.status]?.label || row.status }}</el-tag></template></el-table-column>
            <el-table-column prop="createBy" label="制单人" width="120" />
            <el-table-column label="创建时间" width="240"><template #default="{row}"><span class="nowrap">{{ formatTime(row.createTime) }}</span></template></el-table-column>
            <el-table-column label="操作" width="390" fixed="right"><template #default="{row}">
              <el-button v-for="action in stockOutRowActions(row.status)" :key="action.key" link :type="action.type"
                         :disabled="!!actionBusy" @click="performRowAction(row, action.key)">{{ action.label }}</el-button>
            </template></el-table-column>
          </el-table>
          <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[10,20,50,100]" :total="total"
                         layout="total, sizes, prev, pager, next, jumper" @size-change="search" @current-change="load" />
        </section>
      </main>
    </div>

    <wms-dialog v-model="detailVisible" :title="`出库单明细 ${detail.stockOutNo || ''}`" width="min(1280px, 96vw)">
      <el-alert v-if="detailError" :title="detailError" type="error" :closable="false"><el-button text @click="loadDetail">重试</el-button></el-alert>
      <div v-loading="detailLoading">
        <el-descriptions :column="3" border class="detail-summary">
          <el-descriptions-item label="出库单号">{{ detail.stockOutNo || '—' }}</el-descriptions-item>
          <el-descriptions-item label="出库类型">{{ outTypes[detail.outType] || '—' }}</el-descriptions-item>
          <el-descriptions-item label="供应商/客户">{{ detail.bizName || '—' }}</el-descriptions-item>
          <el-descriptions-item label="仓库">{{ detail.warehouseName || warehouseName(detail.warehouseId) }}</el-descriptions-item>
          <el-descriptions-item label="总数量">{{ detail.totalQty ?? '—' }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ statuses[detail.status]?.label || '—' }}</el-descriptions-item>
          <el-descriptions-item label="制单人">{{ detail.createBy || '—' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatTime(detail.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="备注">{{ detail.remark || '—' }}</el-descriptions-item>
        </el-descriptions>
        <el-table :data="detail.items || []" border empty-text="暂无明细">
          <el-table-column prop="goodsCode" label="商品编码" min-width="145" />
          <el-table-column prop="goodsName" label="商品名称" min-width="160" />
          <el-table-column prop="spec" label="规格型号" min-width="155" />
          <el-table-column prop="unit" label="单位" width="80" />
          <el-table-column prop="qty" label="数量" width="95" />
          <el-table-column label="单价" width="105"><template #default="{row}">{{ row.price ?? '—' }}</template></el-table-column>
          <el-table-column label="批次号" min-width="145"><template #default="{row}">{{ row.batchNo || '—' }}</template></el-table-column>
          <el-table-column label="生产日期" width="130"><template #default="{row}">{{ row.productionDate || '—' }}</template></el-table-column>
          <el-table-column label="失效日期" width="130"><template #default="{row}">{{ row.expireDate || '—' }}</template></el-table-column>
          <el-table-column prop="locationCode" label="拣货库位" min-width="130" />
        </el-table>
      </div>
      <template #footer><el-button @click="detailVisible=false">关闭</el-button></template>
    </wms-dialog>

    <wms-dialog v-model="printVisible" title="出库单打印预览" width="min(1080px, 96vw)">
      <el-alert v-if="printError" :title="printError" type="error" :closable="false" show-icon><el-button text @click="loadPrintDetail">重试</el-button></el-alert>
      <div v-loading="printLoading" class="print-preview">
        <div v-if="printData.stockOutId" ref="printSheet" class="print-sheet">
          <h2>出 库 单</h2>
          <div class="print-meta"><span>单号：{{ printData.stockOutNo || '—' }}</span><span>打印时间：{{ printTime }}</span></div>
          <div class="print-summary">
            <span>出库类型：<strong>{{ outTypes[printData.outType] || '—' }}</strong></span>
            <span>供应商/客户：<strong>{{ printData.bizName || '—' }}</strong></span>
            <span>仓库：<strong>{{ printData.warehouseName || warehouseName(printData.warehouseId) }}</strong></span>
            <span>状态：<strong>{{ statuses[printData.status]?.label || '—' }}</strong></span>
            <span>制单人：<strong>{{ printData.createBy || '—' }}</strong></span>
            <span>创建时间：<strong>{{ formatTime(printData.createTime) }}</strong></span>
            <span>总数量：<strong>{{ printModel.totalQty }}</strong></span>
            <span>备注：<strong>{{ printData.remark || '—' }}</strong></span>
          </div>
          <table class="print-table">
            <colgroup><col class="col-sequence"><col class="col-code"><col class="col-name"><col class="col-spec">
              <col class="col-unit"><col class="col-qty"><col class="col-price"><col class="col-amount">
              <col class="col-batch"><col class="col-date"><col class="col-date"><col class="col-location"></colgroup>
            <thead><tr><th>序号</th><th>商品编码</th><th>商品名称</th><th>规格型号</th><th>单位</th><th>数量</th><th>单价</th><th>金额</th><th>批次号</th><th>生产日期</th><th>失效日期</th><th>拣货库位</th></tr></thead>
            <tbody>
              <tr v-for="item in printModel.items" :key="item.itemId || item.sequence">
                <td>{{ item.sequence }}</td><td>{{ item.goodsCode || '—' }}</td><td>{{ item.goodsName || '—' }}</td>
                <td>{{ item.spec || '—' }}</td><td>{{ item.unit || '—' }}</td><td>{{ item.qty }}</td>
                <td>{{ item.priceText }}</td><td>{{ item.amountText }}</td><td>{{ item.batchNo || '—' }}</td>
                <td>{{ item.productionDate || '—' }}</td><td>{{ item.expireDate || '—' }}</td><td>{{ item.locationCode || '—' }}</td>
              </tr>
              <tr v-if="!printModel.items.length"><td colspan="12">暂无商品明细</td></tr>
            </tbody>
            <tfoot><tr><th colspan="5">合计</th><th>{{ printModel.totalQty }}</th><th>—</th><th>{{ printModel.totalAmountText }}</th><th colspan="4"></th></tr></tfoot>
          </table>
          <div class="print-signatures"><span>制单人：<i></i></span><span>审核人：<i></i></span><span>仓管员：<i></i></span><span>领货人：<i></i></span></div>
        </div>
      </div>
      <template #footer><el-button type="primary" :disabled="printLoading || !!printError || !printData.stockOutId" @click="printCurrent">打印</el-button><el-button @click="printVisible=false">关闭</el-button></template>
    </wms-dialog>

    <wms-dialog v-model="editing" class="stock-in-editor" :title="form.stockOutId ? `修改出库单 ${form.stockOutNo}` : '新增出库单'" width="min(1180px, 96vw)"
               :close-on-click-modal="false" :close-on-press-escape="!saving" :show-close="!saving">
      <el-form :model="form" label-width="90px" class="edit-form" @submit.prevent="saveDraft">
        <el-form-item label="出库类型" required><el-select v-model="form.outType" style="width:100%" placeholder="请选择" @change="onTypeChange"><el-option v-for="(label, value) in outTypes" :key="value" :label="label" :value="Number(value)" /></el-select></el-form-item>
        <el-form-item v-if="form.outType === 1 || form.outType === 2" :label="form.outType === 1 ? '客户' : '供应商'" required>
          <el-select v-model="form.bizId" filterable remote :remote-method="loadBusinesses" :loading="businessLoading" style="width:100%" placeholder="输入名称搜索">
            <el-option v-for="item in businesses" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="仓库" required><el-select v-model="form.warehouseId" filterable style="width:100%" placeholder="请选择仓库" @change="onWarehouseChange"><el-option v-for="warehouse in warehouses" :key="warehouse.warehouseId" :label="warehouse.warehouseName" :value="warehouse.warehouseId" /></el-select></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" maxlength="500" placeholder="请输入备注" /></el-form-item>
      </el-form>
      <el-table class="editor-items" :data="form.items" border row-key="key" empty-text="请添加至少一条商品明细">
        <el-table-column label="商品" min-width="205"><template #header><span class="required-label">* </span>商品</template><template #default="{row}"><el-select v-model="row.goodsId" filterable remote :remote-method="loadGoods" :loading="goodsLoading" placeholder="搜索商品" style="width:100%"><el-option v-for="goods in goodsOptions" :key="goods.goodsId" :label="`${goods.goodsCode} · ${goods.goodsName}`" :value="goods.goodsId" /></el-select></template></el-table-column>
        <el-table-column label="数量" width="105"><template #header><span class="required-label">* </span>数量</template><template #default="{row}"><el-input-number v-model="row.qty" :min="1" :max="2147483647" :precision="0" :controls="false" style="width:100%" /></template></el-table-column>
        <el-table-column label="单价" width="115"><template #default="{row}"><el-input-number v-model="row.price" :min="0" :max="9999999999.99" :precision="2" :controls="false" style="width:100%" /></template></el-table-column>
        <el-table-column label="批次号" width="155"><template #default="{row}"><el-input v-model="row.batchNo" maxlength="50" placeholder="可不填" /></template></el-table-column>
        <el-table-column label="生产日期" width="165"><template #default="{row}"><el-date-picker v-model="row.productionDate" type="date" format="YYYY/MM/DD" value-format="YYYY-MM-DD" placeholder="可不填" style="width:100%" /></template></el-table-column>
        <el-table-column label="失效日期" width="165"><template #default="{row}"><el-date-picker v-model="row.expireDate" type="date" format="YYYY/MM/DD" value-format="YYYY-MM-DD" placeholder="可不填" style="width:100%" /></template></el-table-column>
        <el-table-column label="拣货库位" min-width="155"><template #header><span class="required-label">* </span>拣货库位</template><template #default="{row}"><el-select v-model="row.locationId" filterable placeholder="请选择库位" style="width:100%"><el-option v-for="location in availableLocations" :key="location.locationId" :label="location.locationCode" :value="location.locationId" /></el-select></template></el-table-column>
        <el-table-column label="操作" width="80" fixed="right"><template #default="{row}"><el-button link type="danger" @click="removeItem(row.key)">删除</el-button></template></el-table-column>
      </el-table>
      <div class="editor-bottom"><el-button class="add-detail" type="primary" plain @click="addItem">＋ 添加明细</el-button><span>数量合计：<strong>{{ draftTotalQty }}</strong></span></div>
      <template #footer><el-button type="primary" :loading="saving" @click="saveDraft">保存草稿</el-button><el-button :disabled="saving" @click="editing=false">取消</el-button></template>
    </wms-dialog>
  </div>
</template>

<script setup>
import {computed, onMounted, ref} from 'vue'
import {useRoute} from 'vue-router'
import {ElMessage, ElMessageBox} from 'element-plus'
import WmsHeader from '@/components/WmsHeader.vue'
import OutboundSidebar from '@/components/OutboundSidebar.vue'
import {warehouseTree} from '@/api/warehouse'
import {listSuppliers} from '@/api/supplier'
import {listCustomers} from '@/api/customer'
import {listGoods} from '@/api/goods'
import {listStockOut, selectStockOutById, insertStockOut, updateStockOut, deleteStockOutById,
  deleteStockOuts, submitStockOut, auditStockOut, rejectStockOut, cancelStockOut, executeStockOut} from '@/api/stockOut'
import {stockOutRowActions} from '@/utils/stockOutRowActions'
import {buildStockOutPrintModel, printDocument} from '@/utils/print'

const outTypes = {1:'销售出库', 2:'采购退货出库', 3:'调拨出库', 4:'其他出库'}
const statuses = {0:{label:'草稿',tag:'info'},1:{label:'待审核',tag:'warning'},2:{label:'已审核',tag:'primary'},3:{label:'已出库',tag:'success'},4:{label:'已取消',tag:'info'}}
const actions = {submit:{label:'提交审核',run:submitStockOut},audit:{label:'审核通过',run:auditStockOut},reject:{label:'驳回',run:rejectStockOut},cancel:{label:'取消',run:cancelStockOut},execute:{label:'执行出库',run:executeStockOut}}
const rows = ref([]), selected = ref([]), total = ref(0), pageNum = ref(1), pageSize = ref(10)
const filters = ref({stockOutNo:'',outType:null,status:null,warehouseId:null,createTimeStart:'',createTimeEnd:''})
let applied = {}, listVersion = 0, itemKey = 0
const loading = ref(false), error = ref(''), actionBusy = ref(false)
const warehouses = ref([]), lookupError = ref('')
const detailVisible = ref(false), detailLoading = ref(false), detailError = ref(''), detail = ref({})
const printVisible = ref(false), printLoading = ref(false), printError = ref(''), printData = ref({})
const printSheet = ref(null), printTime = ref('')
const printModel = computed(() => buildStockOutPrintModel(printData.value))
let printVersion = 0
const editing = ref(false), saving = ref(false), form = ref(emptyDraft())
const businesses = ref([]), businessLoading = ref(false), goodsOptions = ref([]), goodsLoading = ref(false)
const availableLocations = computed(() => warehouses.value.find(w => w.warehouseId === form.value.warehouseId)
  ?.children?.flatMap(area => area.children || []) || [])
const draftTotalQty = computed(() => form.value.items.reduce((sum, item) => sum + (Number(item.qty) || 0), 0))
function formatTime(value) { return value?.replace('T', ' ') || '—' }
function warehouseName(id) { return warehouses.value.find(w => w.warehouseId === id)?.warehouseName || '—' }
function emptyItem() { return {key:++itemKey, goodsId:null, qty:1, price:null, batchNo:'', productionDate:null, expireDate:null, locationId:null} }
function emptyDraft() { return {stockOutId:null, stockOutNo:'', outType:null, bizId:null, warehouseId:null, remark:'', items:[emptyItem()]} }

async function loadWarehouses() {
  lookupError.value = ''
  try { warehouses.value = await warehouseTree() || [] }
  catch (e) { lookupError.value = e.message }
}
async function load() {
  const current = ++listVersion
  loading.value = true
  error.value = ''
  selected.value = []
  try {
    const data = await listStockOut({...applied,pageNum:pageNum.value,pageSize:pageSize.value})
    if (current !== listVersion) return
    rows.value = data.records || []
    total.value = data.total || 0
    if (pageNum.value > 1 && !rows.value.length) { pageNum.value = Math.max(1, Math.ceil(total.value / pageSize.value)); await load() }
  } catch (e) {
    if (current === listVersion) { error.value = e.message; rows.value = []; total.value = 0 }
  } finally { if (current === listVersion) loading.value = false }
}
function search() {
  if (filters.value.createTimeStart && filters.value.createTimeEnd && filters.value.createTimeStart > filters.value.createTimeEnd) {
    ElMessage.warning('开始日期不能晚于结束日期')
    return
  }
  applied = Object.fromEntries(Object.entries(filters.value).filter(([,value]) => value !== '' && value != null))
  pageNum.value = 1
  load()
}
function reset() {
  filters.value = {stockOutNo:'',outType:null,status:null,warehouseId:null,createTimeStart:'',createTimeEnd:''}
  search()
}
async function loadDetail() {
  if (!detail.value.stockOutId) return
  detailLoading.value = true
  detailError.value = ''
  try { detail.value = await selectStockOutById(detail.value.stockOutId) }
  catch (e) { detailError.value = e.message }
  finally { detailLoading.value = false }
}
function openDetail(row) { detail.value = {stockOutId:row.stockOutId,stockOutNo:row.stockOutNo}; detailVisible.value = true; loadDetail() }
async function loadPrintDetail() {
  const version = ++printVersion
  if (!printData.value.stockOutId) return
  printLoading.value = true
  printError.value = ''
  try {
    const data = await selectStockOutById(printData.value.stockOutId)
    if (version === printVersion) printData.value = data
  } catch (e) { if (version === printVersion) printError.value = e.message }
  finally { if (version === printVersion) printLoading.value = false }
}
function openPrint(row) {
  printData.value = {stockOutId:row.stockOutId,stockOutNo:row.stockOutNo}
  printTime.value = new Date().toLocaleString('zh-CN', {hour12:false})
  printVisible.value = true
  loadPrintDetail()
}
async function printCurrent() {
  try { await printDocument(printSheet.value, `出库单 ${printData.value.stockOutNo}`) }
  catch (e) { ElMessage.error(e.message) }
}
async function loadBusinesses(query = '') {
  if (form.value.outType !== 1 && form.value.outType !== 2) { businesses.value = []; return }
  const outType = form.value.outType
  const selected = businesses.value.find(item => item.id === form.value.bizId)
  businessLoading.value = true
  try {
    const data = outType === 1
      ? await listCustomers({pageNum:1,pageSize:100,customerName:query})
      : await listSuppliers({pageNum:1,pageSize:100,supplierName:query})
    if (form.value.outType !== outType) return
    businesses.value = (data.records || []).map(item => ({id:outType === 1 ? item.customerId : item.supplierId,
      name:outType === 1 ? item.customerName : item.supplierName}))
    if (selected && !businesses.value.some(item => item.id === selected.id)) businesses.value.push(selected)
  } catch (e) { ElMessage.error(e.message) }
  finally { businessLoading.value = false }
}
async function loadGoods(query = '') {
  const selectedIds = new Set(form.value.items.map(item => item.goodsId))
  const selected = goodsOptions.value.filter(item => selectedIds.has(item.goodsId))
  goodsLoading.value = true
  try {
    const data = await listGoods({pageNum:1,pageSize:100,goodsName:query})
    goodsOptions.value = data.records || []
    for (const item of selected) if (!goodsOptions.value.some(goods => goods.goodsId === item.goodsId)) goodsOptions.value.push(item)
  } catch (e) { ElMessage.error(e.message) }
  finally { goodsLoading.value = false }
}
function onTypeChange() { form.value.bizId = null; loadBusinesses() }
function onWarehouseChange() { form.value.items.forEach(item => { item.locationId = null }) }
function addItem() { form.value.items.push(emptyItem()) }
function removeItem(key) { form.value.items = form.value.items.filter(item => item.key !== key) }
async function openEditor(row) {
  if (actionBusy.value) return
  if (!warehouses.value.length) await loadWarehouses()
  if (lookupError.value) { ElMessage.error(lookupError.value); return }
  try {
    if (row) {
      const data = await selectStockOutById(row.stockOutId)
      if (data.status !== 0) { ElMessage.warning('只有草稿出库单可以修改'); await load(); return }
      form.value = {stockOutId:data.stockOutId,stockOutNo:data.stockOutNo,outType:data.outType,bizId:data.bizId,warehouseId:data.warehouseId,
        remark:data.remark || '',items:(data.items || []).map(item => ({...item,key:++itemKey}))}
      await loadBusinesses()
      if (data.bizId && !businesses.value.some(item => item.id === data.bizId)) businesses.value.push({id:data.bizId,name:data.bizName || String(data.bizId)})
      await loadGoods()
      for (const item of data.items || []) if (!goodsOptions.value.some(goods => goods.goodsId === item.goodsId)) {
        goodsOptions.value.push({goodsId:item.goodsId,goodsCode:item.goodsCode,goodsName:item.goodsName})
      }
    } else {
      form.value = emptyDraft()
      businesses.value = []
      await loadGoods()
    }
    editing.value = true
  } catch (e) { ElMessage.error(e.message) }
}
function validateDraft() {
  if (!form.value.outType || !form.value.warehouseId) return '请选择出库类型和仓库'
  if ((form.value.outType === 1 || form.value.outType === 2) && !form.value.bizId) return '请选择供应商或客户'
  if (!form.value.items.length) return '请添加至少一条商品明细'
  for (const item of form.value.items) {
    if (!item.goodsId || !item.locationId || !Number.isInteger(item.qty) || item.qty <= 0) return '请填写每条明细的商品、数量和库位'
    if (item.productionDate && item.expireDate && item.expireDate < item.productionDate) return '失效日期不能早于生产日期'
  }
  return ''
}
async function saveDraft() {
  if (saving.value) return
  const problem = validateDraft()
  if (problem) { ElMessage.warning(problem); return }
  saving.value = true
  const data = {stockOutId:form.value.stockOutId,outType:form.value.outType,
    bizId:form.value.outType <= 2 ? form.value.bizId : null,warehouseId:form.value.warehouseId,
    remark:form.value.remark,items:form.value.items.map(item => ({goodsId:item.goodsId,qty:item.qty,
      price:item.price ?? null,batchNo:item.batchNo || '',productionDate:item.productionDate || null,
      expireDate:item.expireDate || null,locationId:item.locationId}))}
  try {
    if (data.stockOutId) await updateStockOut(data)
    else await insertStockOut(data)
    editing.value = false
    ElMessage.success('草稿保存成功')
    await load()
  } catch (e) { ElMessage.error(e.message) }
  finally { saving.value = false }
}
async function runAction(row, kind) {
  if (actionBusy.value) return
  const action = actions[kind]
  try {
    await ElMessageBox.confirm(`确定对出库单 ${row.stockOutNo} 执行“${action.label}”？`, '系统提示',
      {type:'warning',confirmButtonText:'确定',cancelButtonText:'取消'})
    actionBusy.value = true
    await action.run(row.stockOutId)
    ElMessage.success(action.label + '成功')
    await load()
  } catch (e) { if (e !== 'cancel' && e !== 'close') ElMessage.error(e?.message || '操作失败') }
  finally { actionBusy.value = false }
}
function performRowAction(row, kind) {
  if (kind === 'detail') return openDetail(row)
  if (kind === 'print') return openPrint(row)
  if (kind === 'edit') return openEditor(row)
  if (kind === 'delete') return removeDrafts([row])
  return runAction(row, kind)
}
async function removeDrafts(targets) {
  if (actionBusy.value || !targets.length) return
  try {
    await ElMessageBox.confirm(`确定删除选中的 ${targets.length} 张草稿出库单？`, '系统提示',
      {type:'warning',confirmButtonText:'删除',cancelButtonText:'取消'})
    actionBusy.value = true
    if (targets.length === 1) await deleteStockOutById(targets[0].stockOutId)
    else await deleteStockOuts(targets.map(item => item.stockOutId))
    ElMessage.success('删除成功')
    await load()
  } catch (e) { if (e !== 'cancel' && e !== 'close') ElMessage.error(e?.message || '删除失败') }
  finally { actionBusy.value = false }
}
const route = useRoute()
onMounted(() => {
  if (route.query.status === '1') { filters.value.status = 1; search() }
  else load()
  loadWarehouses()
})
</script>

<style scoped>
.stock-out-shell { min-height: 100vh; background: #f3f6fa; font: 16px/1.5 "Microsoft YaHei", sans-serif; --el-color-primary:#3289ee; --el-font-size-base:16px; --el-component-size:40px; }
.layout { display: flex; min-height: calc(100vh - 88px); }
main { padding: 24px; min-width: 0; flex: 1; }
.el-breadcrumb { margin-bottom: 22px; font-size: 15px; }
.panel { padding: 24px; background: #fff; border: 1px solid #e6ecf3; border-radius: 12px; }
.heading { display: flex; align-items: center; justify-content: space-between; gap: 16px; margin-bottom: 24px; }
h1 { margin: 0 0 6px; color: #1e293b; font-size: 24px; }
.heading p { margin: 0; color: #64748b; }
.heading span { color: #64748b; white-space: nowrap; }
.filters { display: flex; flex-wrap: wrap; gap: 0 18px; padding: 20px 20px 0; margin-bottom: 20px; background: #f7f9fc; border: 1px solid #edf1f6; border-radius: 8px; }
.filters :deep(.el-form-item) { margin-right: 0; margin-bottom: 20px; }
.filters :deep(.el-input) { width: 205px; }
.actions { display: flex; gap: 12px; margin-bottom: 18px; }
.actions :deep(.el-button + .el-button) { margin-left: 0; }
.nowrap { white-space: nowrap; }
:deep(.el-button), :deep(.el-form-item__label), :deep(.el-input__inner), :deep(.el-select__selected-item), :deep(.el-textarea__inner) { font-size: 16px; }
:deep(.el-table) { font-size: 18px; --el-table-header-bg-color:#f1f5fa; --el-table-header-text-color:#475569; --el-table-text-color:#334155; border: 1px solid #e8edf4; border-radius: 8px; }
:deep(.el-table th.el-table__cell) { height: 54px; font-weight: 600; }
:deep(.el-table td.el-table__cell) { min-height: 62px; padding: 12px 0; }
:deep(.el-table .cell) { line-height: 26px; }
:deep(.el-tag) { font-size: 16px; }
.el-pagination { justify-content: flex-end; margin-top: 24px; }
.el-alert { margin-bottom: 16px; }
.detail-summary { margin-bottom: 20px; }
.print-preview { overflow: auto; min-height: 180px; }
.print-sheet { min-width: 940px; padding: 18px 6px 12px; color: #222; font-size: 14px; }
.print-sheet h2 { margin: 0 0 16px; text-align: center; letter-spacing: .55em; font-size: 28px; font-weight: 600; }
.print-meta { display: flex; justify-content: space-between; gap: 20px; margin-bottom: 12px; }
.print-summary { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 8px 14px; border: 1px solid #555; padding: 12px; margin-bottom: 14px; }
.print-summary span { overflow-wrap: anywhere; }
.print-table { width: 100%; border-collapse: collapse; table-layout: fixed; font-size: 13px; }
.print-table th, .print-table td { border: 1px solid #555; padding: 8px 4px; text-align: center; overflow-wrap: anywhere; vertical-align: middle; }
.print-table th { background: #f3f4f6; font-weight: 600; }
.print-table col.col-sequence { width: 4%; }
.print-table col.col-code { width: 10%; }
.print-table col.col-name { width: 13%; }
.print-table col.col-spec { width: 11%; }
.print-table col.col-unit { width: 5%; }
.print-table col.col-qty { width: 6%; }
.print-table col.col-price, .print-table col.col-amount { width: 8%; }
.print-table col.col-batch { width: 11%; }
.print-table col.col-date { width: 8%; }
.print-table col.col-location { width: 8%; }
.print-signatures { display: flex; justify-content: space-between; gap: 12px; margin-top: 42px; }
.print-signatures span { white-space: nowrap; }
.print-signatures i { display: inline-block; width: 80px; border-bottom: 1px solid #555; }
.edit-form { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 0 24px; margin-bottom: 12px; }
.edit-form :deep(.el-form-item) { margin-bottom: 16px; }
.editor-items :deep(.el-table__cell) { padding: 7px 0; }
.editor-items :deep(.cell) { padding: 0 7px; }
.editor-items :deep(.el-input__wrapper), .editor-items :deep(.el-select__wrapper) { min-height: 34px; }
.editor-bottom { display: flex; align-items: center; justify-content: space-between; gap: 12px; margin-top: 10px; }
.editor-bottom strong { color: #3289ee; }
.add-detail { border-style: dashed; }
.required-label { color: #f56c6c; }
@media (max-width: 800px) { main { padding: 12px; } .panel { padding: 16px; } .edit-form { grid-template-columns: 1fr; } .el-pagination { overflow: auto; justify-content: flex-start; } }
@media (max-width: 560px) { .layout { display: block; } .filters :deep(.el-form-item) { width: 100%; } }
</style>
