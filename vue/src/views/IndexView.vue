<template>
  <div class="workspace">
    <aside>
      <div class="brand">WMS <small>权限工作台</small></div>
      <el-menu router :default-active="route.path" background-color="#183e37" text-color="#dce9df"
               active-text-color="#e3eea8">
        <el-menu-item v-if="session.user?.admin || session.user?.menus.some(m => m.path === '/index')" index="/index"><MenuIcon name="HomeFilled"/><span>首页</span></el-menu-item>
        <el-sub-menu v-if="baseNodes.length"
                     index="base-data">
          <template #title><MenuIcon name="Collection"/><span>基础数据</span></template>
          <MenuBranch v-for="node in baseNodes" :key="node.menuId" :node="node" />
        </el-sub-menu>
        <MenuBranch v-for="node in navigation" :key="node.menuId" :node="node"/>
      </el-menu>
      <div class="aside-note">按角色授权 · 按用户呈现</div>
    </aside>
    <section class="main">
      <header><span>智慧仓储 / {{ title }}</span>
        <div>{{ session.user?.username }}
          <el-tag v-if="session.user?.admin" size="small">超级管理员</el-tag>
          <el-button text @click="signOut">退出登录</el-button>
        </div>
      </header>
      <main>
        <div v-if="kind !== 'menus'" class="heading">
          <div><p class="eyebrow">ACCESS MANAGEMENT</p>
            <h1>{{ title }}</h1>
            <p>{{ descriptions[kind] || '你的账号可访问以下工作空间。菜单授权由管理员统一维护。' }}</p></div>
          <el-button v-if="kind && can(kind + ':manage')" type="primary" @click="openEditor()">新增{{
              labels[kind]
            }}
          </el-button>
        </div>
        <el-alert v-if="error" :title="error" type="error" show-icon :closable="false">
          <el-button text @click="refresh">重新加载</el-button>
        </el-alert>
        <template v-if="!kind">
          <div class="cards">
            <div><strong>{{ session.user?.menus.length || 0 }}</strong><span>可访问菜单</span></div>
            <div><strong>{{ session.user?.admin ? '管理员' : '已授权用户' }}</strong><span>当前身份</span></div>
          </div>
          <el-empty v-if="!session.user?.menus.length" description="暂无可访问菜单，请联系管理员授权"/>
          <div class="links">
            <button v-for="menu in session.user?.menus || []" :key="menu.menuId" @click="router.push(menu.path)">
              <strong>{{ menu.menuName }}</strong><span>{{ menu.path }} →</span></button>
          </div>
        </template>
        <template v-else-if="can(kind + ':manage')">
          <MenuManagement v-if="kind === 'menus'" />
          <section v-else class="table-card" v-loading="loading">
            <div class="toolbar">
              <el-input v-model="search" placeholder="搜索名称或编码" clearable style="max-width:380px"/>
              <el-button @click="refresh">刷新</el-button>
            </div>
            <el-table :data="visibleRows" row-key="id" empty-text="暂无数据，点击右上角新增" stripe>
              <el-table-column prop="id" label="ID" width="80"/>
              <el-table-column :prop="nameKey" label="名称" min-width="160"/>
              <el-table-column v-if="kind === 'roles'" prop="roleCode" label="角色编码" min-width="130"/>
              <el-table-column v-if="kind === 'menus'" prop="path" label="访问路径" min-width="130"/>
              <el-table-column v-if="kind === 'menus'" label="上级菜单" min-width="110">
                <template #default="{row}">{{ menuName(row.parentId) }}</template>
              </el-table-column>
              <el-table-column v-if="kind === 'menus'" prop="permission" label="权限标识" min-width="150"/>
              <el-table-column label="状态" width="110">
                <template #default="{row}">
                  <el-tag :type="row.status === 1 ? 'success' : 'info'">{{
                      row.status === 1 ? '启用' : '停用'
                    }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="220" fixed="right">
                <template #default="{row}">
                  <el-button link type="primary" @click="openEditor(row)">编辑 / 授权</el-button>
                  <el-button link type="danger" @click="remove(row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-pagination v-model:current-page="page" :page-size="10" :total="filtered.length"
                           layout="total, prev, pager, next"/>
          </section>
        </template>
        <el-empty v-else description="当前账号没有此管理权限"/>
      </main>
    </section>
    <wms-dialog v-model="editing" :title="(form.id ? '编辑' : '新增') + labels[kind]" width="min(590px, 94vw)"
               :close-on-click-modal="false">
      <el-form :class="{ 'role-form': kind === 'roles' }" :label-position="kind === 'roles' ? 'right' : 'top'" :label-width="kind === 'roles' ? '110px' : undefined" @submit.prevent="save">
        <template v-if="kind === 'users'">
          <el-form-item label="用户名（必填，最多64字）">
            <el-input v-model="form.username" maxlength="64"/>
          </el-form-item>
          <el-form-item :label="form.id ? '新密码（留空保留原密码）' : '初始密码（至少8位，最多72字节）'">
            <el-input v-model="form.password" type="password" show-password autocomplete="new-password"/>
          </el-form-item>
          <el-form-item label="分配角色">
            <el-select v-model="form.roleIds" multiple placeholder="选择角色，权限取所有启用角色的并集"
                       style="width:100%">
              <el-option v-for="r in roles" :key="r.roleId" :label="r.roleName + (r.status ? '' : '（停用）')"
                         :value="r.roleId" :disabled="r.roleCode === 'admin' && !session.user?.admin"/>
            </el-select>
          </el-form-item>
        </template>
        <template v-if="kind === 'roles'">
          <el-form-item label="角色名称">
            <el-input v-model="form.roleName" maxlength="64" placeholder="请输入角色名称"/>
          </el-form-item>
          <el-form-item label="角色顺序">
            <el-input-number v-model="form.sortOrder" :min="0" :max="9999" :controls="false" placeholder="请输入角色顺序" style="width:100%"/>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="form.remark" maxlength="500" placeholder="请输入备注"/>
          </el-form-item>
          <el-form-item label="菜单权限">
            <el-tree ref="grantTree" :data="menuTree" node-key="menuId" :props="{label:'menuName'}" show-checkbox
                     check-strictly :default-checked-keys="form.menuIds" class="grant-tree" @check="checkMenuGrant"/>
          </el-form-item>
        </template>
        <template v-if="kind === 'menus'">
          <el-form-item label="菜单名称（必填）">
            <el-input v-model="form.menuName" maxlength="64"/>
          </el-form-item>
          <el-form-item label="上级菜单">
            <el-select v-model="form.parentId" style="width:100%">
              <el-option label="顶级菜单" :value="0"/>
              <el-option v-for="m in menus" :key="m.menuId" :label="m.menuName" :value="m.menuId"
                         :disabled="m.menuId === form.id"/>
            </el-select>
          </el-form-item>
          <el-form-item label="访问路径（以 / 开头且唯一）">
            <el-input v-model="form.path" placeholder="/inventory" maxlength="200"/>
          </el-form-item>
          <el-form-item label="权限标识（业务菜单可留空）">
            <el-input v-model="form.permission" placeholder="users:manage / roles:manage / menus:manage"
                      maxlength="100"/>
          </el-form-item>
          <el-form-item label="排序（越小越靠前）">
            <el-input-number v-model="form.sortOrder" :min="0"/>
          </el-form-item>
        </template>
        <el-form-item v-if="kind !== 'roles'" label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用"
                     inactive-text="停用"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <template v-if="kind === 'roles'">
          <el-button type="primary" :loading="saving" @click="save">保存</el-button>
          <el-button @click="editing=false">取消</el-button>
        </template>
        <template v-else>
          <el-button @click="editing=false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="save">保存</el-button>
        </template>
      </template>
    </wms-dialog>
  </div>
</template>
<script setup>
import {computed, nextTick, ref, watch} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {ElMessage, ElMessageBox} from 'element-plus'
import {api, session, can, loadMe, logout} from '@/api/auth'
import {getToken} from '@/stores/authState'
import MenuBranch from '@/components/MenuBranch.vue'
import MenuIcon from '@/components/MenuIcon.vue'
import { baseDataMenus } from '@/utils/baseDataMenus'
import MenuManagement from '@/components/MenuManagement.vue'

const route = useRoute(), router = useRouter()
const rows = ref([]), roles = ref([]), menus = ref([]), search = ref(''), page = ref(1)
const loading = ref(false), saving = ref(false), error = ref(''), editing = ref(false), form = ref({}),
    grantTree = ref()
const labels = {users: '用户', roles: '角色', menus: '菜单'}
const descriptions = {
  users: '维护账号、启停状态，并为每位用户分配角色。',
  roles: '将菜单授权给角色，多角色用户拥有合并后的菜单权限。',
  menus: '维护导航层级、访问路径和管理权限标识。'
}
const kind = computed(() => ({'/users': 'users', '/roles': 'roles', '/menus': 'menus'})[route.path] || '')
const title = computed(() => kind.value ? labels[kind.value] + '管理' : session.user?.menus.find(m => m.path === route.path)?.menuName || '工作台')
const nameKey = computed(() => ({users: 'userName', roles: 'roleName', menus: 'menuName'})[kind.value])

function tree(list) {
  const map = new Map(list.map(m => [m.menuId, {...m, children: []}]));
  const roots = [];
  map.forEach(m => map.has(m.parentId) ? map.get(m.parentId).children.push(m) : roots.push(m));
  return roots
}

const baseNodes = computed(() => baseDataMenus(session.user?.menus || []))
const navigation = computed(() => {
  const ids = new Set()
  function collect(nodes) { for (const node of nodes) { ids.add(node.menuId); collect(node.children || []) } }
  collect(baseNodes.value)
  return tree((session.user?.menus || []).filter(m => m.path !== '/base-data' && m.path !== '/index' && !ids.has(m.menuId)))
}),
    menuTree = computed(() => tree(menus.value))
const filtered = computed(() => rows.value.filter(r => [r[nameKey.value], r.roleCode, r.path].some(v => String(v || '').toLowerCase().includes(search.value.toLowerCase()))))
const visibleRows = computed(() => filtered.value.slice((page.value - 1) * 10, page.value * 10))
watch(search, () => page.value = 1)

function menuName(id) {
  return id === 0 ? '顶级' : menus.value.find(m => m.menuId === id)?.menuName || id
}

function checkMenuGrant(node, state) {
  const checked = state.checkedKeys.includes(node.menuId)
  function setDescendants(children) {
    for (const child of children || []) {
      grantTree.value?.setChecked(child.menuId, checked, false)
      setDescendants(child.children)
    }
  }
  setDescendants(node.children)
}

async function handleError(e) {
  error.value = e.message;
  if (!getToken()) await router.replace('/login')
}

let requestVersion = 0

async function refresh() {
  const version = ++requestVersion;
  loading.value = true;
  error.value = '';
  rows.value = [];
  page.value = 1
  try {
    await loadMe()
    if (!kind.value || kind.value === 'menus' || !can(kind.value + ':manage')) return
    const current = kind.value
    const result = await api('/' + current)
    if (version !== requestVersion) return
    rows.value = result.data.map(r => ({...r, id: r.userId || r.roleId || r.menuId}))
    if (current === 'users') roles.value = (await api('/roles')).data
    if (current === 'roles' || current === 'menus') menus.value = (await api('/menus')).data
  } catch (e) {
    await handleError(e)
  } finally {
    if (version === requestVersion) loading.value = false
  }
}

watch(() => route.path, () => {
  editing.value = false;
  search.value = '';
  refresh()
}, {immediate: true})

async function openEditor(row) {
  try {
    const type = kind.value
    const value = row ? {...row} : {
      status: 1,
      parentId: 0,
      sortOrder: 0,
      username: '',
      password: '',
      roleName: '',
      roleCode: null,
      sortOrder: null,
      remark: '',
      menuName: '',
      path: '',
      permission: '',
      roleIds: [],
      menuIds: []
    }
    if (type === 'users') {
      value.username = row?.userName || '';
      value.password = '';
      value.roleIds = row ? (await api('/users/' + row.id + '/roles')).data : []
    }
    if (type === 'roles') value.menuIds = row ? (await api('/roles/' + row.id + '/menus')).data : []
    form.value = value;
    editing.value = true;
    await nextTick();
    grantTree.value?.setCheckedKeys(value.menuIds || [])
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function save() {
  if (saving.value) return
  const type = kind.value, value = {...form.value}
  if (type === 'roles') {
    value.menuIds = grantTree.value?.getCheckedKeys() || []
    if (value.sortOrder == null) return ElMessage.warning('请填写角色顺序')
  }
  const name = type === 'users' ? value.username : type === 'roles' ? value.roleName : value.menuName
  if (!name?.trim()) return ElMessage.warning('请填写名称')
  if (type === 'users' && (!value.id || value.password) && (value.password?.length < 8 || new TextEncoder().encode(value.password || '').length > 72)) return ElMessage.warning('密码至少8位，最多72字节')
  saving.value = true
  try {
    await api('/' + type + (value.id ? '/' + value.id : ''), {
      method: value.id ? 'PUT' : 'POST',
      body: JSON.stringify(value)
    });
    editing.value = false;
    ElMessage.success('保存成功');
    await refresh()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm('删除后关联授权也将移除，确定删除？', '删除' + labels[kind.value], {type: 'warning'});
    await api('/' + kind.value + '/' + row.id, {method: 'DELETE'});
    ElMessage.success('已删除');
    await refresh()
  } catch (e) {
    if (e instanceof Error) ElMessage.error(e.message)
  }
}

function signOut() {
  logout();
  router.replace('/login')
}
</script>
<style scoped>
aside :deep(.menu-svg-icon){font-size:24px;margin-right:12px}

.workspace {
  min-height: 100vh;
  display: flex;
  background: #f1f4f0;
  color: #203b34;
  font: 16px/1.5 Inter, "Microsoft YaHei", sans-serif;
  --el-color-primary: #176958;
  --el-font-size-base: 16px;
  --el-font-size-small: 14px;
  --el-component-size: 42px
}

aside {
  width: 260px;
  background: #183e37;
  color: #e5eedf;
  position: fixed;
  inset: 0 auto 0 0;
  display: flex;
  flex-direction: column
}

.brand {
  padding: 32px 26px;
  font-size: 32px;
  font-weight: 800;
  letter-spacing: .08em
}

.brand small {
  display: block;
  font-size: 16px;
  font-weight: 400;
  margin-top: 10px;
  color: #afc9b8
}

.el-menu {
  border: none;
  --el-menu-item-height: 68px;
  --el-menu-sub-item-height: 64px;
  --el-menu-base-level-padding: 26px
}

aside :deep(.el-menu-item), aside :deep(.el-sub-menu__title) {
  font-size: 20px;
  height: 68px;
  line-height: 68px
}

aside :deep(.el-menu-item.is-active) {
  background: #245348;
  font-weight: 600
}

.aside-note {
  margin-top: auto;
  padding: 26px;
  font-size: 14px;
  color: #abc4b4
}

.main {
  margin-left: 260px;
  flex: 1;
  min-width: 0
}

header {
  height: 88px;
  background: white;
  border-bottom: 1px solid #e0e7e0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 36px;
  font-size: 18px
}

header > div {
  display: flex;
  align-items: center;
  gap: 18px
}

main {
  padding: 32px;
  max-width: none;
  margin: 0
}

.heading {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28px;
  gap: 20px
}

.eyebrow {
  font-size: 13px;
  letter-spacing: .15em;
  color: #6e8a72
}

h1 {
  font-size: 32px;
  margin: 10px 0
}

.heading p:last-child {
  color: #61736a;
  font-size: 16px
}

.table-card {
  background: white;
  padding: 26px;
  border: 1px solid #e0e7df;
  border-radius: 14px
}

.toolbar {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 24px
}

:deep(.el-button) {
  font-size: 16px
}

:deep(.el-input__inner), :deep(.el-select__placeholder), :deep(.el-form-item__label), :deep(.el-radio__label), :deep(.el-switch__label *) {
  font-size: 16px
}

:deep(.el-tree-node__label) {
  font-size: 16px
}

:deep(.el-tree-node__content) {
  height: 38px
}

:deep(.el-table) {
  font-size: 16px;
  --el-table-header-bg-color: #f2f6f2;
  --el-table-header-text-color: #42574c;
  --el-table-text-color: #334b3f;
  border: 1px solid #e4ebe3;
  border-radius: 8px
}

:deep(.el-table th.el-table__cell) {
  height: 56px;
  font-weight: 600
}

:deep(.el-table td.el-table__cell) {
  height: 68px;
  box-sizing: border-box;
  padding: 14px 0
}

:deep(.el-table .cell) {
  line-height: 26px;
  padding: 0 16px
}

:deep(.el-tag) {
  font-size: 14px;
  height: 28px;
  padding: 0 10px
}

.el-pagination {
  margin-top: 24px;
  --el-pagination-font-size: 16px;
  --el-pagination-button-height: 38px;
  --el-pagination-button-width: 38px
}

.cards {
  display: flex;
  gap: 24px;
  margin-bottom: 28px
}

.cards > div {
  background: white;
  border-radius: 12px;
  padding: 28px 36px;
  min-width: 210px;
  border: 1px solid #e0e7df
}

.cards strong {
  display: block;
  font-size: 32px;
  margin-bottom: 12px
}

.cards span {
  font-size: 16px;
  color: #61736a
}

.links {
  display: grid;
  grid-template-columns:repeat(auto-fill, minmax(260px, 1fr));
  gap: 24px
}

.links button {
  text-align: left;
  border: 1px solid #dbe5da;
  background: white;
  border-radius: 12px;
  padding: 30px;
  cursor: pointer;
  color: #204b3c;
  font-size: 18px
}

.links button:hover {
  border-color: #176958
}

.links strong, .links span {
  display: block
}

.links span {
  margin-top: 14px;
  color: #61736a;
  font-size: 15px
}

.el-alert {
  margin-bottom: 20px
}

.role-form :deep(.el-form-item) { margin-bottom: 18px }
.role-form :deep(.el-form-item__label) { font-size: 16px; align-self: center }
.role-form :deep(.el-input-number .el-input__inner) { text-align: left }
.grant-tree { width: 100%; max-height: 300px; overflow: auto; padding: 8px 12px; border: 1px solid #dcdfe6; border-radius: 8px }
.grant-tree :deep(.el-tree-node__content) { height: 33px }

@media (max-width: 600px) {
  .role-form :deep(.el-form-item__label) { width: 90px !important }
  .role-form :deep(.el-form-item__content) { margin-left: 90px !important }
}

@media (min-width: 1900px) {
  aside {
    width: 280px
  }

  .main {
    margin-left: 280px
  }

  aside :deep(.el-menu-item), aside :deep(.el-sub-menu__title) {
    font-size: 21px;
    height: 72px;
    line-height: 72px
  }

  header {
    height: 96px;
    font-size: 20px
  }

  main {
    padding: 36px 40px
  }

  :deep(.el-table td.el-table__cell) {
    height: 76px
  }
}

@media (max-width: 1000px) {
  aside {
    width: 220px
  }

  .main {
    margin-left: 220px
  }

  main {
    padding: 24px
  }

  header {
    padding: 0 24px
  }

  .heading {
    align-items: flex-start
  }

  .brand {
    padding: 26px 22px
  }

  .cards {
    flex-wrap: wrap
  }
}

@media (max-width: 760px) {
  aside {
    width: 184px
  }

  .main {
    margin-left: 184px
  }

  main {
    padding: 18px
  }

  header {
    padding: 0 16px;
    height: 76px
  }

  header > span {
    display: none
  }

  aside :deep(.el-menu-item), aside :deep(.el-sub-menu__title) {
    font-size: 18px
  }

  .brand {
    font-size: 28px;
    padding: 24px 18px
  }

  .brand small {
    font-size: 14px
  }

  .cards {
    flex-direction: column
  }

  .heading {
    gap: 12px
  }

  .table-card {
    padding: 16px
  }
}

@media (max-width: 600px) {
  .workspace {
    display: block
  }

  aside {
    position: static;
    width: auto
  }

  .brand {
    padding: 16px 20px;
    font-size: 26px
  }

  .brand small {
    display: inline;
    margin-left: 14px
  }

  .aside-note {
    display: none
  }

  .el-menu {
    display: flex;
    overflow-x: auto
  }

  .main {
    margin-left: 0
  }

  header {
    height: 68px
  }

  header > div {
    gap: 10px
  }

  .heading {
    display: block
  }

  .heading > .el-button {
    margin-top: 12px
  }

  .heading h1 {
    font-size: 28px
  }

  .heading p:last-child {
    line-height: 1.7
  }

  .cards > div {
    min-width: 0
  }

  .toolbar {
    gap: 8px
  }

  .el-pagination {
    overflow-x: auto
  }
}
</style>
