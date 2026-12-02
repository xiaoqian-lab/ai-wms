<template>
 <el-sub-menu v-if="node.children?.length" :index="String(node.menuId)">
  <template #title><MenuIcon v-if="hasIcon(node)" :name="node.icon" :path="node.path"/> <span>{{ node.menuName }}</span></template>
  <el-menu-item v-if="node.menuType !== 'D'" :index="node.path">{{ node.menuName }}总览</el-menu-item>
  <MenuBranch v-for="child in node.children" :key="child.menuId" :node="child" />
 </el-sub-menu>
 <el-menu-item v-else :index="node.path"><MenuIcon v-if="hasIcon(node)" :name="node.icon" :path="node.path"/> <span>{{ node.menuName }}</span></el-menu-item>
</template>
<script setup>
import MenuIcon from './MenuIcon.vue'
import { menuIconUrl } from '@/utils/menuIcons'
defineProps({ node: { type: Object, required: true } })
const hasIcon = node => Boolean(menuIconUrl(node.icon, node.path))
</script>
