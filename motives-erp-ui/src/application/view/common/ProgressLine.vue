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
      <div class="absolute inset-0 flex items-center justify-between px-2 text-xs z-10" :class="textColorClass">
        <span v-if="showOverflowWarning" class="font-semibold">
          +{{ formatOverflowRatio(overflowRatio) }}%
        </span>
        <span class="ml-auto">{{ displayText }}</span>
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
  percentageMode?: boolean;
}>(), {
  warningIfOverflow: false,
  percentageMode: false
});

const percentage = computed(() => {
  if (props.total <= 0) {
    return props.value > 0 ? 100 : 0;
  }
  return Math.min((props.value / props.total) * 100, Infinity);
});

const isOverflow = computed(() => {
  if(props.total<=0 && props.value>=0){
    return true;
  }
  return props.total > 0 && props.value > props.total;
});

const overflowRatio = computed(() => {
  if(props.total<=0 && props.value>=0){
    return 100;
  }
  if (!isOverflow.value || props.total <= 0) return 0;
  return ((props.value - props.total) / props.total) * 100;
});

const showOverflowWarning = computed(() => {
  return props.warningIfOverflow && isOverflow.value && overflowRatio.value > -1;
});

const progressColorClass = computed(() => {
  const pct = percentage.value;
  if (pct >= 100 && !isOverflow.value) {
    return 'bg-green-500';
  }
  if (isOverflow.value) {
    const ratio = overflowRatio.value;
    if (ratio <= 3) return 'bg-green-700';
    if (ratio <= 7) return 'bg-red-500';
    if (ratio <= 10) return 'bg-red-600';
    return 'bg-red-700';
  }
  if (pct >= 75) return 'bg-sky-600';
  if (pct >= 50) return 'bg-sky-500';
  if (pct >= 25) return 'bg-sky-400';
  return 'bg-sky-300';
});

const textColorClass = computed(() => {
  const pct = percentage.value;
  if (isOverflow.value) {
    return 'text-white';
  }
  if (pct >= 100) {
    return 'text-gray-800';
  }
  if (pct >= 50) {
    return 'text-gray-500';
  }
  return 'text-gray-800';
});

const formatNumber = (num: number) => {
  return utils.formatter.number(num);
};

const formatOverflowRatio=(num: number) => {
  if(num>=100){
    return `10*`;
  }
  return utils.formatter.number(num);
};

const displayText = computed(() => {
  if (props.percentageMode) {
    return `${utils.formatter.number(percentage.value, {digits: 1})}%`;
  }
  return `${formatNumber(props.value)} / ${formatNumber(props.total)}`;
});
</script>
