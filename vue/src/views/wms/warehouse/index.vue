<template>
  <div class="warehouse-shell">
    <WmsHeader />
    <div class="layout"><BaseDataSidebar /><main>
      <el-breadcrumb separator="/"><el-breadcrumb-item>首页</el-breadcrumb-item><el-breadcrumb-item>基础数据</el-breadcrumb-item><el-breadcrumb-item>仓库管理</el-breadcrumb-item></el-breadcrumb>
      <div class="workspace">
        <section class="panel tree-panel">
          <div class="heading"><b>仓库结构</b><span>仓库 / 库区 / 库位</span></div>
          <el-input v-model="treeSearch" clearable placeholder="输入名称或编码过滤" />
          <el-alert v-if="treeError" :title="treeError" type="error"><el-button text @click="loadTree">重试</el-button></el-alert>
          <el-tree ref="treeRef" :data="treeNodes" node-key="key" :props="{label:'label',children:'children'}" :filter-node-method="filterNode" default-expand-all highlight-current v-loading="treeLoading" @node-click="selectNode">
            <template #default="{ data }">
              <span class="tree-node-content">
                <span class="tree-node-label" :title="data.label">{{ data.label }}</span>
                <span v-if="data.countLabel" class="tree-node-count">{{ data.countLabel }}</span>
                <el-button link type="primary" class="tree-stock-button" :aria-label="`查看${data.label}的库存`" :title="`查看${data.label}的库存`" @click.stop="openInventory(data)">
                  <el-icon><Box /></el-icon>
                </el-button>
              </span>
            </template>
          </el-tree>
        </section>
        <div class="content">
          <section class="panel">
            <div class="heading"><b>仓库管理</b><el-form inline @submit.prevent="search"><el-form-item label="仓库编码"><el-input v-model="filters.warehouseCode" clearable /></el-form-item><el-form-item label="仓库名称"><el-input v-model="filters.warehouseName" clearable /></el-form-item><el-button type="primary" native-type="submit">搜索</el-button><el-button @click="reset">重置</el-button></el-form></div>
            <div class="actions"><el-button type="primary" plain @click="openEditor('warehouse')">新增仓库</el-button><el-button :disabled="warehouseSelected.length !== 1" @click="openEditor('warehouse',warehouseSelected[0])">修改</el-button><el-button :disabled="!warehouseSelected.length" @click="remove('warehouse',warehouseSelected)">删除</el-button></div>
            <el-alert v-if="warehouseError" :title="warehouseError" type="error"><el-button text @click="loadWarehouses">重试</el-button></el-alert>
            <el-table v-loading="warehouseLoading" :data="warehouses" border @selection-change="warehouseSelected=$event" empty-text="暂无仓库"><el-table-column type="selection" width="48"/><el-table-column prop="warehouseCode" label="仓库编码" width="150"/><el-table-column prop="warehouseName" label="仓库名称" min-width="160"/><el-table-column prop="address" label="地址" min-width="220" show-overflow-tooltip/><el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip/><el-table-column label="创建时间" width="240"><template #default="{row}"><span class="datetime">{{ date(row.createTime) }}</span></template></el-table-column><el-table-column label="操作" width="140" fixed="right"><template #default="{row}"><el-button link type="primary" @click="openEditor('warehouse',row)">修改</el-button><el-button link type="danger" @click="remove('warehouse',[row])">删除</el-button></template></el-table-column></el-table>
            <el-pagination v-model:current-page="warehousePageNum" v-model:page-size="warehousePageSize" :page-sizes="[10,20,50,100]" :total="warehouseTotal" layout="total, sizes, prev, pager, next" @size-change="loadWarehouses" @current-change="loadWarehouses" />
          </section>
          <section class="panel">
            <div class="heading"><b>库区管理 <small v-if="selectedWarehouse">· {{ selectedWarehouse.warehouseName }}</small></b><el-button type="primary" plain :disabled="!selectedWarehouse" @click="openEditor('area')">新增库区</el-button></div>
            <div class="actions"><el-button :disabled="areaSelected.length !== 1" @click="openEditor('area',areaSelected[0])">修改</el-button><el-button :disabled="!areaSelected.length" @click="remove('area',areaSelected)">删除</el-button></div>
            <el-table v-loading="areaLoading" :data="areas" border @selection-change="areaSelected=$event" empty-text="选择左侧仓库查看库区"><el-table-column type="selection" width="48"/><el-table-column prop="areaCode" label="库区编码" width="140"/><el-table-column prop="areaName" label="库区名称" min-width="160"/><el-table-column label="类型" width="140"><template #default="{row}">{{ areaTypes[row.areaType] }}</template></el-table-column><el-table-column prop="remark" label="备注" min-width="160"/><el-table-column label="操作" width="140"><template #default="{row}"><el-button link type="primary" @click="openEditor('area',row)">修改</el-button><el-button link type="danger" @click="remove('area',[row])">删除</el-button></template></el-table-column></el-table>
            <el-pagination v-model:current-page="areaPageNum" v-model:page-size="areaPageSize" :total="areaTotal" layout="total, prev, pager, next" @current-change="loadAreas" />
          </section>
          <section class="panel">
            <div class="heading"><b>库位管理 <small v-if="selectedArea">· {{ selectedArea.areaName }}</small></b><el-button type="primary" plain :disabled="!selectedArea" @click="openEditor('location')">新增库位</el-button></div>
            <div class="actions"><el-button :disabled="locationSelected.length !== 1" @click="openEditor('location',locationSelected[0])">修改</el-button><el-button :disabled="!locationSelected.length" @click="remove('location',locationSelected)">删除</el-button></div>
            <el-table v-loading="locationLoading" :data="locations" border @selection-change="locationSelected=$event" empty-text="选择左侧库区查看库位"><el-table-column type="selection" width="48"/><el-table-column prop="locationCode" label="库位编码" min-width="160"/><el-table-column label="类型" width="140"><template #default="{row}">{{ locationTypes[row.locationType] }}</template></el-table-column><el-table-column prop="remark" label="备注" min-width="220"/><el-table-column label="操作" width="140"><template #default="{row}"><el-button link type="primary" @click="openEditor('location',row)">修改</el-button><el-button link type="danger" @click="remove('location',[row])">删除</el-button></template></el-table-column></el-table>
            <el-pagination v-model:current-page="locationPageNum" v-model:page-size="locationPageSize" :total="locationTotal" layout="total, prev, pager, next" @current-change="loadLocations" />
          </section>
        </div>
      </div>
    </main></div>
    <wms-dialog v-model="editing" :title="`${form[idKeys[kind]] ? '修改' : '新增'}${labels[kind]}`" width="min(600px,94vw)" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" @submit.prevent="save">
        <template v-if="kind === 'warehouse'"><el-form-item label="仓库编码" prop="warehouseCode"><el-input v-model="form.warehouseCode" maxlength="50"/></el-form-item><el-form-item label="仓库名称" prop="warehouseName"><el-input v-model="form.warehouseName" maxlength="100"/></el-form-item><el-form-item label="地址"><el-input v-model="form.address" maxlength="255"/></el-form-item></template>
        <template v-if="kind === 'area'"><el-form-item label="所属仓库" prop="warehouseId"><el-select v-model="form.warehouseId" style="width:100%"><el-option v-for="w in tree" :key="w.warehouseId" :label="w.warehouseName" :value="w.warehouseId"/></el-select></el-form-item><el-form-item label="库区编码" prop="areaCode"><el-input v-model="form.areaCode" maxlength="50"/></el-form-item><el-form-item label="库区名称" prop="areaName"><el-input v-model="form.areaName" maxlength="100"/></el-form-item><el-form-item label="库区类型" prop="areaType"><el-select v-model="form.areaType" style="width:100%"><el-option v-for="(name,id) in areaTypes" :key="id" :label="name" :value="Number(id)"/></el-select></el-form-item></template>
        <template v-if="kind === 'location'"><el-form-item label="所属库区" prop="areaId"><el-select v-model="form.areaId" filterable style="width:100%"><el-option v-for="a in allAreas" :key="a.areaId" :label="`${warehouseName(a.warehouseId)} / ${a.areaName}`" :value="a.areaId"/></el-select></el-form-item><el-form-item label="库位编码" prop="locationCode"><el-input v-model="form.locationCode" maxlength="50"/></el-form-item><el-form-item label="库位类型" prop="locationType"><el-select v-model="form.locationType" style="width:100%"><el-option v-for="(name,id) in locationTypes" :key="id" :label="name" :value="Number(id)"/></el-select></el-form-item></template>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" maxlength="500" show-word-limit/></el-form-item>
      </el-form><template #footer><el-button @click="editing=false">取消</el-button><el-button type="primary" :loading="saving" @click="save">保存</el-button></template>
    </wms-dialog>
    <wms-dialog v-model="inventoryVisible" class="warehouse-stock-dialog" :title="`${inventoryTitle} · 货物库存`" width="min(1120px,96vw)">
      <el-form inline class="stock-filters" @submit.prevent="searchInventory">
        <el-form-item label="商品"><el-input v-model="inventoryKeyword" clearable placeholder="编码 / 名称" /></el-form-item>
        <el-form-item><el-button type="primary" native-type="submit">搜索</el-button><el-button @click="resetInventory">重置</el-button></el-form-item>
      </el-form>
      <el-alert v-if="inventoryError" :title="inventoryError" type="error" :closable="false" show-icon><el-button text @click="loadInventory">重试</el-button></el-alert>
      <el-table v-loading="inventoryLoading" :data="inventoryRows" row-key="inventoryId" border max-height="50vh" empty-text="该范围暂无在库货物">
        <el-table-column prop="goodsCode" label="商品编码" min-width="140" />
        <el-table-column prop="goodsName" label="商品名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="warehouseName" label="仓库" min-width="130" />
        <el-table-column prop="locationCode" label="库位编码" min-width="140" />
        <el-table-column prop="batchNo" label="批次号" min-width="150"><template #default="{ row }">{{ row.batchNo || '—' }}</template></el-table-column>
        <el-table-column prop="qty" label="在库数量" width="115" align="right" />
        <el-table-column prop="frozenQty" label="冻结数量" width="115" align="right" />
        <el-table-column prop="availableQty" label="可用数量" width="115" align="right" />
      </el-table>
      <el-pagination v-model:current-page="inventoryPageNum" v-model:page-size="inventoryPageSize" :page-sizes="[10,20,50,100]" :total="inventoryTotal" layout="total, sizes, prev, pager, next" @size-change="searchInventory" @current-change="loadInventory" />
    </wms-dialog>
  </div>
</template>
<script setup>
import {computed, nextTick, onMounted, ref, watch} from 'vue'
import {ElMessage, ElMessageBox} from 'element-plus'
import {Box} from '@element-plus/icons-vue'
import WmsHeader from '@/components/WmsHeader.vue'
import BaseDataSidebar from '@/components/BaseDataSidebar.vue'
import * as api from '@/api/warehouse'
import {selectInventoryList} from '@/api/inventory'
import {warehouseInventoryScope} from '@/utils/warehouseInventoryScope'
const areaTypes = {1:'存储区',2:'拣货区',3:'暂存区',4:'不合格品区',5:'退货区'}
const locationTypes = {1:'存储',2:'拣货',3:'暂存',4:'不合格'}
const labels = {warehouse:'仓库',area:'库区',location:'库位'}, idKeys = {warehouse:'warehouseId',area:'areaId',location:'locationId'}
const tree=ref([]),treeRef=ref(),treeSearch=ref(''),treeLoading=ref(false),treeError=ref('')
const selectedWarehouse=ref(null),selectedArea=ref(null)
const warehouses=ref([]),areas=ref([]),locations=ref([]),allAreas=computed(()=>tree.value.flatMap(w=>w.children||[]))
const warehouseSelected=ref([]),areaSelected=ref([]),locationSelected=ref([])
const warehouseLoading=ref(false),areaLoading=ref(false),locationLoading=ref(false),warehouseError=ref('')
const warehousePageNum=ref(1),areaPageNum=ref(1),locationPageNum=ref(1)
const warehousePageSize=ref(10),areaPageSize=ref(10),locationPageSize=ref(10)
const warehouseTotal=ref(0),areaTotal=ref(0),locationTotal=ref(0)
const filters=ref({warehouseCode:'',warehouseName:''}),applied=ref({})
const editing=ref(false),saving=ref(false),kind=ref('warehouse'),form=ref({}),formRef=ref()
const inventoryVisible=ref(false),inventoryTitle=ref(''),inventoryFilter=ref({}),inventoryKeyword=ref(''),inventoryAppliedKeyword=ref('')
const inventoryRows=ref([]),inventoryTotal=ref(0),inventoryPageNum=ref(1),inventoryPageSize=ref(10)
const inventoryLoading=ref(false),inventoryError=ref('')
let inventoryRequestVersion=0
const rules={warehouseCode:[{required:true,whitespace:true,message:'请输入仓库编码'}],warehouseName:[{required:true,whitespace:true,message:'请输入仓库名称'}],warehouseId:[{required:true,message:'请选择仓库'}],areaCode:[{required:true,whitespace:true,message:'请输入库区编码'}],areaName:[{required:true,whitespace:true,message:'请输入库区名称'}],areaType:[{required:true,message:'请选择类型'}],areaId:[{required:true,message:'请选择库区'}],locationCode:[{required:true,whitespace:true,message:'请输入库位编码'}],locationType:[{required:true,message:'请选择类型'}]}
const treeNodes=computed(()=>tree.value.map(w=>({key:`w-${w.warehouseId}`,label:w.warehouseName,kind:'warehouse',record:w,countLabel:`${(w.children||[]).length}区`,children:(w.children||[]).map(a=>({key:`a-${a.areaId}`,label:a.areaName,kind:'area',record:a,countLabel:`${(a.children||[]).length}位`,children:(a.children||[]).map(l=>({key:`l-${l.locationId}`,label:l.locationCode,kind:'location',record:l}))}))})))
watch(treeSearch,value=>treeRef.value?.filter(value))
function filterNode(value,data){return !value || data.label.toLowerCase().includes(value.toLowerCase())}
function date(value){return value?.replace('T',' ')||'—'}
function warehouseName(id){return tree.value.find(w=>w.warehouseId===id)?.warehouseName||id}
async function loadTree(){treeLoading.value=true;treeError.value='';try{tree.value=await api.warehouseTree()}catch(e){treeError.value=e.message}finally{treeLoading.value=false}}
async function loadWarehouses(){warehouseLoading.value=true;warehouseError.value='';try{const r=await api.warehousePage({...applied.value,pageNum:warehousePageNum.value,pageSize:warehousePageSize.value});warehouses.value=r.records;warehouseTotal.value=r.total}catch(e){warehouseError.value=e.message}finally{warehouseLoading.value=false}}
async function loadAreas(){if(!selectedWarehouse.value){areas.value=[];areaTotal.value=0;return}areaLoading.value=true;try{const r=await api.areaPage({warehouseId:selectedWarehouse.value.warehouseId,pageNum:areaPageNum.value,pageSize:areaPageSize.value});areas.value=r.records;areaTotal.value=r.total}catch(e){ElMessage.error(e.message)}finally{areaLoading.value=false}}
async function loadLocations(){if(!selectedArea.value){locations.value=[];locationTotal.value=0;return}locationLoading.value=true;try{const r=await api.locationPage({areaId:selectedArea.value.areaId,pageNum:locationPageNum.value,pageSize:locationPageSize.value});locations.value=r.records;locationTotal.value=r.total}catch(e){ElMessage.error(e.message)}finally{locationLoading.value=false}}
function selectNode(node){if(node.kind==='warehouse'){selectedWarehouse.value=node.record;selectedArea.value=null;areaPageNum.value=1;loadAreas();loadLocations()}else if(node.kind==='area'){selectedArea.value=node.record;selectedWarehouse.value=tree.value.find(w=>w.warehouseId===node.record.warehouseId)||null;areaPageNum.value=1;locationPageNum.value=1;loadAreas();loadLocations()}else{selectedArea.value=allAreas.value.find(a=>a.areaId===node.record.areaId)||null;selectedWarehouse.value=tree.value.find(w=>w.warehouseId===selectedArea.value?.warehouseId)||null;loadAreas();loadLocations()}}
function openInventory(node){inventoryFilter.value=warehouseInventoryScope(node.kind,node.record);inventoryTitle.value=node.label;inventoryKeyword.value='';inventoryAppliedKeyword.value='';inventoryPageNum.value=1;inventoryRows.value=[];inventoryTotal.value=0;inventoryVisible.value=true;loadInventory()}
async function loadInventory(){const version=++inventoryRequestVersion;inventoryLoading.value=true;inventoryError.value='';try{const result=await selectInventoryList({...inventoryFilter.value,goodsKeyword:inventoryAppliedKeyword.value,pageNum:inventoryPageNum.value,pageSize:inventoryPageSize.value});if(version!==inventoryRequestVersion)return;inventoryRows.value=result.records||[];inventoryTotal.value=result.total||0;if(inventoryPageNum.value>1&&!inventoryRows.value.length){inventoryPageNum.value=Math.max(1,Math.ceil(inventoryTotal.value/inventoryPageSize.value));await loadInventory()}}catch(e){if(version===inventoryRequestVersion)inventoryError.value=e.message}finally{if(version===inventoryRequestVersion)inventoryLoading.value=false}}
function searchInventory(){inventoryAppliedKeyword.value=inventoryKeyword.value.trim();inventoryPageNum.value=1;loadInventory()}
function resetInventory(){inventoryKeyword.value='';searchInventory()}
function search(){applied.value=Object.fromEntries(Object.entries(filters.value).filter(([,v])=>v));warehousePageNum.value=1;loadWarehouses()}
function reset(){filters.value={warehouseCode:'',warehouseName:''};search()}
async function openEditor(type,row){kind.value=type;try{const key=idKeys[type],detail=row?await api[`${type}Detail`](row[key]):null;form.value=detail?{...detail}:{remark:'',...(type==='area'?{warehouseId:selectedWarehouse.value?.warehouseId,areaType:1}:{}),...(type==='location'?{areaId:selectedArea.value?.areaId,locationType:1}:{})};editing.value=true;await nextTick();formRef.value?.clearValidate()}catch(e){ElMessage.error(e.message)}}
async function save(){if(saving.value||!await formRef.value.validate().catch(()=>false))return;saving.value=true;try{const type=kind.value,key=idKeys[type],data=Object.fromEntries((type==='warehouse'?['warehouseCode','warehouseName','address','remark']:type==='area'?['warehouseId','areaCode','areaName','areaType','remark']:['areaId','locationCode','locationType','remark']).map(k=>[k,form.value[k]]));await (form.value[key]?api[`${type}Update`](form.value[key],data):api[`${type}Create`](data));editing.value=false;ElMessage.success('保存成功');await refresh()}catch(e){ElMessage.error(e.message)}finally{saving.value=false}}
async function remove(type,rows){try{await ElMessageBox.confirm(`确定删除选中的 ${rows.length} 条${labels[type]}？`,'删除确认',{type:'warning'});const ids=rows.map(r=>r[idKeys[type]]);await api[`${type}Delete`](ids);ElMessage.success('删除成功');await refresh()}catch(e){if(e instanceof Error)ElMessage.error(e.message)}}
async function refresh(){await Promise.all([loadTree(),loadWarehouses()]);if(selectedWarehouse.value)selectedWarehouse.value=tree.value.find(w=>w.warehouseId===selectedWarehouse.value.warehouseId)||null;if(selectedArea.value)selectedArea.value=allAreas.value.find(a=>a.areaId===selectedArea.value.areaId)||null;await loadAreas();await loadLocations()}
onMounted(refresh)
</script>
<style scoped>
.warehouse-shell{min-height:100vh;background:#f3f6fa;font:16px/1.5 "Microsoft YaHei",sans-serif;--el-color-primary:#3289ee}.layout{display:flex;min-height:calc(100vh - 88px)}main{flex:1;min-width:0;padding:24px}.el-breadcrumb{margin-bottom:16px}.workspace{display:grid;grid-template-columns:240px minmax(0,1fr);gap:16px}.content{min-width:0;display:grid;gap:16px}.panel{background:white;border:1px solid #e7edf3;border-radius:8px;padding:16px;min-width:0}.tree-panel{align-self:start}.heading{display:flex;justify-content:space-between;align-items:center;gap:12px;margin-bottom:14px;flex-wrap:wrap}.heading b{font-size:18px}.heading span,.heading small{font-size:14px;color:#94a3b8}.heading .el-form{margin-left:auto}.actions{display:flex;gap:8px;margin-bottom:12px}.actions .el-button+.el-button{margin-left:0}.datetime{white-space:nowrap}.el-pagination{margin-top:14px;justify-content:flex-end}:deep(.el-table){font-size:18px;--el-table-header-bg-color:#f7f9fa}:deep(.el-button),:deep(.el-input__inner),:deep(.el-form-item__label){font-size:16px}:deep(.el-tree-node__content){min-height:36px}@media(max-width:1000px){.workspace{grid-template-columns:1fr}.tree-panel{max-height:300px;overflow:auto}}@media(max-width:640px){.layout{display:block}main{padding:12px}.panel{padding:12px}}
.tree-node-content{display:flex;align-items:center;width:100%;min-width:0;gap:3px}
.tree-node-label{flex:1;min-width:0;overflow:hidden;text-overflow:ellipsis;white-space:nowrap}
.tree-node-count{flex:none;color:#94a3b8;font-size:12px}
.tree-stock-button{flex:none;width:24px;padding:0;margin-left:0;font-size:17px}
.tree-stock-button:focus-visible{outline:2px solid #3289ee;outline-offset:1px}
</style>
<style>
.warehouse-stock-dialog .stock-filters{display:flex;flex-wrap:wrap;gap:0 12px}
.warehouse-stock-dialog .stock-filters .el-input{width:220px}
.warehouse-stock-dialog .el-table{font-size:18px;--el-table-header-bg-color:#f7f9fa}
.warehouse-stock-dialog .el-button,.warehouse-stock-dialog .el-form-item__label,.warehouse-stock-dialog .el-input__inner{font-size:16px}
.warehouse-stock-dialog .el-pagination{justify-content:flex-end;margin-top:16px}
.warehouse-stock-dialog .el-alert{margin-bottom:12px}
@media(max-width:640px){.warehouse-stock-dialog .el-pagination{justify-content:flex-start;overflow:auto}}
</style>
