<template>
  <header class="wms-header">
    <strong>▣ 智能WMS仓储系统</strong>
    <nav aria-label="主导航">
      <el-button text :class="{ 'is-current': route.path === '/index' }" @click="router.push('/index')">首页</el-button>
      <el-button v-for="menu in businessMenus" :key="menu.menuId" text
                 :class="{ 'is-current': menu.active }" @click="router.push(menu.path)">{{ menu.menuName }}</el-button>
    </nav>
    <span class="account">您好：{{ session.user?.username }}</span>
    <el-button text @click="signOut">退出登录</el-button>
  </header>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { session, logout } from '@/api/auth'
import { topNavigation } from '@/utils/topNavigation'

const router = useRouter()
const route = useRoute()
const businessMenus = computed(() => topNavigation(session.user?.menus || [], route.path))
function signOut() {
  logout()
  router.replace('/login')
}
</script>

<style scoped>
.wms-header { height: 88px; box-sizing: border-box; display: flex; align-items: center; gap: 30px; padding: 0 28px; background: #fff; border-bottom: 1px solid #e2e8f0; color: #334155; font-family: "Microsoft YaHei", sans-serif; }
strong { color: #258bd2; font-size: 26px; white-space: nowrap; letter-spacing: .02em; }
nav { display: flex; align-items: center; gap: 18px; }
nav .el-button { height: 52px; min-width: 108px; padding: 0 26px; font-size: 20px; font-weight: 600; border-radius: 8px; }
nav .el-button.is-text { color: #334155; }
nav .el-button.is-text.is-current, nav .el-button.is-text.is-current:hover { background: #3289ee; color: #fff; }
nav .el-button + .el-button { margin-left: 0; }
.account { margin-left: auto; font-size: 16px; }
.wms-header > .el-button { font-size: 16px; }
@media (min-width: 1900px) {
  .wms-header { height: 96px; }
  strong { font-size: 28px; }
  nav .el-button { height: 56px; font-size: 21px; min-width: 120px; }
}
@media (max-width: 1100px) {
  .wms-header { gap: 14px; padding: 0 18px; }
  strong { font-size: 20px; }
  nav .el-button { padding: 0 18px; min-width: 92px; font-size: 18px; }
}
@media (max-width: 800px) {
  .wms-header { gap: 10px; padding: 14px; height: auto; flex-wrap: wrap; }
  strong { font-size: 19px; }
  .account { margin-left: 0; }
}
@media (max-width: 560px) {
  nav { gap: 8px; flex-wrap: wrap; }
  nav .el-button { height: 46px; min-width: 84px; padding: 0 14px; }
}
</style>
