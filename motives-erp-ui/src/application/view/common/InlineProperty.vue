<script lang="ts" setup>
import AppBlock from "@/framework/component/AppBlock.vue";

const props = defineProps<{
  label?: string;
}>()
</script>

<template>

  <div class="app-property-span">
    <div v-if="props.label" class="p-1 px-2 text-gray-500 font-bold bg-stone-50  border-r border-r-gray-300">
      {{ props.label }}
    </div>
    <div class="p-1 px-2 bg-stone-50  grow   overflow-hidden">
      <app-block>
        <slot name="default"></slot>
      </app-block>
    </div>
  </div>

</template>

<style>
@reference "tailwindcss";

.app-property-span {
  @apply flex flex-row border border-gray-200 ;

  & + & {
    @apply border-t-0;
  }
}
</style>
