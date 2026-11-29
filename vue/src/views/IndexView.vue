<template>
 <div class="workspace">
  <aside><div class="brand">WMS <small>权限工作台</small></div>
   <el-menu router :default-active="route.path" background-color="#183e37" text-color="#dce9df" active-text-color="#e3eea8">
    <el-menu-item index="/index">工作台</el-menu-item>
    <MenuBranch v-for="node in navigation" :key="node.menuId" :node="node" />
   </el-menu>
   <div class="aside-note">按角色授权 · 按用户呈现</div>
  </aside>
  <section class="main">
   <header><span>智慧仓储 / {{ title }}</span><div>{{ session.user?.username }} <el-tag v-if="session.user?.admin" size="small">超级管理员</el-tag> <el-button text @click="signOut">退出登录</el-button></div></header>
   <main>
    <div class="heading"><div><p class="eyebrow">ACCESS MANAGEMENT</p><h1>{{ title }}</h1><p>{{ descriptions[kind] || '你的账号可访问以下工作空间。菜单授权由管理员统一维护。' }}</p></div><el-button v-if="kind && can(kind + ':manage')" type="primary" @click="openEditor()">新增{{ labels[kind] }}</el-button></div>
    <el-alert v-if="error" :title="error" type="error" show-icon :closable="false"><el-button text @click="refresh">重新加载</el-button></el-alert>
    <template v-if="!kind">
     <div class="cards"><div><strong>{{ session.user?.menus.length || 0 }}</strong><span>可访问菜单</span></div><div><strong>{{ session.user?.admin ? '管理员' : '已授权用户' }}</strong><span>当前身份</span></div></div>
     <el-empty v-if="!session.user?.menus.length" description="暂无可访问菜单，请联系管理员授权" />
     <div class="links"><button v-for="menu in session.user?.menus || []" :key="menu.menuId" @click="router.push(menu.path)"><strong>{{ menu.menuName }}</strong><span>{{ menu.path }} →</span></button></div>
    </template>
    <template v-else-if="can(kind + ':manage')">
     <section class="table-card" v-loading="loading"><div class="toolbar"><el-input v-model="search" placeholder="搜索名称或编码" clearable style="max-width:300px" /><el-button @click="refresh">刷新</el-button></div>
      <el-table :data="visibleRows" row-key="id" empty-text="暂无数据，点击右上角新增" stripe>
       <el-table-column prop="id" label="ID" width="80" />
       <el-table-column :prop="nameKey" label="名称" min-width="160" />
       <el-table-column v-if="kind === 'roles'" prop="roleCode" label="角色编码" min-width="130" />
       <el-table-column v-if="kind === 'menus'" prop="path" label="访问路径" min-width="130" />
       <el-table-column v-if="kind === 'menus'" label="上级菜单" min-width="110"><template #default="{row}">{{ menuName(row.parentId) }}</template></el-table-column>
       <el-table-column v-if="kind === 'menus'" prop="permission" label="权限标识" min-width="150" />
       <el-table-column label="状态" width="90"><template #default="{row}"><el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag></template></el-table-column>
       <el-table-column label="操作" width="170" fixed="right"><template #default="{row}"><el-button link type="primary" @click="openEditor(row)">编辑 / 授权</el-button><el-button link type="danger" @click="remove(row)">删除</el-button></template></el-table-column>
      </el-table><el-pagination v-model:current-page="page" :page-size="10" :total="filtered.length" layout="total, prev, pager, next" />
     </section>
    </template>
    <el-empty v-else description="当前账号没有此管理权限" />
   </main>
  </section>
  <el-dialog v-model="editing" :title="(form.id ? '编辑' : '新增') + labels[kind]" width="min(580px, 94vw)" :close-on-click-modal="false">
   <el-form label-position="top" @submit.prevent="save">
    <template v-if="kind === 'users'">
     <el-form-item label="用户名（必填，最多64字）"><el-input v-model="form.username" maxlength="64" /></el-form-item>
     <el-form-item :label="form.id ? '新密码（留空保留原密码）' : '初始密码（至少8位，最多72字节）'"><el-input v-model="form.password" type="password" show-password autocomplete="new-password" /></el-form-item>
     <el-form-item label="分配角色"><el-select v-model="form.roleIds" multiple placeholder="选择角色，权限取所有启用角色的并集" style="width:100%"><el-option v-for="r in roles" :key="r.roleId" :label="r.roleName + (r.status ? '' : '（停用）')" :value="r.roleId" :disabled="r.roleCode === 'admin' && !session.user?.admin" /></el-select></el-form-item>
    </template>
    <template v-if="kind === 'roles'">
     <el-form-item label="角色名称（必填）"><el-input v-model="form.roleName" maxlength="64" /></el-form-item>
     <el-form-item label="角色编码（字母开头，允许字母、数字、下划线）"><el-input v-model="form.roleCode" maxlength="64" /></el-form-item>
     <el-form-item label="授权菜单（包含上级菜单，停用菜单不生效）"><el-tree ref="grantTree" :data="menuTree" node-key="menuId" :props="{label:'menuName'}" show-checkbox check-strictly default-expand-all :default-checked-keys="form.menuIds" /></el-form-item>
    </template>
    <template v-if="kind === 'menus'">
     <el-form-item label="菜单名称（必填）"><el-input v-model="form.menuName" maxlength="64" /></el-form-item>
     <el-form-item label="上级菜单"><el-select v-model="form.parentId" style="width:100%"><el-option label="顶级菜单" :value="0" /><el-option v-for="m in menus" :key="m.menuId" :label="m.menuName" :value="m.menuId" :disabled="m.menuId === form.id" /></el-select></el-form-item>
     <el-form-item label="访问路径（以 / 开头且唯一）"><el-input v-model="form.path" placeholder="/inventory" maxlength="200" /></el-form-item>
     <el-form-item label="权限标识（业务菜单可留空）"><el-input v-model="form.permission" placeholder="users:manage / roles:manage / menus:manage" maxlength="100" /></el-form-item>
     <el-form-item label="排序（越小越靠前）"><el-input-number v-model="form.sortOrder" :min="0" /></el-form-item>
    </template>
    <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="停用" /></el-form-item>
   </el-form>
   <template #footer><el-button @click="editing=false">取消</el-button><el-button type="primary" :loading="saving" @click="save">保存</el-button></template>
  </el-dialog>
 </div>
</template>
<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api, session, can, loadMe, logout, loginSessionKey } from '@/api/auth'
import MenuBranch from '@/components/MenuBranch.vue'
const route = useRoute(), router = useRouter()
const rows = ref([]), roles = ref([]), menus = ref([]), search = ref(''), page = ref(1)
const loading = ref(false), saving = ref(false), error = ref(''), editing = ref(false), form = ref({}), grantTree = ref()
const labels = { users:'用户', roles:'角色', menus:'菜单' }
const descriptions = { users:'维护账号、启停状态，并为每位用户分配角色。', roles:'将菜单授权给角色，多角色用户拥有合并后的菜单权限。', menus:'维护导航层级、访问路径和管理权限标识。' }
const kind = computed(() => ({'/users':'users','/roles':'roles','/menus':'menus'})[route.path] || '')
const title = computed(() => kind.value ? labels[kind.value] + '管理' : session.user?.menus.find(m => m.path === route.path)?.menuName || '工作台')
const nameKey = computed(() => ({ users:'userName',roles:'roleName',menus:'menuName' })[kind.value])
function tree(list) { const map = new Map(list.map(m => [m.menuId,{...m,children:[]}])) ; const roots=[]; map.forEach(m => map.has(m.parentId) ? map.get(m.parentId).children.push(m) : roots.push(m)); return roots }
const navigation = computed(() => tree(session.user?.menus || [])), menuTree = computed(() => tree(menus.value))
const filtered = computed(() => rows.value.filter(r => [r[nameKey.value],r.roleCode,r.path].some(v => String(v || '').toLowerCase().includes(search.value.toLowerCase()))))
const visibleRows = computed(() => filtered.value.slice((page.value-1)*10,page.value*10))
watch(search, () => page.value=1)
function menuName(id) { return id === 0 ? '顶级' : menus.value.find(m => m.menuId === id)?.menuName || id }
async function handleError(e) { error.value=e.message; if (!sessionStorage.getItem(loginSessionKey)) await router.replace('/login') }
let requestVersion=0
async function refresh() {
 const version=++requestVersion; loading.value=true; error.value=''; rows.value=[]; page.value=1
 try {
  await loadMe()
  if (!kind.value || !can(kind.value+':manage')) return
  const current=kind.value
  const result=await api('/'+current)
  if(version!==requestVersion) return
  rows.value=result.data.map(r=>({...r,id:r.userId || r.roleId || r.menuId}))
  if(current==='users') roles.value=(await api('/roles')).data
  if(current==='roles' || current==='menus') menus.value=(await api('/menus')).data
 } catch(e) { await handleError(e) } finally { if(version===requestVersion) loading.value=false }
}
watch(() => route.path, () => { editing.value=false; search.value=''; refresh() }, {immediate:true})
async function openEditor(row) {
 try {
  const type=kind.value
  const value = row ? {...row} : {status:1,parentId:0,sortOrder:0,username:'',password:'',roleName:'',roleCode:'',menuName:'',path:'',permission:'',roleIds:[],menuIds:[]}
  if (type==='users') { value.username=row?.userName || ''; value.password='';value.roleIds=row ? (await api('/users/'+row.id+'/roles')).data : [] }
  if (type==='roles') value.menuIds=row ? (await api('/roles/'+row.id+'/menus')).data : []
  form.value=value; editing.value=true; await nextTick();grantTree.value?.setCheckedKeys(value.menuIds || [])
 } catch(e) {ElMessage.error(e.message)}
}
async function save() {
 if(saving.value) return
 const type=kind.value, value={...form.value}
 if(type==='roles') value.menuIds=grantTree.value?.getCheckedKeys() || []
 const name=type==='users' ? value.username : type==='roles' ? value.roleName : value.menuName
 if(!name?.trim()) return ElMessage.warning('请填写名称')
 if(type==='users' && (!value.id || value.password) && (value.password?.length<8 || new TextEncoder().encode(value.password || '').length>72)) return ElMessage.warning('密码至少8位，最多72字节')
 saving.value=true
 try {await api('/'+type+(value.id ? '/'+value.id : ''),{method:value.id?'PUT':'POST',body:JSON.stringify(value)});editing.value=false;ElMessage.success('保存成功');await refresh()} catch(e) {ElMessage.error(e.message)} finally {saving.value=false}
}
async function remove(row) {
 try {await ElMessageBox.confirm('删除后关联授权也将移除，确定删除？','删除'+labels[kind.value],{type:'warning'});await api('/'+kind.value+'/'+row.id,{method:'DELETE'});ElMessage.success('已删除');await refresh()} catch(e) {if(e instanceof Error) ElMessage.error(e.message)}
}
function signOut() {logout();router.replace('/login')}
</script>
<style scoped>
.workspace{min-height:100vh;display:flex;background:#f1f4f0;color:#203b34;font-family:Inter,"Microsoft YaHei",sans-serif}aside{width:232px;background:#183e37;color:#e5eedf;position:fixed;inset:0 auto 0 0;display:flex;flex-direction:column}.brand{padding:30px 22px;font-size:25px;font-weight:800;letter-spacing:.08em}.brand small{display:block;font-size:12px;font-weight:400;margin-top:8px;color:#afc9b8}.el-menu{border:none}.aside-note{margin-top:auto;padding:25px;font-size:12px;color:#abc4b4}.main{margin-left:232px;flex:1;min-width:0}header{height:74px;background:white;border-bottom:1px solid #e0e7e0;display:flex;align-items:center;justify-content:space-between;padding:0 32px;font-size:14px}header>div{display:flex;align-items:center;gap:12px}main{padding:36px;max-width:1500px;margin:auto}.heading{display:flex;justify-content:space-between;align-items:center;margin-bottom:28px}.eyebrow{font-size:11px;letter-spacing:.15em;color:#6e8a72}h1{font-size:30px;margin:10px 0}.heading p:last-child{color:#728078;font-size:14px}.table-card{background:white;padding:22px;border:1px solid #e0e7df;border-radius:14px}.toolbar{display:flex;justify-content:space-between;gap:16px;margin-bottom:20px}.el-pagination{margin-top:22px}.cards{display:flex;gap:20px;margin-bottom:24px}.cards>div{background:white;border-radius:12px;padding:25px 32px;min-width:190px;border:1px solid #e0e7df}.cards strong{display:block;font-size:28px;margin-bottom:10px}.cards span{font-size:13px;color:#748078}.links{display:grid;grid-template-columns:repeat(auto-fill,minmax(230px,1fr));gap:20px}.links button{text-align:left;border:1px solid #dbe5da;background:white;border-radius:12px;padding:28px;cursor:pointer;color:#204b3c}.links button:hover{border-color:#176958}.links strong,.links span{display:block}.links span{margin-top:14px;color:#748078;font-size:13px}.workspace{--el-color-primary:#176958}.el-alert{margin-bottom:20px}@media(max-width:760px){aside{width:160px}.main{margin-left:160px}main{padding:18px}header{padding:0 16px}.heading{align-items:flex-start;gap:12px}.cards{flex-direction:column}.brand{font-size:21px;padding:24px 14px}header>span{display:none}}
@media(max-width:600px){.workspace{display:block}aside{position:static;width:auto}.brand{padding:16px 20px;font-size:22px}.brand small{display:inline;margin-left:14px}.aside-note{display:none}.el-menu{display:flex;overflow-x:auto}.main{margin-left:0}header{height:60px}.heading{display:block}.heading>.el-button{margin-top:12px}.heading h1{font-size:26px}.heading p:last-child{line-height:1.7}.table-card{padding:14px}.cards>div{min-width:0}.toolbar{gap:8px}}
</style>
