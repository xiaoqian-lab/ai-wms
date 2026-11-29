<template>
 <el-sub-menu v-if="node.children?.length" :index="String(node.menuId)">
  <template #title>{{ node.menuName }}</template>
  <el-menu-item :index="node.path">{{ node.menuName }}总览</el-menu-item>
  <MenuBranch v-for="child in node.children" :key="child.menuId" :node="child" />
 </el-sub-menu>
 <el-menu-item v-else :index="node.path">{{ node.menuName }}</el-menu-item>
</template>
<script setup>defineProps({ node: { type: Object, required: true } })</script>
