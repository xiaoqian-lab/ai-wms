<template>
 <div class="menu-management">
  <el-breadcrumb separator="/"><el-breadcrumb-item>首页</el-breadcrumb-item><el-breadcrumb-item>系统管理</el-breadcrumb-item><el-breadcrumb-item>菜单管理</el-breadcrumb-item></el-breadcrumb>
  <section class="menu-panel" v-loading="loading">
   <el-form inline @submit.prevent="search=keyword">
    <el-form-item label="菜单名称"><el-input v-model="keyword" clearable placeholder="请输入菜单名称" style="width:240px" /></el-form-item>
    <el-form-item><el-button type="primary" :icon="Search" native-type="submit">搜索</el-button><el-button :icon="Refresh" @click="reset">重置</el-button></el-form-item>
   </el-form>
   <el-button class="add-menu" type="primary" plain :icon="Plus" @click="openEditor()">新增</el-button>
   <el-alert v-if="error" :title="error" type="error" show-icon :closable="false"><el-button text @click="load">重试</el-button></el-alert>
   <el-table :key="search" :data="treeRows" row-key="menuId" default-expand-all :indent="24" :tree-props="{children:'children'}" empty-text="暂无匹配菜单">
    <el-table-column prop="menuName" label="菜单名称" min-width="260" />
    <el-table-column label="图标" width="110" align="center"><template #default="{row}"><MenuIcon :name="row.icon" class="row-icon" /></template></el-table-column>
    <el-table-column prop="sortOrder" label="排序" width="110" align="center" />
    <el-table-column prop="component" label="组件路径" min-width="260"><template #default="{row}">{{ row.component || '—' }}</template></el-table-column>
    <el-table-column label="操作" width="160" align="center" fixed="right"><template #default="{row}"><el-button link type="primary" @click="openEditor(row)">修改</el-button><el-button link type="danger" :disabled="saving" @click="remove(row)">删除</el-button></template></el-table-column>
   </el-table>
  </section>
  <wms-dialog v-model="editing" :title="form.menuId?'修改菜单':'新增菜单'" width="min(760px,94vw)" :close-on-click-modal="false" :show-close="!saving" :close-on-press-escape="!saving">
   <el-form ref="editor" :model="form" :rules="rules" label-width="90px" class="menu-editor" @submit.prevent="save">
    <el-form-item label="上级菜单" prop="parentId"><el-tree-select v-model="form.parentId" :data="parentTree" node-key="menuId" :props="{label:'menuName',value:'menuId',children:'children'}" check-strictly default-expand-all style="width:100%" :disabled="protectedMenu" /></el-form-item>
    <el-form-item label="菜单类型" prop="menuType"><el-radio-group v-model="form.menuType" :disabled="protectedMenu || hasChildren" @change="form.component=''"><el-radio value="D">目录</el-radio><el-radio value="M">菜单</el-radio></el-radio-group></el-form-item>
    <el-form-item label="菜单图标"><el-popover trigger="click" width="320"><template #reference><el-button class="icon-picker"><MenuIcon :name="form.icon"/><span>{{ form.icon || '点击选择图标' }}</span></el-button></template><el-input v-model="iconSearch" placeholder="搜索图标名称" clearable/><div class="icon-grid"><el-button v-for="icon in filteredIcons" :key="icon.name" :title="icon.label" :aria-label="icon.label" @click="form.icon=icon.name"><MenuIcon :name="icon.name"/></el-button></div><el-button text @click="form.icon=''">清除图标</el-button></el-popover></el-form-item>
    <el-form-item label="显示排序" prop="sortOrder"><el-input-number v-model="form.sortOrder" :min="0" :max="2147483647" controls-position="right" style="width:100%" /></el-form-item>
    <el-form-item label="菜单名称" prop="menuName"><el-input v-model="form.menuName" placeholder="请输入菜单名称" maxlength="64" /></el-form-item>
    <el-form-item label="路由地址" prop="path"><el-input v-model="form.path" placeholder="例如 /suppliers" maxlength="200" :disabled="protectedMenu" /></el-form-item>
    <el-form-item v-if="form.menuType==='M'" label="组件路径" prop="component"><el-input v-model="form.component" placeholder="例如 wms/supplier/index" maxlength="200" /></el-form-item>
    <el-form-item v-if="form.menuType==='M'" label="权限标识"><el-input v-model="form.permission" placeholder="可留空" maxlength="100" :disabled="protectedMenu" /></el-form-item>
    <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="停用" :disabled="protectedMenu" /></el-form-item>
   </el-form>
   <template #footer><el-button type="primary" :loading="saving" @click="save">保存</el-button><el-button :disabled="saving" @click="editing=false">取消</el-button></template>
  </wms-dialog>
 </div>
</template>
<script setup>
import {computed,nextTick,onMounted,ref} from 'vue'
import {ElMessage,ElMessageBox} from 'element-plus'
import {Search,Refresh,Plus} from '@element-plus/icons-vue'
import {api,loadMe} from '@/api/auth'
import {menuTree,excludedParentIds} from '@/utils/menuTree'
import MenuIcon from './MenuIcon.vue'
import {menuIcons} from '@/utils/menuIcons'
const rows=ref([]),keyword=ref(''),search=ref(''),loading=ref(false),error=ref(''),editing=ref(false),saving=ref(false),form=ref({}),editor=ref(),iconSearch=ref('')
const filteredIcons=computed(()=>menuIcons.filter(icon=>`${icon.name} ${icon.label}`.toLowerCase().includes(iconSearch.value.toLowerCase())))
const treeRows=computed(()=>menuTree(rows.value,search.value))
const protectedMenu=computed(()=>['/users','/roles','/menus'].includes(form.value.path) && !!form.value.menuId)
const hasChildren=computed(()=>rows.value.some(row=>row.parentId===form.value.menuId))
const parentTree=computed(()=>{
 const excluded=excludedParentIds(rows.value,form.value.menuId)
 return [{menuId:0,menuName:'主层级',children:menuTree(rows.value.filter(row=>row.menuType==='D'&&!excluded.has(row.menuId)))}]
})
const rules={menuName:[{required:true,whitespace:true,message:'请输入菜单名称',trigger:'blur'}],path:[{required:true,message:'请输入路由地址',trigger:'blur'},{pattern:/^\/(?!\/)[a-zA-Z0-9/_-]+$/,message:'以 / 开头，只能包含字母、数字、下划线和斜杠或短横线',trigger:'blur'}],sortOrder:[{required:true,message:'请输入排序',trigger:'change'}],component:[{pattern:/^([a-zA-Z0-9_-]+\/)*[a-zA-Z0-9_-]+$/,message:'填写不带开头斜杠的组件路径',trigger:'blur'}]}
async function load(){loading.value=true;error.value='';try{rows.value=(await api('/menus')).data}catch(e){error.value=e.message}finally{loading.value=false}}
function reset(){keyword.value='';search.value=''}
async function openEditor(row){iconSearch.value='';form.value=row?{...row}:{parentId:0,menuType:'D',icon:'',sortOrder:0,menuName:'',path:'',component:'',permission:'',status:1};editing.value=true;await nextTick();editor.value?.clearValidate()}
async function save(){if(saving.value||!await editor.value.validate().catch(()=>false))return;saving.value=true;try{const data={...form.value,menuName:form.value.menuName.trim(),component:form.value.menuType==='D'?'':form.value.component};delete data.children;await api('/menus'+(data.menuId?'/'+data.menuId:''),{method:data.menuId?'PUT':'POST',body:JSON.stringify(data)});editing.value=false;ElMessage.success('保存成功');await load();await loadMe()}catch(e){ElMessage.error(e.message)}finally{saving.value=false}}
async function remove(row){if(saving.value)return;try{await ElMessageBox.confirm('确定删除菜单“'+row.menuName+'”？关联的菜单授权也将移除。','系统提示',{type:'warning',confirmButtonText:'确定',cancelButtonText:'取消'});saving.value=true;await api('/menus/'+row.menuId,{method:'DELETE'});ElMessage.success('删除成功');await load();await loadMe()}catch(e){if(e instanceof Error)ElMessage.error(e.message)}finally{saving.value=false}}
onMounted(load)
</script>
<style scoped>
.menu-management{--el-color-primary:#409eff;color:#475569}.el-breadcrumb{font-size:15px;margin-bottom:22px}.menu-panel{padding:24px;background:white;border:1px solid #e5eaf1;border-radius:10px}.add-menu{margin-bottom:20px;min-width:100px;height:44px}.el-alert{margin-bottom:16px}.row-icon{font-size:24px}.menu-editor{display:grid;grid-template-columns:1fr 1fr;gap:0 22px;margin-top:12px}.icon-picker{width:100%;justify-content:flex-start;gap:10px;overflow:hidden}.icon-picker span{overflow:hidden;text-overflow:ellipsis}.icon-grid{display:grid;grid-template-columns:repeat(6,1fr);gap:8px;margin-top:12px}.icon-grid .el-button{padding:8px;margin:0;font-size:22px}.menu-management :deep(.el-table){font-size:18px;--el-table-header-bg-color:#f7f9fa;--el-table-header-text-color:#64748b}.menu-management :deep(.el-table__cell){height:62px}.menu-management :deep(.el-button),.menu-management :deep(.el-form-item__label){font-size:16px}@media(max-width:700px){.menu-editor{grid-template-columns:1fr}.menu-panel{padding:16px}}
</style>
