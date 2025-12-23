<template>
  <div class="w-full flex items-center gap-1">
    <div v-if="label" class="px-2 py-0.5 text-xs font-semibold text-gray-700 bg-blue-50 border border-gray-200 rounded-l whitespace-nowrap">
      {{ label }}
    </div>
    <div class="flex-1 relative h-6 bg-gray-200 rounded overflow-hidden">
      <div
        class="absolute left-0 top-0 h-full transition-all duration-300"
        :class="progressColorClass"
        :style="{ width: `${Math.min(percentage, 100)}%` }"
      />
      <div class="absolute inset-0 flex items-center justify-between px-2 text-xs  z-10">
        <span v-if="showOverflowWarning" class="font-semibold text-gray-600">
          +{{ formatNumber(overflowRatio) }}%
        </span>
        <span class="ml-auto  text-gray-600">{{ formatNumber(value) }}/{{ formatNumber(total) }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import {computed} from "vue";
import utils from "@/framework/util/Utils.ts";

const props = withDefaults(defineProps<{
  label?: string;
  value: number;
  total: number;
  warningIfOverflow?: boolean;
}>(), {
  warningIfOverflow: false
});

const percentage = computed(() => {
  if (props.total <= 0) {
    return props.value > 0 ? 100 : 0;
  }
  return Math.min((props.value / props.total) * 100, Infinity);
});

const isOverflow = computed(() => {
  return props.total > 0 && props.value > props.total;
});

const overflowRatio = computed(() => {
  if (!isOverflow.value || props.total <= 0) return 0;
  return ((props.value - props.total) / props.total) * 100;
});

const showOverflowWarning = computed(() => {
  return props.warningIfOverflow && isOverflow.value && overflowRatio.value > -1;
});

const progressColorClass = computed(() => {
  if (percentage.value < 100) {
    return 'bg-sky-500';
  }
  if (!isOverflow.value) {
    return 'bg-green-500';
  }
  const ratio = overflowRatio.value;
  if (ratio <= 3) return ['bg-green-500', 'text-black'];
  if (ratio <= 7) return ['bg-orange-500', 'text-white'];
  if (ratio <= 10) return ['bg-red-500', 'text-white'];
  return ['bg-red-600', 'text-white'];
});

const formatNumber = (num: number) => {
  return utils.formatter.number(num);
};
</script>
