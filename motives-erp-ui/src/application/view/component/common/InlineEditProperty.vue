<script setup lang="ts">
import AppBlock from "@/framework/component/AppBlock.vue";

const props = defineProps<{
  label: string;
}>()
</script>

<template>

  <div class="app-property-span ">
    <div class="p-1 px-2 text-gray-600 font-bold bg-gray-200  border-r border-r-gray-300">
      {{ props.label }}
    </div>
    <div class="p-1 px-2 bg-stone-50  grow font-bold text-blue-600 overflow-hidden">
      <app-block>
        <slot name="default"></slot>
      </app-block>
    </div>
  </div>

</template>

<style>
@import "tailwindcss";

.app-property-span {
  @apply flex flex-row border border-gray-200;

  & + & {
    @apply border-t-0;
  }
}
</style>
