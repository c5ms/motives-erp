<script setup lang="ts">
const props = withDefaults(
  defineProps<{
    stickyTop?: boolean;
  }>(),
  {
    stickyTop: false,
  },
);
</script>

<template>
  <div class="z-10 sticky top-0" :class="{ 'sticky top-0 ': props.stickyTop }">
    <div class="p-1 rounded bg-gray-100 border border-gray-300">
      <div class="flex justify-between">
        <div class="text-sm flex items-center">
          <slot name="left" />
        </div>
        <div class="text- items-center">
          <slot name="right" />
          <slot name="default" />
        </div>
      </div>
    </div>
  </div>
</template>
