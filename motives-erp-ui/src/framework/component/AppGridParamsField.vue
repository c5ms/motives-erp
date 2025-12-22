<script setup lang="ts">
import {computed, inject} from "vue";

const gridConfig = inject<{ paramLabelWidth?: string }>('app-grid-view-config');

const props = defineProps<{
  label?: string,
  newline?: boolean,
  labelWidth?: string
}>();

const labelWidth = computed(() => {
  return props.labelWidth || gridConfig?.paramLabelWidth
});

</script>

<template>
  <div v-if="props.newline" class="w-full h-1"/>
  <div class="inline-block w-80">
    <div class="w-full flex justify-center items-center space-x-2 p-1">
      <div v-if="props.label" class="text-sm min-w-20 text-gray-700 text-right" :style="{'min-width':labelWidth}">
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
