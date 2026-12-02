<template>
  <div class="inventory-shell">
    <WmsHeader />
    <div class="inventory-layout">
      <InventorySidebar />
      <main class="inventory-main">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/index' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>库存管理</el-breadcrumb-item>
          <el-breadcrumb-item>库存预警</el-breadcrumb-item>
        </el-breadcrumb>
        <section class="inventory-panel" aria-label="库存预警列表">
          <el-form inline class="inventory-filters" @submit.prevent="search">
            <el-form-item label="预警类型">
              <el-select v-model="filters.warningType" clearable placeholder="全部">
                <el-option label="低库存" :value="1" />
                <el-option label="超储" :value="2" />
              </el-select>
            </el-form-item>
            <el-form-item label="商品"><el-input v-model="filters.goodsKeyword" clearable placeholder="编码 / 名称" /></el-form-item>
            <el-form-item>
              <el-button type="primary" native-type="submit">搜索</el-button>
              <el-button @click="reset">重置</el-button>
            </el-form-item>
          </el-form>
          <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon>
            <el-button text @click="load">重试</el-button>
          </el-alert>
          <el-table v-loading="loading" :data="rows" row-key="goodsId" border empty-text="暂无库存预警">
            <el-table-column prop="goodsCode" label="商品编码" min-width="145" />
            <el-table-column prop="goodsName" label="商品名称" min-width="190" show-overflow-tooltip />
            <el-table-column label="分类" min-width="130"><template #default="{ row }">{{ row.categoryName || '—' }}</template></el-table-column>
            <el-table-column label="规格型号" min-width="190" show-overflow-tooltip><template #default="{ row }">{{ row.spec || '—' }}</template></el-table-column>
            <el-table-column label="单位" width="85"><template #default="{ row }">{{ row.unit || '—' }}</template></el-table-column>
            <el-table-column prop="totalQty" label="在库合计" width="125" align="right" />
            <el-table-column prop="minStock" label="安全下限" width="125" align="right" />
            <el-table-column label="库存上限" width="125" align="right"><template #default="{ row }">{{ row.maxStock ?? '—' }}</template></el-table-column>
            <el-table-column label="预警类型" width="125" align="center">
              <template #default="{ row }"><el-tag :type="row.warningType === 1 ? 'danger' : 'warning'">{{ row.warningType === 1 ? '低库存' : '超储' }}</el-tag></template>
            </el-table-column>
            <el-table-column label="缺口/超出数量" width="160" align="right">
              <template #default="{ row }"><strong :class="row.warningType === 1 ? 'inventory-negative' : 'warning-excess'">{{ row.diffQty }}</strong></template>
            </el-table-column>
          </el-table>
          <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[10, 20, 50, 100]" :total="total"
                         layout="total, sizes, prev, pager, next, jumper" @size-change="search" @current-change="load" />
        </section>
      </main>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import WmsHeader from '@/components/WmsHeader.vue'
import InventorySidebar from '@/components/InventorySidebar.vue'
import { selectStockWarnings } from '@/api/stockWarning'

const filters = ref(emptyFilters())
const rows = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const error = ref('')
let applied = {}
let requestVersion = 0

function emptyFilters() { return { warningType: null, goodsKeyword: '' } }
async function load() {
  const version = ++requestVersion
  loading.value = true
  error.value = ''
  try {
    const data = await selectStockWarnings({ ...applied, pageNum: pageNum.value, pageSize: pageSize.value })
    if (version !== requestVersion) return
    rows.value = data.records || []
    total.value = data.total || 0
    if (pageNum.value > 1 && !rows.value.length) {
      pageNum.value = Math.max(1, Math.ceil(total.value / pageSize.value))
      await load()
    }
  } catch (e) {
    if (version === requestVersion) error.value = e.message
  } finally {
    if (version === requestVersion) loading.value = false
  }
}
function search() {
  applied = { ...filters.value, goodsKeyword: filters.value.goodsKeyword.trim() }
  pageNum.value = 1
  load()
}
function reset() { filters.value = emptyFilters(); search() }
onMounted(search)
</script>

<style src="../inventory/inventory.css"></style>
<style scoped>
.warning-excess { color: #b7791f; }
</style>
