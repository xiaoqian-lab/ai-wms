<template><img v-if="url" :src="url" alt="" class="menu-svg-icon" aria-hidden="true" /><span v-else>—</span></template>
<script setup>
import {computed} from 'vue'
import {menuIconUrl} from '@/utils/menuIcons'
const props=defineProps({name:String,path:String})
const url=computed(()=>menuIconUrl(props.name, props.path))
</script>
<style scoped>
.menu-svg-icon{display:inline-block;width:1.15em;height:1.15em;flex-shrink:0;vertical-align:middle;object-fit:contain}
</style>
