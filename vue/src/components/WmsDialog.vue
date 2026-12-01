<template>
  <el-dialog
    v-bind="$attrs"
    class="wms-dialog"
    :model-value="modelValue"
    align-center
    @update:model-value="emit('update:modelValue', $event)"
  >
    <slot />
    <template v-if="$slots.footer" #footer><slot name="footer" /></template>
  </el-dialog>
</template>

<script setup>
defineOptions({ inheritAttrs: false })
defineProps({ modelValue: { type: Boolean, default: false } })
const emit = defineEmits(['update:modelValue'])
</script>
