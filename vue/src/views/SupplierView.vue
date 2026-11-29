<template>
  <div class="supplier-shell">
    <header><strong>▣ 智能WMS仓储系统</strong>
      <nav>
        <el-button text @click="router.push('/index')">首页</el-button>
        <el-button type="primary">基础数据</el-button>
        <el-button text @click="router.push('/index')">系统管理</el-button>
      </nav>
      <span class="account">您好：{{ session.user?.username }}</span>
      <el-button text @click="signOut">退出登录</el-button>
    </header>
    <div class="body">
      <aside>
        <el-menu default-active="supplier">
          <el-menu-item @click="router.push('/customers')" index="customer"><MenuIcon name="User"/><span>客户管理</span></el-menu-item>
          <el-menu-item @click="router.push('/suppliers')" index="supplier"><MenuIcon name="OfficeBuilding"/><span>供应商管理</span></el-menu-item>
        </el-menu>
      </aside>
      <main>
        <el-breadcrumb separator="/">
          <el-breadcrumb-item>首页</el-breadcrumb-item>
          <el-breadcrumb-item>基础数据</el-breadcrumb-item>
          <el-breadcrumb-item>供应商管理</el-breadcrumb-item>
        </el-breadcrumb>
        <section class="panel">
          <div class="panel-heading">
            <div><h1>供应商管理</h1>
              <p>维护供应商资料与合作状态</p></div>
            <span class="record-count">共 <strong>{{ total }}</strong> 家供应商</span></div>
          <el-form inline class="filters" @submit.prevent="search">
            <el-form-item label="供应商编码">
              <el-input v-model="filters.supplierCode" clearable placeholder="请输入供应商编码"/>
            </el-form-item>
            <el-form-item label="供应商名称">
              <el-input v-model="filters.supplierName" clearable placeholder="请输入供应商名称"/>
            </el-form-item>
            <el-form-item label="联系人">
              <el-input v-model="filters.contact" clearable placeholder="请输入联系人"/>
            </el-form-item>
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
          <div class="actions">
            <el-button type="primary" plain @click="openEditor()">＋ 新增</el-button>
            <el-button :disabled="selected.length !== 1 || busy" @click="openEditor(selected[0])">修改</el-button>
            <el-button :disabled="selected.length === 0 || busy || loading" @click="remove(selected)">删除</el-button>
            <el-button class="export-button" type="primary" plain :icon="Download" :loading="exporting" :disabled="loading || busy"
                       title="导出当前搜索条件下的全部供应商" @click="handleExport">
              {{ exporting ? '正在导出' : '导出' }}
            </el-button>
            <el-button type="primary" plain :icon="Upload" :disabled="busy || importing" @click="openImport">导入</el-button>
          </div>
          <el-alert v-if="error" :title="error" type="error" show-icon :closable="false">
            <el-button text @click="load">重试</el-button>
          </el-alert>
          <el-table stripe v-loading="loading" :data="rows" row-key="supplierId" @selection-change="selected=$event"
                    empty-text="暂无供应商数据">
            <el-table-column type="selection" width="48"/>
            <el-table-column prop="supplierCode" label="供应商编码" width="130"/>
            <el-table-column prop="supplierName" label="供应商名称" min-width="210" show-overflow-tooltip/>
            <el-table-column prop="contact" label="联系人" width="110"/>
            <el-table-column prop="phone" label="联系电话" width="160"/>
            <el-table-column prop="address" label="地址" min-width="220" show-overflow-tooltip/>
            <el-table-column label="状态" width="90">
              <template #default="{row}">
                <el-tag round :type="row.status===1?'success':'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip/>
            <el-table-column label="创建时间" width="190">
              <template #default="{row}">{{ row.createTime?.replace('T', ' ') || '—' }}</template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{row}">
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
    <el-dialog v-model="importVisible" title="导入供应商" width="min(680px, 94vw)"
               :close-on-click-modal="false" :close-on-press-escape="!importing" :show-close="!importing">
      <div class="import-guide">
        <p>先下载模板，在“供应商”页填写数据，删除示例行后上传。</p>
        <el-button :icon="Download" :loading="templateDownloading" :disabled="importing" @click="handleDownloadTemplate">下载导入模板</el-button>
      </div>
      <el-alert title="编码、名称必填，编码不可重复。合法行将导入，错误行会列出原因；重新上传时只保留需要修正的失败行。"
                type="info" show-icon :closable="false" />
      <div class="import-file">
        <label for="supplier-import-file">选择 Excel 文件（.xls / .xlsx，最大 5MB）</label>
        <input id="supplier-import-file" ref="importInput" type="file" accept=".xls,.xlsx" :disabled="importing" @change="chooseImportFile" />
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
    </el-dialog>
    <el-dialog v-model="editing" :title="form.supplierId?'修改供应商':'新增供应商'" width="min(600px, 94vw)"
               :close-on-click-modal="false" :close-on-press-escape="!saving" :show-close="!saving">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" @submit.prevent="save">
        <el-form-item label="供应商编码" prop="supplierCode">
          <el-input v-model="form.supplierCode" maxlength="50"/>
        </el-form-item>
        <el-form-item label="供应商名称" prop="supplierName">
          <el-input v-model="form.supplierName" maxlength="100"/>
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="form.contact" maxlength="50"/>
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" maxlength="20"/>
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" maxlength="255"/>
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
    </el-dialog>
  </div>
</template>
<script setup>
import {nextTick, onMounted, ref} from 'vue'
import {useRouter} from 'vue-router'
import {ElMessage, ElMessageBox} from 'element-plus'
import {Download, Upload} from '@element-plus/icons-vue'
import MenuIcon from '@/components/MenuIcon.vue'
import {session, logout} from '@/api/auth'
import {
  listSuppliers,
  selectSupplierById,
  insertSupplier,
  updateSupplier,
  deleteSupplierById,
  deleteSuppliers,
  exportSuppliers,
  downloadSupplierTemplate,
  importSuppliers
} from '@/api/supplier'

const router = useRouter(), rows = ref([]), selected = ref([]), total = ref(0), page = ref(1), size = ref(10)
const filters = ref({supplierCode: '', supplierName: '', contact: '', status: ''})
let applied = {}, version = 0
const loading = ref(false), busy = ref(false), error = ref(''), editing = ref(false), saving = ref(false),
    form = ref({}), formRef = ref()
const exporting = ref(false)
const importVisible = ref(false), importing = ref(false), templateDownloading = ref(false)
const importFile = ref(null), importInput = ref(), importResult = ref(null), importError = ref('')
const rules = {
  supplierCode: [{required: true, whitespace: true, message: '请输入供应商编码', trigger: 'blur'}],
  supplierName: [{required: true, whitespace: true, message: '请输入供应商名称', trigger: 'blur'}]
}

async function load() {
  const current = ++version;
  loading.value = true;
  error.value = '';
  selected.value = []
  try {
    const data = await listSuppliers({...applied, pageNum: page.value, pageSize: size.value});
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
  applied = Object.fromEntries(Object.entries(filters.value).filter(([, v]) => v !== ''));
  page.value = 1;
  load()
}

function reset() {
  filters.value = {supplierCode: '', supplierName: '', contact: '', status: ''};
  search()
}

async function openEditor(row) {
  try {
    form.value = row ? await selectSupplierById(row.supplierId) : {
      supplierCode: '',
      supplierName: '',
      contact: '',
      phone: '',
      address: '',
      remark: '',
      status: 1
    };
    editing.value = true;
    await nextTick();
    formRef.value?.clearValidate()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

function payload(value) {
  return Object.fromEntries(['supplierCode', 'supplierName', 'contact', 'phone', 'address', 'remark', 'status'].map(k => [k, value[k]]))
}

async function save() {
  if (saving.value || !await formRef.value.validate().catch(() => false)) return;
  saving.value = true
  try {
    await (form.value.supplierId ? updateSupplier({
      ...payload(form.value),
      supplierId: form.value.supplierId
    }) : insertSupplier(payload(form.value)));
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
      ? '确定删除选中的 ' + targets.length + ' 家供应商？删除后无法恢复。'
      : '确定删除供应商“' + target.supplierName + '”？删除后无法恢复。'
    await ElMessageBox.confirm(message, '系统提示', {
      type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消', closeOnClickModal: false
    })
    if (batch) {
      await deleteSuppliers(targets.map(row => row.supplierId))
    } else {
      await deleteSupplierById(target.supplierId)
    }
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
      '供应商【' + row.supplierCode + '】“' + row.supplierName + '”，是否确认' + action + '？',
      '系统提示',
      {type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消', closeOnClickModal: false}
    )
    const latest = await selectSupplierById(row.supplierId)
    // 使用用户确认的目标状态，避免其他人更新后反向切换。
    if (latest.status !== targetStatus) {
      await updateSupplier({...payload(latest), supplierId: row.supplierId, status: targetStatus})
    }
    ElMessage.success('供应商已' + action)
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
      suggestedName: '供应商导入模板.xlsx',
      types: [{description: 'Excel 工作簿', accept: {'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet': ['.xlsx']}}]
    }) : null
    const blob = await downloadSupplierTemplate()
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
        link.download = '供应商导入模板.xlsx'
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
    importResult.value = await importSuppliers(importFile.value)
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
      '确认导出当前搜索条件下的全部供应商？' +
      (canChooseLocation ? '下一步可选择保存位置和文件名。' : '保存位置由浏览器下载设置决定，可开启“下载前询问保存位置”。'),
      '导出供应商',
      {type: 'info', confirmButtonText: canChooseLocation ? '选择保存位置' : '确认导出', cancelButtonText: '取消'}
    )
    // 先选择文件，再请求导出；取消保存对话框不会生成或下载文件。
    const fileHandle = canChooseLocation ? await window.showSaveFilePicker({
      suggestedName: '供应商.xlsx',
      types: [{description: 'Excel 工作簿', accept: {
        'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet': ['.xlsx']
      }}],
      excludeAcceptAllOption: true
    }) : null
    const blob = await exportSuppliers(exportFilters)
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
        link.download = '供应商.xlsx'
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

function signOut() {
  logout();
  router.replace('/login')
}

onMounted(load)
</script>
<style scoped>
aside :deep(.menu-svg-icon){font-size:24px;margin-right:12px}

.import-guide{display:flex;align-items:center;justify-content:space-between;gap:16px;margin-bottom:20px}
.import-guide p,.import-file p,.import-result p{font-size:15px;line-height:1.7;color:#64748b}
.import-file{border:1px dashed #b6c9de;border-radius:10px;background:#f7faff;padding:20px;margin:20px 0}
.import-file label{display:block;font-size:16px;margin-bottom:14px;color:#334155}
.import-file input{max-width:100%;font-size:16px}
.import-file input::file-selector-button{padding:8px 16px;border:1px solid #b6c9de;border-radius:6px;background:white;color:#3289ee;cursor:pointer;margin-right:12px}
.import-errors{max-height:240px;overflow:auto;padding:12px 16px 12px 34px;border:1px solid #f1d5ba;border-radius:8px;background:#fffaf5;color:#a44921;font-size:15px;line-height:1.9;overflow-wrap:anywhere}
@media(max-width:560px){.import-guide{display:block}}

.supplier-shell {
  min-height: 100vh;
  background: #f3f6fa;
  color: #334155;
  font: 16px/1.5 "Microsoft YaHei", sans-serif;
  --el-color-primary: #3289ee;
  --el-font-size-base: 16px;
  --el-font-size-small: 14px;
  --el-component-size: 40px;
  --el-text-color-regular: #475569;
  --supplier-row-height: clamp(58px, calc((100dvh - 420px) / 10), 88px);
}

header {
  height: 88px;
  display: flex;
  align-items: center;
  gap: 30px;
  padding: 0 28px;
  background: white;
  border-bottom: 1px solid #e2e8f0
}

header strong {
  color: #258bd2;
  font-size: 26px;
  white-space: nowrap;
  letter-spacing: .02em
}

nav {
  display: flex;
  align-items: center;
  gap: 18px
}

header nav .el-button {
  height: 52px;
  min-width: 108px;
  padding: 0 26px;
  font-size: 20px;
  font-weight: 600;
  border-radius: 8px
}

header nav .el-button + .el-button {
  margin-left: 0
}

.account {
  margin-left: auto;
  font-size: 16px
}

.body {
  display: flex;
  min-height: calc(100vh - 89px)
}

aside {
  width: 240px;
  flex-shrink: 0;
  background: white;
  border-right: 1px solid #e2e8f0;
  padding-top: 18px
}

.el-menu {
  border: 0
}

.el-menu-item {
  font-size: 20px;
  height: 68px;
  line-height: 68px;
  margin: 0 12px;
  padding: 0 22px;
  border-radius: 8px
}

.el-menu-item.is-active {
  background: #edf6ff;
  font-weight: 600
}

main {
  padding: 24px;
  min-width: 0;
  flex: 1
}

.el-breadcrumb {
  margin-bottom: 22px;
  font-size: 15px
}

.panel {
  padding: 24px;
  background: white;
  border: 1px solid #e6ecf3;
  border-radius: 12px;
  box-shadow: 0 3px 14px #203b5a04
}

.panel-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
  gap: 16px
}

h1 {
  font-size: 24px;
  line-height: 1.4;
  margin: 0 0 6px;
  color: #1e293b;
  font-weight: 600
}

.panel-heading p {
  font-size: 14px;
  color: #64748b;
  margin: 0
}

.record-count {
  font-size: 15px;
  color: #64748b;
  white-space: nowrap
}

.record-count strong {
  color: #3289ee;
  font-size: 22px;
  margin: 0 4px
}

.filters {
  display: flex;
  flex-wrap: wrap;
  gap: 0 22px;
  padding: 20px 20px 0;
  background: #f7f9fc;
  border: 1px solid #edf1f6;
  border-radius: 8px;
  margin-bottom: 20px
}

.filters .el-form-item {
  margin-right: 0;
  margin-bottom: 20px
}

.filters .el-input {
  width: 210px
}

.actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 20px
}

.actions .el-button + .el-button {
  margin-left: 0
}

.actions .el-button {
  height: 44px;
  min-width: 100px;
  padding: 0 18px;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
}

.actions .export-button {
  border: 1px solid #78b1ca;
  background: #fff;
  color: #4797bb;
  box-shadow: 0 0 0 1px #78b1ca18;
}
.actions .export-button:not(:disabled):hover,
.actions .export-button:not(:disabled):focus-visible {
  color: #267da6;
  border-color: #4797bb;
  background: #f0f8fc;
}
.actions .export-button.is-disabled {
  color: #9db9c6;
  border-color: #d1e1e8;
  background: #fafcfd;
  box-shadow: none;
}

:deep(.el-form-item__label) {
  font-size: 16px;
  color: #475569
}

:deep(.el-input__inner), :deep(.el-select__placeholder), :deep(.el-textarea__inner) {
  font-size: 16px
}

:deep(.el-button) {
  font-size: 16px
}

:deep(.el-table) {
  font-size: 16px;
  --el-table-header-bg-color: #f1f5fa;
  --el-table-header-text-color: #475569;
  --el-table-text-color: #334155;
  --el-table-border-color: #e8edf4;
  --el-table-row-hover-bg-color: #edf6ff;
  border: 1px solid #e8edf4;
  border-radius: 8px
}

:deep(.el-table th.el-table__cell) {
  height: 54px;
  font-weight: 600
}

:deep(.el-table td.el-table__cell) {
  height: var(--supplier-row-height);
  box-sizing: border-box;
  padding: 12px 0
}

:deep(.el-table .cell) {
  line-height: 26px;
  padding-left: 16px;
  padding-right: 16px
}

:deep(.el-table .el-button + .el-button) {
  margin-left: 12px
}

:deep(.el-tag) {
  font-size: 14px;
  height: 28px;
  padding: 0 10px
}

.el-pagination {
  margin-top: 24px;
  justify-content: flex-end;
  --el-pagination-font-size: 15px;
  --el-pagination-button-height: 36px;
  --el-pagination-button-width: 36px
}

.el-alert {
  margin-bottom: 18px
}

@media (min-width: 1900px) {
  .filters .el-input {
    width: 240px
  }

  .panel {
    padding: 28px
  }

  header {
    height: 96px
  }

  header strong {
    font-size: 28px
  }

  header nav .el-button {
    height: 56px;
    font-size: 21px;
    min-width: 120px
  }

  .body {
    min-height: calc(100vh - 97px)
  }

  aside {
    width: 260px
  }

  .el-menu-item {
    font-size: 21px;
    height: 72px;
    line-height: 72px
  }
}

@media (max-width: 1100px) {
  header {
    gap: 14px;
    padding: 0 18px
  }

  header strong {
    font-size: 20px
  }

  header nav .el-button {
    padding: 0 18px;
    min-width: 92px;
    font-size: 18px
  }

  aside {
    width: 210px
  }

  main {
    padding: 18px
  }

  .panel {
    padding: 18px
  }

  .filters {
    gap: 0 16px
  }

  .filters .el-input {
    width: 180px
  }
}

@media (max-width: 800px) {
  header {
    gap: 10px;
    padding: 14px;
    height: auto;
    flex-wrap: wrap
  }

  header strong {
    font-size: 19px
  }

  .account {
    margin-left: 0
  }

  aside {
    width: 184px
  }

  .el-menu-item {
    font-size: 18px;
    margin: 0 8px;
    padding: 0 16px
  }

  main {
    padding: 12px
  }

  .panel {
    padding: 16px
  }

  .panel-heading {
    margin-bottom: 18px
  }

  h1 {
    font-size: 22px
  }

  .filters {
    padding: 16px 16px 0
  }

  .filters .el-form-item {
    margin-bottom: 16px
  }

  .el-pagination {
    overflow: auto;
    justify-content: flex-start
  }
}

@media (max-width: 560px) {
  .body {
    display: block
  }

  aside {
    width: auto;
    padding: 0;
    border-right: 0;
    border-bottom: 1px solid #e2e8f0
  }

  .el-menu-item {
    height: 56px;
    line-height: 56px
  }

  header nav {
    gap: 8px;
    flex-wrap: wrap
  }

  header nav .el-button {
    height: 46px;
    min-width: 84px;
    padding: 0 14px
  }

  .panel-heading {
    align-items: flex-start
  }

  .record-count {
    font-size: 14px
  }

  .panel-heading p {
    font-size: 13px
  }

  .filters .el-input {
    width: 100%
  }

  .filters .el-form-item {
    width: 100%
  }

  .filters :deep(.el-form-item__content) {
    flex: 1;
    min-width: 0
  }
}
</style>
