<template>
  <div class="inventory-shell">
    <WmsHeader />
    <div class="inventory-layout">
      <InventorySidebar />
      <main class="inventory-main">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/index' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>库存管理</el-breadcrumb-item>
          <el-breadcrumb-item>库存流水</el-breadcrumb-item>
        </el-breadcrumb>
        <section class="inventory-panel">
          <el-form inline class="inventory-filters" @submit.prevent="search">
            <el-form-item label="业务类型">
              <el-select v-model="filters.bizType" clearable placeholder="全部类型">
                <el-option v-for="(name, code) in types" :key="code" :label="name" :value="Number(code)" />
              </el-select>
            </el-form-item>
            <el-form-item label="业务单号"><el-input v-model="filters.bizNo" clearable placeholder="请输入业务单号" /></el-form-item>
            <el-form-item label="商品"><el-input v-model="filters.goodsKeyword" clearable placeholder="编码 / 名称" /></el-form-item>
            <el-form-item v-if="filters.goodsId" label="当前商品"><el-tag closable @close="filters.goodsId = null">商品 ID {{ filters.goodsId }}</el-tag></el-form-item>
            <el-form-item label="仓库">
              <el-select v-model="filters.warehouseId" clearable filterable placeholder="全部仓库" @change="onWarehouseChange">
                <el-option v-for="item in warehouses" :key="item.warehouseId" :label="item.warehouseName" :value="item.warehouseId" />
              </el-select>
            </el-form-item>
            <el-form-item label="库位编码">
              <el-select v-model="filters.locationId" clearable filterable placeholder="请选择库位">
                <el-option v-for="item in locations" :key="item.locationId" :label="`${item.locationCode} · ${item.warehouseName}`" :value="item.locationId" />
              </el-select>
            </el-form-item>
            <el-form-item label="操作时间"><el-date-picker v-model="filters.beginDate" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" /></el-form-item>
            <el-form-item label="至"><el-date-picker v-model="filters.endDate" type="date" value-format="YYYY-MM-DD" placeholder="结束日期" /></el-form-item>
            <el-form-item><el-button type="primary" native-type="submit">搜索</el-button><el-button @click="reset">重置</el-button></el-form-item>
          </el-form>
          <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon><el-button text @click="load">重试</el-button></el-alert>
          <el-alert v-if="lookupError" :title="'仓库与库位加载失败：' + lookupError" type="warning" :closable="false" show-icon><el-button text @click="loadWarehouses">重试</el-button></el-alert>
          <el-table v-loading="loading" :data="rows" row-key="logId" border empty-text="暂无库存流水">
            <el-table-column prop="bizNo" label="业务单号" min-width="200" />
            <el-table-column label="业务类型" width="115"><template #default="{ row }"><el-tag :type="row.bizType === 2 ? 'danger' : row.bizType === 1 ? 'success' : 'info'">{{ types[row.bizType] || '其他' }}</el-tag></template></el-table-column>
            <el-table-column prop="warehouseName" label="仓库" min-width="145" />
            <el-table-column prop="locationCode" label="库位编码" min-width="145" />
            <el-table-column prop="goodsCode" label="商品编码" min-width="145" />
            <el-table-column prop="goodsName" label="商品名称" min-width="190" show-overflow-tooltip />
            <el-table-column label="批次号" min-width="145"><template #default="{ row }">{{ row.batchNo || '—' }}</template></el-table-column>
            <el-table-column prop="beforeQty" label="变动前" width="105" align="right" />
            <el-table-column label="变动数量" width="115" align="right"><template #default="{ row }"><strong :class="row.changeQty < 0 ? 'inventory-negative' : 'inventory-positive'">{{ row.changeQty > 0 ? '+' : '' }}{{ row.changeQty }}</strong></template></el-table-column>
            <el-table-column prop="afterQty" label="变动后" width="105" align="right" />
            <el-table-column label="操作时间" width="240"><template #default="{ row }"><span class="inventory-nowrap">{{ formatTime(row.createTime) }}</span></template></el-table-column>
          </el-table>
          <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[10, 20, 50, 100]" :total="total"
                         layout="total, sizes, prev, pager, next, jumper" @size-change="search" @current-change="load" />
        </section>
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import WmsHeader from '@/components/WmsHeader.vue'
import InventorySidebar from '@/components/InventorySidebar.vue'
import { warehouseTree } from '@/api/warehouse'
import { selectLogList } from '@/api/inventory'
import { inventoryLocations } from '@/utils/inventoryLocations'

const route = useRoute()
const types = { 1: '入库', 2: '出库', 3: '调整', 4: '移库', 5: '盘点' }
const warehouses = ref([]), lookupError = ref('')
const filters = ref(emptyFilters())
const rows = ref([]), total = ref(0), pageNum = ref(1), pageSize = ref(10)
const loading = ref(false), error = ref('')
const locations = computed(() => inventoryLocations(warehouses.value, filters.value.warehouseId))
let applied = {}, requestVersion = 0

function emptyFilters() { return { bizType: null, bizNo: '', goodsKeyword: '', goodsId: null, warehouseId: null, locationId: null, beginDate: '', endDate: '' } }
function formatTime(value) { return value?.replace('T', ' ') || '—' }
function onWarehouseChange() { filters.value.locationId = null }
async function loadWarehouses() {
  lookupError.value = ''
  try { warehouses.value = await warehouseTree() || [] }
  catch (e) { lookupError.value = e.message }
}
async function load() {
  const version = ++requestVersion
  loading.value = true
  error.value = ''
  try {
    const data = await selectLogList({ ...applied, pageNum: pageNum.value, pageSize: pageSize.value })
    if (version !== requestVersion) return
    rows.value = data.records || []
    total.value = data.total || 0
    if (pageNum.value > 1 && !rows.value.length) {
      pageNum.value = Math.max(1, Math.ceil(total.value / pageSize.value))
      await load()
    }
  } catch (e) {
    if (version === requestVersion) { error.value = e.message; rows.value = []; total.value = 0 }
  } finally { if (version === requestVersion) loading.value = false }
}
function search() {
  if (filters.value.beginDate && filters.value.endDate && filters.value.beginDate > filters.value.endDate) {
    ElMessage.warning('开始日期不能晚于结束日期')
    return
  }
  const { beginDate, endDate, ...other } = filters.value
  applied = Object.fromEntries(Object.entries(other).filter(([, value]) => value !== '' && value != null))
  if (beginDate) applied.beginTime = beginDate + ' 00:00:00'
  if (endDate) applied.endTime = endDate + ' 23:59:59'
  pageNum.value = 1
  load()
}
function reset() { filters.value = emptyFilters(); search() }
onMounted(() => {
  for (const key of ['goodsId', 'warehouseId', 'locationId']) {
    const value = Number(route.query[key])
    if (Number.isSafeInteger(value) && value > 0) filters.value[key] = value
  }
  const bizType = Number(route.query.bizType)
  if ([1, 2, 3, 4, 5].includes(bizType)) filters.value.bizType = bizType
  if (typeof route.query.bizNo === 'string') filters.value.bizNo = route.query.bizNo
  search()
  loadWarehouses()
})
</script>

<style src="./inventory.css"></style>
