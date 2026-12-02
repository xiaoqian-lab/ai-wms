<template>
  <div class="goods-shell">
    <WmsHeader />
    <div class="body">
      <BaseDataSidebar />
      <main>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item>首页</el-breadcrumb-item>
          <el-breadcrumb-item>基础数据</el-breadcrumb-item>
          <el-breadcrumb-item>商品管理</el-breadcrumb-item>
        </el-breadcrumb>
        <section class="panel">
          <div class="panel-heading">
            <div><h1>商品管理</h1>
              <p>维护商品资料、分类和库存预警上下限</p></div>
            <span class="record-count">共 <strong>{{ total }}</strong> 件商品</span></div>
          <el-form inline class="filters" @submit.prevent="search">
            <el-form-item label="商品编码">
              <el-input v-model="filters.goodsCode" clearable placeholder="请输入商品编码"/>
            </el-form-item>
            <el-form-item label="商品名称">
              <el-input v-model="filters.goodsName" clearable placeholder="请输入商品名称"/>
            </el-form-item>
            <el-form-item label="商品分类">
              <el-tree-select v-model="filters.categoryId" :data="categoryTree" node-key="categoryId"
                :props="categoryProps" check-strictly filterable clearable :loading="categoriesLoading" style="width:240px" placeholder="全部分类（含子分类）" />
            </el-form-item>
            <el-form-item label="规格型号"><el-input v-model="filters.spec" clearable placeholder="请输入规格型号" /></el-form-item>
            <el-form-item label="状态">
              <el-select v-model="filters.status" style="width:110px">
                <el-option label="全部" value=""/>
                <el-option label="启用" :value="1"/>
                <el-option label="停用" :value="0"/>
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" native-type="submit">搜索</el-button>
              <el-button @click="reset">重置</el-button>
            </el-form-item>
          </el-form>
          <el-alert v-if="categoryError" :title="'分类加载失败：' + categoryError" type="error" :closable="false"><el-button text @click="loadCategories">重试</el-button></el-alert>
          <div class="actions">
            <el-button type="primary" plain @click="openEditor()">＋ 新增</el-button>
            <el-button :disabled="selected.length !== 1 || busy" @click="openEditor(selected[0])">修改</el-button>
            <el-button :disabled="selected.length === 0 || busy || loading" @click="remove(selected)">删除</el-button>
            <el-button class="export-button" type="primary" plain :icon="Download" :loading="exporting" :disabled="loading || busy"
                       title="导出当前搜索条件下的全部商品" @click="handleExport">
              {{ exporting ? '正在导出' : '导出' }}
            </el-button>
            <el-button type="primary" plain :icon="Upload" :disabled="busy || importing" @click="openImport">导入</el-button>
          </div>
          <el-alert v-if="error" :title="error" type="error" show-icon :closable="false">
            <el-button text @click="load">重试</el-button>
          </el-alert>
          <el-table stripe v-loading="loading" :data="rows" row-key="goodsId" @selection-change="selected=$event"
                    empty-text="暂无商品数据">
            <el-table-column type="selection" width="48"/>
            <el-table-column prop="goodsCode" label="商品编码" width="180"/>
            <el-table-column prop="goodsName" label="商品名称" min-width="150" show-overflow-tooltip/>
            <el-table-column label="商品分类" min-width="180" show-overflow-tooltip>
              <template #default="{row}">{{ categoryNames.get(String(row.categoryId)) || row.categoryId }}</template>
            </el-table-column>
            <el-table-column prop="spec" label="规格型号" min-width="180" show-overflow-tooltip />
            <el-table-column prop="unit" label="单位" width="90" />
            <el-table-column prop="totalQty" label="当前库存" width="120"><template #default="{row}">{{ row.totalQty ?? 0 }}</template></el-table-column>
            <el-table-column prop="availableQty" label="可用库存" width="120"><template #default="{row}">{{ row.availableQty ?? 0 }}</template></el-table-column>
            <el-table-column prop="minStock" label="安全库存" width="120" />
            <el-table-column label="库存上限" width="120"><template #default="{row}">{{ row.maxStock ?? '不限' }}</template></el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{row}">
                <el-tag round :type="row.status===1?'success':'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip/>
            <el-table-column label="创建时间" width="240">
              <template #default="{row}"><span style="white-space: nowrap">{{ row.createTime?.replace('T', ' ') || '—' }}</span></template>
            </el-table-column>
            <el-table-column label="操作" width="320" fixed="right">
              <template #default="{row}">
                <el-button link type="primary" :disabled="busy" @click="openInventory(row)">库存</el-button>
                <el-button link type="primary" :disabled="busy" @click="showDetail(row)">详情</el-button>
                <el-button link type="primary" :disabled="busy" @click="openEditor(row)">修改</el-button>
                <el-button link :type="row.status===1?'warning':'success'" :disabled="busy" @click="toggle(row)">
                  {{ row.status === 1 ? '停用' : '启用' }}
                </el-button>
                <el-button link type="danger" :disabled="busy" @click="remove(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination v-model:current-page="page" v-model:page-size="size" :page-sizes="[10,20,50,100]"
                         :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="search"
                         @current-change="load"/>
        </section>
      </main>
    </div>
    <wms-dialog v-model="detailVisible" title="商品详情" width="min(720px, 94vw)">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="商品编码">{{ detail.goodsCode }}</el-descriptions-item>
        <el-descriptions-item label="商品名称">{{ detail.goodsName }}</el-descriptions-item>
        <el-descriptions-item label="分类">{{ categoryNames.get(String(detail.categoryId)) || detail.categoryId }}</el-descriptions-item>
        <el-descriptions-item label="规格型号">{{ detail.spec || '—' }}</el-descriptions-item>
        <el-descriptions-item label="单位">{{ detail.unit || '—' }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ detail.status === 1 ? '启用' : '停用' }}</el-descriptions-item>
        <el-descriptions-item label="库存下限">{{ detail.minStock }}</el-descriptions-item>
        <el-descriptions-item label="库存上限">{{ detail.maxStock ?? '不限' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ detail.createTime?.replace('T', ' ') || '—' }}</el-descriptions-item>
        <el-descriptions-item label="更新时间" :span="2">{{ detail.updateTime?.replace('T', ' ') || '—' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark || '—' }}</el-descriptions-item>
      </el-descriptions>
    </wms-dialog>
    <wms-dialog v-model="inventoryVisible" class="inventory-dialog"
               :title="`${inventoryProduct.goodsName || '商品'} · 库存详情`" width="min(1100px, 96vw)">
      <h3>库存分布</h3>
      <el-alert v-if="inventoryError" :title="inventoryError" type="error" :closable="false">
        <el-button text @click="loadInventoryDistribution">重试</el-button>
      </el-alert>
      <el-table v-loading="inventoryLoading" :data="inventoryRows" border empty-text="暂无库存数据">
        <el-table-column prop="warehouseName" label="仓库" min-width="145" />
        <el-table-column prop="locationCode" label="库位" min-width="130" />
        <el-table-column prop="batchNo" label="批次号" min-width="150"><template #default="{row}">{{ row.batchNo || '—' }}</template></el-table-column>
        <el-table-column prop="qty" label="在库数量" min-width="115" />
        <el-table-column prop="frozenQty" label="冻结数量" min-width="115" />
        <el-table-column prop="availableQty" label="可用数量" min-width="115" />
      </el-table>
      <h3>库存流水</h3>
      <el-alert v-if="inventoryLogError" :title="inventoryLogError" type="error" :closable="false">
        <el-button text @click="loadInventoryLogs">重试</el-button>
      </el-alert>
      <el-table v-loading="inventoryLogLoading" :data="inventoryLogs" border empty-text="暂无库存流水">
        <el-table-column label="时间" width="205"><template #default="{row}">{{ formatTime(row.createTime) }}</template></el-table-column>
        <el-table-column label="类型" width="95"><template #default="{row}">{{ inventoryLogTypes[row.bizType] || '其他' }}</template></el-table-column>
        <el-table-column prop="bizNo" label="业务单号" min-width="165" />
        <el-table-column prop="warehouseName" label="仓库" min-width="130" />
        <el-table-column prop="locationCode" label="库位" min-width="120" />
        <el-table-column prop="batchNo" label="批次号" min-width="145"><template #default="{row}">{{ row.batchNo || '—' }}</template></el-table-column>
        <el-table-column prop="beforeQty" label="变动前" width="100" />
        <el-table-column label="变动数量" width="115"><template #default="{row}"><span :class="row.changeQty > 0 ? 'stock-positive' : 'stock-negative'">{{ row.changeQty > 0 ? '+' : '' }}{{ row.changeQty }}</span></template></el-table-column>
        <el-table-column prop="afterQty" label="变动后" width="100" />
      </el-table>
      <el-pagination v-model:current-page="inventoryLogPage" v-model:page-size="inventoryLogSize"
                     :page-sizes="[10,20,50,100]" :total="inventoryLogTotal"
                     layout="total, sizes, prev, pager, next" @size-change="resetInventoryLogPage"
                     @current-change="loadInventoryLogs" />
      <template #footer><el-button @click="inventoryVisible=false">关闭</el-button></template>
    </wms-dialog>
    <wms-dialog v-model="importVisible" title="导入商品" width="min(680px, 94vw)"
               :close-on-click-modal="false" :close-on-press-escape="!importing" :show-close="!importing">
      <div class="import-guide">
        <p>先下载模板，在“商品”页填写数据，删除示例行后上传。</p>
        <el-button :icon="Download" :loading="templateDownloading" :disabled="importing" @click="handleDownloadTemplate">下载导入模板</el-button>
      </div>
      <el-alert title="编码、名称、分类ID必填，编码不可重复；库存上限不得小于下限。合法行将导入，错误行会列出原因；重新上传时只保留需要修正的失败行。"
                type="info" show-icon :closable="false" />
      <div class="import-file">
        <label for="goods-import-file">选择 Excel 文件（.xls / .xlsx，最大 5MB）</label>
        <input id="goods-import-file" ref="importInput" type="file" accept=".xls,.xlsx" :disabled="importing" @change="chooseImportFile" />
        <p v-if="importFile">已选择：{{ importFile.name }}</p>
      </div>
      <el-alert v-if="importError" :title="importError" type="error" show-icon :closable="false" />
      <section v-if="importResult" class="import-result" aria-live="polite">
        <el-alert :title="'导入完成：成功 ' + importResult.success + ' 条，失败 ' + importResult.failed + ' 条'"
                  :type="importResult.failed ? 'warning' : 'success'" show-icon :closable="false" />
        <p v-if="importResult.success">成功记录已写入，列表已按当前搜索条件刷新。</p>
        <ul v-if="importResult.errors?.length" class="import-errors"><li v-for="(message, index) in importResult.errors" :key="index">{{ message }}</li></ul>
      </section>
      <template #footer>
        <el-button :disabled="importing" @click="importVisible=false">关闭</el-button>
        <el-button type="primary" :loading="importing" :disabled="!importFile || importing" @click="submitImport">开始导入</el-button>
      </template>
    </wms-dialog>
    <wms-dialog v-model="editing" :title="form.goodsId?'修改商品':'新增商品'" width="min(600px, 94vw)"
               :close-on-click-modal="false" :close-on-press-escape="!saving" :show-close="!saving">
      <el-form ref="formRef" :disabled="saving" :model="form" :rules="rules" label-width="100px" @submit.prevent="save">
        <el-form-item label="商品编码" prop="goodsCode">
          <el-input v-model="form.goodsCode" maxlength="50"/>
        </el-form-item>
        <el-form-item label="商品名称" prop="goodsName">
          <el-input v-model="form.goodsName" maxlength="100"/>
        </el-form-item>
        <el-form-item label="商品分类" prop="categoryId">
          <el-tree-select v-model="form.categoryId" :data="categoryTree" node-key="categoryId" :props="categoryProps"
            check-strictly filterable :loading="categoriesLoading" style="width:100%" placeholder="请选择分类（显示名称及ID）" />
        </el-form-item>
        <el-form-item label="规格型号"><el-input v-model="form.spec" maxlength="100" /></el-form-item>
        <el-form-item label="基本单位"><el-input v-model="form.unit" maxlength="20" /></el-form-item>
        <el-form-item label="库存下限" prop="minStock"><el-input-number v-model="form.minStock" :min="0" :max="2147483647" :precision="0" /></el-form-item>
        <el-form-item label="库存上限" prop="maxStock">
          <el-input-number v-model="form.maxStock" :min="0" :max="2147483647" :precision="0" placeholder="留空不限" />
          <span class="stock-note">留空表示不设上限</span>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" maxlength="500" show-word-limit/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button :disabled="saving" @click="editing=false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </wms-dialog>
  </div>
</template>
<script setup>
import {computed, nextTick, onMounted, ref} from 'vue'
import {ElMessage, ElMessageBox} from 'element-plus'
import {Download, Upload} from '@element-plus/icons-vue'
import BaseDataSidebar from '@/components/BaseDataSidebar.vue'
import WmsHeader from '@/components/WmsHeader.vue'
import {listGoodsCategories} from '@/api/goodsCategory'
import {goodsCategoryTree} from '@/utils/goodsCategoryTree'
import {selectInventoryListByGoodsId, selectLogListByGoodsId} from '@/api/inventory'
import {
  listGoods,
  selectGoodsById,
  insertGoods,
  updateGoods,
  deleteGoods,
  exportGoods,
  downloadGoodsTemplate,
  importGoods
} from '@/api/goods'

const rows = ref([]), selected = ref([]), total = ref(0), page = ref(1), size = ref(10)
const filters = ref({goodsCode: '', goodsName: '', categoryId: null, spec: '', status: ''})
let applied = {}, version = 0
const loading = ref(false), busy = ref(false), error = ref(''), editing = ref(false), saving = ref(false),
    form = ref({}), formRef = ref()
const exporting = ref(false)
const importVisible = ref(false), importing = ref(false), templateDownloading = ref(false)
const importFile = ref(null), importInput = ref(), importResult = ref(null), importError = ref('')
const rules = {
  goodsCode: [{required: true, whitespace: true, message: '请输入商品编码', trigger: 'blur'}],
  goodsName: [{required: true, whitespace: true, message: '请输入商品名称', trigger: 'blur'}],
  categoryId: [{required: true, message: '请选择商品分类', trigger: 'change'}],
  minStock: [{required: true, type: 'number', message: '请输入非负整数库存下限', trigger: 'change'}],
  maxStock: [{validator: (_, value, done) => value != null && value < form.value.minStock ? done(new Error('库存上限不能小于下限')) : done(), trigger: 'change'}]
}

async function load() {
  const current = ++version;
  loading.value = true;
  error.value = '';
  selected.value = []
  try {
    const data = await listGoods({...applied, pageNum: page.value, pageSize: size.value});
    if (current !== version) return
    rows.value = data.records;
    total.value = data.total
    if (page.value > 1 && !rows.value.length) {
      page.value = Math.max(1, Math.ceil(total.value / size.value));
      await load()
    }
  } catch (e) {
    if (current === version) {
      error.value = e.message;
      rows.value = [];
      total.value = 0
    }
  } finally {
    if (current === version) loading.value = false
  }
}

function search() {
  applied = Object.fromEntries(Object.entries(filters.value).filter(([, v]) => v !== '' && v != null));
  page.value = 1;
  load()
}

function reset() {
  filters.value = {goodsCode: '', goodsName: '', categoryId: null, spec: '', status: ''};
  search()
}

async function openEditor(row) {
  if (busy.value) return
  busy.value = true
  try {
    await loadCategories()
    if (categoryError.value) throw new Error(categoryError.value)
    form.value = row ? await selectGoodsById(row.goodsId) : {
      goodsCode: '',
      goodsName: '',
      categoryId: null,
      spec: '',
      unit: '',
      minStock: 0,
      maxStock: null,
      remark: '',
      status: 1
    };
    editing.value = true;
    await nextTick();
    formRef.value?.clearValidate()
  } catch (e) {
    ElMessage.error(e.message)
  } finally { busy.value = false }
}

function payload(value) {
  return Object.fromEntries(['goodsCode', 'goodsName', 'categoryId', 'spec', 'unit', 'minStock', 'maxStock', 'remark', 'status'].map(k => [k, k === 'maxStock' ? (value[k] ?? null) : value[k]]))
}

async function save() {
  if (saving.value || !await formRef.value.validate().catch(() => false)) return;
  saving.value = true
  try {
    await (form.value.goodsId ? updateGoods({
      ...payload(form.value),
      goodsId: form.value.goodsId
    }) : insertGoods(payload(form.value)));
    editing.value = false;
    ElMessage.success('保存成功');
    await load()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    saving.value = false
  }
}

async function remove(target) {
  if (busy.value) return
  const batch = Array.isArray(target)
  const targets = batch ? [...target] : [target]
  if (!targets.length) return
  busy.value = true
  try {
    const message = batch
      ? '确定删除选中的 ' + targets.length + ' 件商品？删除后无法恢复。'
      : '确定删除商品“' + target.goodsName + '”？删除后无法恢复。'
    await ElMessageBox.confirm(message, '系统提示', {
      type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消', closeOnClickModal: false
    })
    await deleteGoods(targets.map(row => row.goodsId))
    ElMessage.success('删除成功')
    await load()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e?.message || '删除失败，请稍后重试')
  } finally {
    busy.value = false
  }
}

async function toggle(row) {
  if (busy.value) return
  const targetStatus = row.status === 1 ? 0 : 1
  const action = targetStatus === 1 ? '启用' : '停用'
  busy.value = true
  try {
    await ElMessageBox.confirm(
      '商品【' + row.goodsCode + '】“' + row.goodsName + '”，是否确认' + action + '？',
      '系统提示',
      {type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消', closeOnClickModal: false}
    )
    const latest = await selectGoodsById(row.goodsId)
    // 使用用户确认的目标状态，避免其他人更新后反向切换。
    if (latest.status !== targetStatus) {
      await updateGoods({...payload(latest), goodsId: row.goodsId, status: targetStatus})
    }
    ElMessage.success('商品已' + action)
    await load()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e?.message || action + '失败，请稍后重试')
  } finally {
    busy.value = false
  }
}

function openImport() {
  importFile.value = null
  importResult.value = null
  importError.value = ''
  importVisible.value = true
  nextTick(() => { if (importInput.value) importInput.value.value = '' })
}

function chooseImportFile(event) {
  importFile.value = null
  importResult.value = null
  importError.value = ''
  const file = event.target.files?.[0]
  if (!file) return
  if (!/\.(xls|xlsx)$/i.test(file.name)) importError.value = '请选择 .xls 或 .xlsx 文件'
  else if (!file.size || file.size > 5 * 1024 * 1024) importError.value = '文件不能为空，且不能超过 5MB'
  else importFile.value = file
  if (!importFile.value) event.target.value = ''
}

async function handleDownloadTemplate() {
  if (templateDownloading.value) return
  templateDownloading.value = true
  let writable
  try {
    const handle = typeof window.showSaveFilePicker === 'function' ? await window.showSaveFilePicker({
      suggestedName: '商品导入模板.xlsx',
      types: [{description: 'Excel 工作簿', accept: {'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet': ['.xlsx']}}]
    }) : null
    const blob = await downloadGoodsTemplate()
    if (handle) {
      writable = await handle.createWritable()
      await writable.write(blob)
      await writable.close()
      writable = null
    } else {
      const url = URL.createObjectURL(blob)
      const link = document.createElement('a')
      try {
        link.href = url
        link.download = '商品导入模板.xlsx'
        document.body.appendChild(link)
        link.click()
      } finally {
        link.remove()
        setTimeout(() => URL.revokeObjectURL(url), 30000)
      }
    }
  } catch (e) {
    if (e?.name !== 'AbortError') ElMessage.error(e?.message || '模板下载失败')
  } finally {
    if (writable) await writable.abort().catch(() => {})
    templateDownloading.value = false
  }
}

async function submitImport() {
  if (importing.value || !importFile.value) return
  importing.value = true
  importError.value = ''
  importResult.value = null
  try {
    importResult.value = await importGoods(importFile.value)
    importFile.value = null
    if (importInput.value) importInput.value.value = ''
    if (importResult.value.success > 0) {
      page.value = 1
      await load()
    }
  } catch (e) {
    importError.value = e?.message || '导入失败，请稍后重试'
  } finally {
    importing.value = false
  }
}

async function handleExport() {
  if (exporting.value) return
  const exportFilters = {...applied}
  const canChooseLocation = typeof window.showSaveFilePicker === 'function'
  exporting.value = true
  let writable
  try {
    await ElMessageBox.confirm(
      '确认导出当前搜索条件下的全部商品？' +
      (canChooseLocation ? '下一步可选择保存位置和文件名。' : '保存位置由浏览器下载设置决定，可开启“下载前询问保存位置”。'),
      '导出商品',
      {type: 'info', confirmButtonText: canChooseLocation ? '选择保存位置' : '确认导出', cancelButtonText: '取消'}
    )
    // 先选择文件，再请求导出；取消保存对话框不会生成或下载文件。
    const fileHandle = canChooseLocation ? await window.showSaveFilePicker({
      suggestedName: '商品.xlsx',
      types: [{description: 'Excel 工作簿', accept: {
        'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet': ['.xlsx']
      }}],
      excludeAcceptAllOption: true
    }) : null
    const blob = await exportGoods(exportFilters)
    if (fileHandle) {
      writable = await fileHandle.createWritable()
      await writable.write(blob)
      await writable.close()
      writable = null
      ElMessage.success('导出成功，文件已保存')
    } else {
      const url = URL.createObjectURL(blob)
      const link = document.createElement('a')
      try {
        link.href = url
        link.download = '商品.xlsx'
        document.body.appendChild(link)
        link.click()
        ElMessage.success('已发起下载，请查看浏览器下载列表')
      } finally {
        link.remove()
        setTimeout(() => URL.revokeObjectURL(url), 30000)
      }
    }
  } catch (e) {
    if (e !== 'cancel' && e !== 'close' && e?.name !== 'AbortError') {
      ElMessage.error(e?.message || '导出失败，请稍后重试')
    }
  } finally {
    if (writable) await writable.abort().catch(() => {})
    exporting.value = false
  }
}

const categories = ref([]), categoriesLoading = ref(false), categoryError = ref('')
const categoryProps = {label: item => `${item.categoryName}（ID: ${item.categoryId}）`, value: 'categoryId', children: 'children'}
const categoryTree = computed(() => goodsCategoryTree(categories.value))
const categoryNames = computed(() => new Map(categories.value.map(item => [String(item.categoryId), item.categoryName])))
async function loadCategories() {
  categoriesLoading.value = true
  categoryError.value = ''
  try { categories.value = await listGoodsCategories() }
  catch (e) { categoryError.value = e.message }
  finally { categoriesLoading.value = false }
}
const detailVisible = ref(false), detail = ref({})
const inventoryVisible = ref(false), inventoryProduct = ref({}), inventoryRows = ref([])
const inventoryLoading = ref(false), inventoryError = ref('')
const inventoryLogs = ref([]), inventoryLogPage = ref(1), inventoryLogSize = ref(10), inventoryLogTotal = ref(0)
const inventoryLogLoading = ref(false), inventoryLogError = ref('')
const inventoryLogTypes = {1:'入库',2:'出库',3:'调整',4:'移库',5:'盘点'}
function formatTime(value) { return value?.replace('T', ' ') || '—' }
async function loadInventoryDistribution() {
  const goodsId = inventoryProduct.value.goodsId
  if (!goodsId) return
  inventoryLoading.value = true
  inventoryError.value = ''
  try {
    const data = await selectInventoryListByGoodsId(goodsId)
    if (inventoryProduct.value.goodsId === goodsId) inventoryRows.value = data || []
  } catch (e) {
    if (inventoryProduct.value.goodsId === goodsId) inventoryError.value = e.message
  } finally { inventoryLoading.value = false }
}
async function loadInventoryLogs() {
  const goodsId = inventoryProduct.value.goodsId
  if (!goodsId) return
  inventoryLogLoading.value = true
  inventoryLogError.value = ''
  try {
    const data = await selectLogListByGoodsId(goodsId, {pageNum: inventoryLogPage.value, pageSize: inventoryLogSize.value})
    if (inventoryProduct.value.goodsId === goodsId) {
      inventoryLogs.value = data.records || []
      inventoryLogTotal.value = data.total || 0
    }
  } catch (e) {
    if (inventoryProduct.value.goodsId === goodsId) inventoryLogError.value = e.message
  } finally { inventoryLogLoading.value = false }
}
function resetInventoryLogPage() { inventoryLogPage.value = 1; loadInventoryLogs() }
function openInventory(row) {
  inventoryProduct.value = row
  inventoryRows.value = []
  inventoryLogs.value = []
  inventoryLogTotal.value = 0
  inventoryLogPage.value = 1
  inventoryVisible.value = true
  loadInventoryDistribution()
  loadInventoryLogs()
}
async function showDetail(row) {
  if (busy.value) return
  busy.value = true
  try { detail.value = await selectGoodsById(row.goodsId); detailVisible.value = true }
  catch (e) { ElMessage.error(e.message) }
  finally { busy.value = false }
}
onMounted(() => { load(); loadCategories() })
</script>
<style scoped>
.goods-shell { min-height: 100vh; background: #f3f6fa; font: 16px/1.5 "Microsoft YaHei", sans-serif; --el-color-primary: #3289ee; --el-font-size-base: 16px; --el-component-size: 40px; }
.body { display: flex; min-height: calc(100vh - 88px); }
main { padding: 24px; min-width: 0; flex: 1; }
.el-breadcrumb { margin-bottom: 22px; font-size: 15px; }
.panel { padding: 24px; background: white; border: 1px solid #e6ecf3; border-radius: 12px; }
.panel-heading { display: flex; align-items: center; justify-content: space-between; margin-bottom: 24px; gap: 16px; }
h1 { font-size: 24px; margin: 0 0 6px; color: #1e293b; }
.panel-heading p { font-size: 16px; color: #64748b; margin: 0; }
.record-count { font-size: 16px; color: #64748b; white-space: nowrap; }
.record-count strong { color: #3289ee; font-size: 22px; margin: 0 4px; }
.filters { display: flex; flex-wrap: wrap; gap: 0 22px; padding: 20px 20px 0; background: #f7f9fc; border: 1px solid #edf1f6; border-radius: 8px; margin-bottom: 20px; }
.filters .el-form-item { margin-right: 0; margin-bottom: 20px; }
.filters .el-input { width: 210px; }
.actions { display: flex; align-items: center; flex-wrap: wrap; gap: 12px; margin-bottom: 20px; }
.actions .el-button + .el-button { margin-left: 0; }
.actions .el-button { height: 44px; min-width: 100px; padding: 0 18px; border-radius: 10px; font-weight: 600; }
:deep(.el-button), :deep(.el-form-item__label), :deep(.el-input__inner), :deep(.el-select__placeholder), :deep(.el-select__selected-item), :deep(.el-textarea__inner) { font-size: 16px; }
:deep(.el-table) { font-size: 18px; --el-table-header-bg-color: #f1f5fa; --el-table-header-text-color: #475569; --el-table-text-color: #334155; --el-table-border-color: #e8edf4; border: 1px solid #e8edf4; border-radius: 8px; }
:deep(.el-table th.el-table__cell) { height: 54px; font-weight: 600; }
:deep(.el-table td.el-table__cell) { height: 62px; padding: 12px 0; }
:deep(.el-table .cell) { line-height: 26px; padding-left: 16px; padding-right: 16px; }
:deep(.el-tag) { font-size: 16px; height: 28px; }
.el-pagination { margin-top: 24px; justify-content: flex-end; }
.el-alert { margin-bottom: 18px; }
.import-guide { display: flex; align-items: center; justify-content: space-between; gap: 12px; flex-wrap: wrap; margin-bottom: 16px; }
.import-file { margin: 20px 0; }
.import-file label { display: block; margin-bottom: 12px; }
.import-errors { max-height: 240px; overflow: auto; padding-left: 24px; color: #b45309; }
.stock-note { margin-left: 12px; color: #64748b; font-size: 16px; }
.inventory-dialog h3 { font-size: 18px; margin: 18px 0 12px; color: #334155; }
.inventory-dialog :deep(.el-table) { font-size: 18px; }
.stock-positive { color: #16a34a; font-weight: 700; }
.stock-negative { color: #dc2626; font-weight: 700; }
@media (max-width: 800px) { main { padding: 12px; } .panel { padding: 16px; } .filters { padding: 16px 16px 0; gap: 0 12px; } .el-pagination { overflow: auto; justify-content: flex-start; } .panel-heading { align-items: flex-start; } }
@media (max-width: 560px) { .body { display: block; } .filters .el-form-item { width: 100%; } .filters :deep(.el-form-item__content) { flex: 1; min-width: 0; } .filters .el-input { width: 100%; } }
</style>
