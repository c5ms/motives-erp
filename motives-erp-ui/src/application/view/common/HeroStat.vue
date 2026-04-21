<template>
  <div class="flex flex-col items-center gap-1 px-2">
    <span class="text-sm font-semibold inline-block">
      <slot />
      &nbsp;
    </span>
    <span class="text-xs opacity-85 inline-block">{{ label }}</span>
  </div>
</template>

<script lang="ts" setup>
defineProps<{ label: string }>();
</script>
