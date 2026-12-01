<template>
  <div class="inventory-shell">
    <WmsHeader />
    <div class="inventory-layout">
      <InventorySidebar />
      <main class="inventory-main">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/index' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>库存管理</el-breadcrumb-item>
          <el-breadcrumb-item>实时库存</el-breadcrumb-item>
        </el-breadcrumb>
        <section class="inventory-panel">
          <el-form inline class="inventory-filters" @submit.prevent="search">
            <el-form-item label="仓库">
              <el-select v-model="filters.warehouseId" clearable filterable placeholder="全部仓库" @change="onWarehouseChange">
                <el-option v-for="item in warehouses" :key="item.warehouseId" :label="item.warehouseName" :value="item.warehouseId" />
              </el-select>
            </el-form-item>
            <el-form-item label="商品"><el-input v-model="filters.goodsKeyword" clearable placeholder="编码 / 名称" /></el-form-item>
            <el-form-item label="库位编码">
              <el-select v-model="filters.locationId" clearable filterable placeholder="请选择库位">
                <el-option v-for="item in locations" :key="item.locationId" :label="`${item.locationCode} · ${item.warehouseName}`" :value="item.locationId" />
              </el-select>
            </el-form-item>
            <el-form-item label="批次号"><el-input v-model="filters.batchNo" clearable placeholder="请输入批次号" /></el-form-item>
            <el-form-item><el-checkbox v-model="filters.showZeroStock">显示零库存</el-checkbox></el-form-item>
            <el-form-item><el-button type="primary" native-type="submit">搜索</el-button><el-button @click="reset">重置</el-button></el-form-item>
          </el-form>
          <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon><el-button text @click="load">重试</el-button></el-alert>
          <el-alert v-if="lookupError" :title="'仓库与库位加载失败：' + lookupError" type="warning" :closable="false" show-icon><el-button text @click="loadWarehouses">重试</el-button></el-alert>
          <el-table v-loading="loading" :data="rows" row-key="inventoryId" border empty-text="暂无库存记录">
            <el-table-column prop="warehouseName" label="仓库" min-width="150" />
            <el-table-column prop="locationCode" label="库位编码" min-width="145" />
            <el-table-column prop="goodsCode" label="商品编码" min-width="145" />
            <el-table-column prop="goodsName" label="商品名称" min-width="200" show-overflow-tooltip />
            <el-table-column prop="spec" label="规格型号" min-width="180" show-overflow-tooltip />
            <el-table-column prop="unit" label="单位" width="85" />
            <el-table-column label="批次号" min-width="145"><template #default="{ row }">{{ row.batchNo || '—' }}</template></el-table-column>
            <el-table-column prop="qty" label="在库数量" width="115" align="right" />
            <el-table-column prop="frozenQty" label="冻结数量" width="115" align="right" />
            <el-table-column label="可用数量" width="115" align="right"><template #default="{ row }"><strong :class="{ 'inventory-low': row.availableQty <= 0 }">{{ row.availableQty ?? (row.qty - row.frozenQty) }}</strong></template></el-table-column>
            <el-table-column label="最后变动时间" width="240"><template #default="{ row }"><span class="inventory-nowrap">{{ formatTime(row.updateTime || row.createTime) }}</span></template></el-table-column>
            <el-table-column label="操作" width="90" fixed="right"><template #default="{ row }"><el-button link type="primary" @click="openLogs(row)">流水</el-button></template></el-table-column>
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
import { useRouter } from 'vue-router'
import WmsHeader from '@/components/WmsHeader.vue'
import InventorySidebar from '@/components/InventorySidebar.vue'
import { warehouseTree } from '@/api/warehouse'
import { selectInventoryList } from '@/api/inventory'
import { inventoryLocations } from '@/utils/inventoryLocations'

const router = useRouter()
const warehouses = ref([]), lookupError = ref('')
const filters = ref(emptyFilters())
const rows = ref([]), total = ref(0), pageNum = ref(1), pageSize = ref(10)
const loading = ref(false), error = ref('')
const locations = computed(() => inventoryLocations(warehouses.value, filters.value.warehouseId))
let applied = {}, requestVersion = 0

function emptyFilters() { return { warehouseId: null, goodsKeyword: '', locationId: null, batchNo: '', showZeroStock: false } }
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
    const data = await selectInventoryList({ ...applied, pageNum: pageNum.value, pageSize: pageSize.value })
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
  applied = Object.fromEntries(Object.entries(filters.value).filter(([, value]) => value !== '' && value != null))
  pageNum.value = 1
  load()
}
function reset() { filters.value = emptyFilters(); search() }
function openLogs(row) {
  router.push({ path: '/inventory-logs', query: {
    goodsId: row.goodsId, warehouseId: row.warehouseId, locationId: row.locationId,
  } })
}
onMounted(() => { search(); loadWarehouses() })
</script>

<style src="./inventory.css"></style>
