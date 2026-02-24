<template>
  <div class="flex flex-col items-center gap-1">
    <span class="text-sm font-semibold"><slot/>&nbsp;</span>
    <span class="text-xs opacity-85">{{ label }}</span>
  </div>
</template>

<script lang="ts" setup>
defineProps<{label: string}>();
</script>
