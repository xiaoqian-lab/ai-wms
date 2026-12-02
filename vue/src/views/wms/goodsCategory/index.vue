<template>
  <div class="category-shell">
    <WmsHeader />
  <div class="category-layout">
    <BaseDataSidebar />
    <main class="category-page">
    <div class="page-top">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/index' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item>基础数据</el-breadcrumb-item>
        <el-breadcrumb-item>商品分类</el-breadcrumb-item>
      </el-breadcrumb>
    </div>
    <section class="category-panel">
      <el-form inline class="filters" @submit.prevent="search">
        <el-form-item label="分类名称">
          <el-input v-model="keyword" clearable placeholder="请输入分类名称" :disabled="loading" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" native-type="submit" :disabled="loading">搜索</el-button>
          <el-button :icon="Refresh" :disabled="loading" @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button class="add-button" type="primary" plain :icon="Plus" :disabled="busy || loading || !!error" @click="openEditor()">新增</el-button>
      <el-alert v-if="error" :title="error" type="error" show-icon :closable="false">
        <el-button text :disabled="loading" @click="load">重试</el-button>
      </el-alert>
      <el-table :key="appliedKeyword" v-loading="loading" :data="treeRows" row-key="categoryId"
                default-expand-all :indent="24" :tree-props="{ children: 'children' }" empty-text="暂无商品分类" border>
        <el-table-column prop="categoryName" label="分类名称" min-width="220" show-overflow-tooltip />
        <el-table-column prop="sort" label="排序" width="100" align="center" />
        <el-table-column label="备注" min-width="240" show-overflow-tooltip>
          <template #default="{ row }">{{ row.remark || '—' }}</template>
        </el-table-column>
        <el-table-column label="创建时间" width="240" align="center">
          <template #default="{ row }"><span style="white-space: nowrap">{{ row.createTime?.replace('T', ' ') || '—' }}</span></template>
        </el-table-column>
        <el-table-column label="操作" width="240" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="success" :disabled="busy || loading || !!error" @click="openEditor(null, row.categoryId)">新增子分类</el-button>
            <el-button link type="primary" :disabled="busy || loading || !!error" @click="openEditor(row)">修改</el-button>
            <el-button link type="danger" :disabled="busy || loading || !!error" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <wms-dialog v-model="editing" :title="form.categoryId ? '修改商品分类' : '新增商品分类'"
               width="min(560px, 94vw)" :close-on-click-modal="false" :close-on-press-escape="!saving" :show-close="!saving">
      <el-form ref="editor" :model="form" :rules="rules" label-width="100px" :disabled="saving" @submit.prevent="save">
        <el-form-item label="上级分类" prop="parentId">
          <el-tree-select v-model="form.parentId" :data="parentOptions" node-key="categoryId"
                          :props="{ label: 'categoryName', value: 'categoryId', children: 'children' }"
                          check-strictly default-expand-all filterable style="width:100%" />
        </el-form-item>
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" placeholder="请输入分类名称" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="显示排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" :max="2147483647" :precision="0" controls-position="right" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="请输入备注" />
        </el-form-item>
        <el-alert v-if="saveError" :title="saveError" type="error" show-icon :closable="false" />
      </el-form>
      <template #footer>
        <el-button :disabled="saving" @click="editing = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </wms-dialog>
    </main>
  </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { listGoodsCategories, selectGoodsCategoryById, insertGoodsCategory, updateGoodsCategory, deleteGoodsCategoryById } from '@/api/goodsCategory'
import { goodsCategoryTree, categoryParentOptions } from '@/utils/goodsCategoryTree'
import BaseDataSidebar from '@/components/BaseDataSidebar.vue'
import WmsHeader from '@/components/WmsHeader.vue'

const rows = ref([])
const loading = ref(false)
const busy = ref(false)
const saving = ref(false)
const error = ref('')
const saveError = ref('')
const keyword = ref('')
const appliedKeyword = ref('')
const editing = ref(false)
const editor = ref()
const form = ref({ parentId: 0, categoryName: '', sort: 0, remark: '' })
const treeRows = computed(() => goodsCategoryTree(rows.value, appliedKeyword.value))
const parentOptions = computed(() => categoryParentOptions(rows.value, form.value.categoryId))
const rules = {
  parentId: [{ required: true, message: '请选择上级分类', trigger: 'change' }],
  categoryName: [{ required: true, whitespace: true, message: '请输入分类名称', trigger: 'blur' }],
  sort: [{ required: true, type: 'number', message: '请输入显示排序', trigger: 'change' }],
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    // 获取完整列表，保证搜索和上级分类选择都保留完整层次。
    rows.value = await listGoodsCategories()
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
function search() { appliedKeyword.value = keyword.value.trim() }
function reset() { keyword.value = ''; appliedKeyword.value = ''; load() }

async function openEditor(row, parentId = 0) {
  if (busy.value) return
  busy.value = true
  try {
    const detail = row ? await selectGoodsCategoryById(row.categoryId) : null
    form.value = detail ? {
      categoryId: detail.categoryId, parentId: detail.parentId ?? 0,
      categoryName: detail.categoryName, sort: detail.sort ?? 0, remark: detail.remark ?? '',
    } : { parentId, categoryName: '', sort: 0, remark: '' }
    saveError.value = ''
    editing.value = true
    await nextTick()
    editor.value?.clearValidate()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    busy.value = false
  }
}

async function save() {
  if (saving.value || !await editor.value.validate().catch(() => false)) return
  saving.value = true
  saveError.value = ''
  try {
    const data = { ...form.value, parentId: form.value.parentId ?? 0, categoryName: form.value.categoryName.trim(), remark: form.value.remark.trim() }
    await (data.categoryId ? updateGoodsCategory(data) : insertGoodsCategory(data))
    editing.value = false
    ElMessage.success('保存成功')
    await load()
  } catch (e) {
    saveError.value = e.message
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  // 使用完整列表检查，避免搜索隐藏子分类后误判为叶节点。
  if (rows.value.some(item => String(item.parentId) === String(row.categoryId))) {
    ElMessage.warning('存在子分类，请先删除子分类')
    return
  }
  if (busy.value) return
  busy.value = true
  try {
    await ElMessageBox.confirm(`确定删除分类“${row.categoryName}”吗？`, '删除确认', {
      type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消',
    })
    await deleteGoodsCategoryById(row.categoryId)
    ElMessage.success('删除成功')
    await load()
  } catch (e) {
    if (e instanceof Error) ElMessage.error(e.message)
  } finally {
    busy.value = false
  }
}
onMounted(load)
</script>

<style scoped>
.category-shell { min-height: 100vh; background: #f3f6fa; font: 16px/1.5 "Microsoft YaHei", sans-serif; --el-color-primary: #3289ee; --el-font-size-base: 16px; --el-component-size: 40px; }
.category-layout { display: flex; min-height: calc(100vh - 88px); }
.category-page { flex: 1; min-width: 0; padding: 24px; box-sizing: border-box; color: #475569; }
.page-top { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px; }
.category-panel { padding: 24px; background: #fff; border: 1px solid #e8edf2; border-radius: 8px; }
.filters .el-input { width: 220px; }
.add-button { margin-bottom: 16px; }
.el-alert { margin-bottom: 16px; }
.category-page :deep(.el-breadcrumb) { font-size: 15px; }
.category-page :deep(.el-table) { font-size: 18px; --el-table-header-bg-color: #f1f5fa; --el-table-header-text-color: #475569; --el-table-text-color: #334155; border-radius: 8px; }
.category-page :deep(.el-table__cell) { height: 62px; }
.category-page :deep(.el-table .cell) { line-height: 28px; }
.category-page :deep(.el-button), .category-page :deep(.el-form-item__label), .category-page :deep(.el-input__inner), .category-page :deep(.el-textarea__inner), .category-page :deep(.el-select__placeholder), .category-page :deep(.el-select__selected-item) { font-size: 16px; }
@media (max-width: 640px) {
  .category-page { padding: 12px; }
  .category-panel { padding: 16px; }
  .filters .el-input { width: 180px; }
}
</style>
