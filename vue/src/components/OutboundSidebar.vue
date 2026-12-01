<template>
  <aside class="outbound-sidebar">
    <el-alert v-if="error" :title="error" type="error" :closable="false">
      <el-button text @click="refresh">重试</el-button>
    </el-alert>
    <el-menu router :default-active="route.path" v-loading="loading">
      <MenuBranch v-for="node in nodes" :key="node.menuId" :node="node" />
    </el-menu>
    <el-empty v-if="!loading && !error && !nodes.length" description="暂无已授权菜单" :image-size="60" />
  </aside>
</template>

<script setup>
import {computed, onMounted, ref} from 'vue'
import {useRoute} from 'vue-router'
import {session, loadMe} from '@/api/auth'
import {menuTree} from '@/utils/menuTree'
import MenuBranch from './MenuBranch.vue'

const route = useRoute()
const loading = ref(false), error = ref('')
const nodes = computed(() => {
  const active = (session.user?.menus || []).filter(menu => menu.status !== 0)
  const root = active.find(menu => menu.path === '/outbound')
  if (!root) return menuTree(active.filter(menu => menu.component?.startsWith('wms/stockOut/')))
  const find = branches => {
    for (const branch of branches) {
      if (branch.menuId === root.menuId) return branch.children
      const found = find(branch.children || [])
      if (found) return found
    }
    return null
  }
  return find(menuTree(active)) || []
})
async function refresh() {
  loading.value = true
  error.value = ''
  try { await loadMe() }
  catch (e) { error.value = e.message }
  finally { loading.value = false }
}
onMounted(refresh)
</script>

<style scoped>
.outbound-sidebar { width: 240px; flex-shrink: 0; padding: 18px 10px; box-sizing: border-box; background: #fff; border-right: 1px solid #e2e8f0; font-family: "Microsoft YaHei", sans-serif; --el-menu-item-height: 68px; --el-menu-sub-item-height: 68px; }
.el-menu { border-right: 0; }
.outbound-sidebar :deep(.el-menu-item), .outbound-sidebar :deep(.el-sub-menu__title) { font-size: 20px; border-radius: 8px; margin-bottom: 4px; }
.outbound-sidebar :deep(.el-menu-item.is-active) { background: #ecf5ff; font-weight: 600; }
.outbound-sidebar :deep(.menu-svg-icon) { font-size: 24px; margin-right: 12px; }
@media (max-width: 640px) { .outbound-sidebar { width: 170px; padding: 12px 4px; } }
</style>
