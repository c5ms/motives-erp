<script setup lang="ts">
import {computed} from "vue";
import utils from "@/framework/util/Utils.ts";
import AppIcon from "@/framework/component/AppIcon.vue";
import {TrendingUp} from "@icon-park/vue-next";


const props = defineProps<{
  label?: string;
  value: number;
  total: number;
  warningIfOverflow?: boolean;
}>()

const percentage = computed(() => {
  if (props.total <= 0 && props.value > 0) return 100;
  if (props.total <= 0) return 0;
  return props.value / props.total * 100;
})

const isOverflow = computed(() => {
  return props.total > 0 && props.value > props.total;
})

const overflowRatio = computed(() => {
  if (props.total <= 0) return 0;
  return (props.value - props.total) / props.total *100;
})

const progressColorStyle = computed(() => {
  return {width: Math.min(percentage.value, 100) + '%'};
})

const progressBackgroundColor = computed(() => {
  if (percentage.value < 100) {
    return 'bg-sky-500';
  }
  if (!isOverflow.value) {
    return 'bg-green-500';
  }
  const ratio = overflowRatio.value;
  if (ratio <= 3) {
    return 'bg-green-500';
  }
  if (ratio <= 7) {
    return 'bg-orange-500';
  }
  if (ratio <= 10) {
    return 'bg-red-500';
  }
  return 'bg-red-600';
})
</script>

<template>
  <div class="py-0.5 w-full flex space-x-1">
    <div class="bg-gray-200 w-full flex  rounded overflow-hidden border border-gray-300">
      <div class="px-1 text-xs font-bold flex items-center justify-center border-r border-r-gray-300 bg-blue-100 " v-if="props.label">
        {{ props.label }}
      </div>
      <div class="w-full bg-neutral-200 relative">
        &nbsp;
        <div class="absolute left-0 top-0 h-full duration-300 " :class="progressBackgroundColor" :style="progressColorStyle">
          &nbsp;
        </div>
        <div class="px-2  text-right absolute right-0 z-10 top-0 space-x-4 w-full">
          <div v-if="overflowRatio > 0 && props.warningIfOverflow" class="grow float-left space-x-1 inline-block">
            <app-icon :icon="TrendingUp" :stroke-width="3"/>
            <span>{{ utils.formatter.number((overflowRatio), {digits: 2})}}%</span>
          </div >
          <div class="float-right inline-block">{{ utils.formatter.number(props.value) }}/{{ utils.formatter.number(props.total) }}</div>
        </div>
      </div>
    </div>
    <div>

    </div>
  </div>
</template>

