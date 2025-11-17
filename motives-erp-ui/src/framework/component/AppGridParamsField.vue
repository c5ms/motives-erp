<script setup lang="ts">
import {inject} from "vue";

const gridConfig = inject<{ paramLabelWidth?: string }>('app-grid-view-config');

const props = defineProps<{
  label?: string,
  newline?: boolean
}>();

</script>

<template>
  <div class="inline-block w-80">
    <div class="w-full flex justify-center items-center space-x-2 p-1">
      <div v-if="props.label" class="text-sm min-w-20 text-gray-700 text-right" :style="{'min-width':gridConfig?.paramLabelWidth}">
        <div>{{ props.label }}</div>
      </div>
      <div class="grow">
        <slot name="default"/>
      </div>
    </div>
  </div>
</template>

<style scoped>

</style>
