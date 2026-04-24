<script setup lang="ts">
const props = defineProps<{
  label?: string;
  labelWidth?: string;
  newLine?: boolean;
}>();
</script>

<template>
  <div class="w-80" :class="{ block: props.newLine, 'inline-block': !props.newLine }">
    <div class="w-full flex justify-center items-center mb-1">
      <div class="text-xs text-gray-600 text-right">
        <div :style="{ width: props.labelWidth }">{{ props.label }}</div>
      </div>
      <div class="grow px-2">
        <slot name="default" />
      </div>
    </div>
  </div>
</template>

<style scoped></style>
