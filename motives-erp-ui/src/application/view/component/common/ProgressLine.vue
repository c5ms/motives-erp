<script setup lang="ts">
import {computed} from "vue";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  label?: string;
  value: number;
  total: number;
  warningIfOverflow?: boolean;
}>()

const percentage = computed(() => {
  if (props.total <= 0 && props.value > 0) return 100;
  if (props.total <= 0) return 0;
  let p = props.value / props.total * 100;
  return p > 100 ? 100 : p;
})

const isOverflow = computed(() => {
  return props.total > 0 && props.value > props.total;
})

const progressColorClass = computed(() => {
  if (props.warningIfOverflow && isOverflow.value) {
    return 'bg-yellow-500';
  }
  if (percentage.value >= 100) {
    return 'bg-green-500';
  }
  return 'bg-sky-500';
})
</script>

<template>
  <div class="py-0.5 w-full">
    <div class="bg-gray-200 w-full flex  rounded overflow-hidden border border-gray-300">
      <div class="px-1 text-xs font-bold flex items-center justify-center border-r border-r-gray-300 bg-blue-100 " v-if="props.label">
        {{ props.label }}
      </div>
      <div class="w-full bg-neutral-200 relative">
        &nbsp;
        <div class="absolute left-0 top-0 h-full duration-300 " :class="progressColorClass" :style="{'width': percentage + '%'}">
          &nbsp;
        </div>
        <div class="px-1 text-right absolute right-0 z-10 top-0">
          {{ utils.formatter.number(props.value) }}/{{ utils.formatter.number(props.total) }}
        </div>
      </div>
    </div>
  </div>
</template>

