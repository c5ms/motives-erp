<script setup lang="ts">
import {computed} from "vue";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  label?: string;
  value: number;
  total: number;
}>()

const percentage = computed(() => {
  if (props.total <= 0) return 0;
  let p = props.value / props.total * 100;
  return p > 100 ? 100 : p;
})
</script>

<template>
  <div class="py-0.5 w-full">
    <div class="bg-gray-200 w-full flex space-x-1 rounded overflow-hidden">
      <div class="px-1 bg-blue-100" v-if="props.label">
        {{ props.label }}
      </div>
      <div class="w-full bg-neutral-200 relative">
        &nbsp;
        <div class="absolute left-0 top-0 h-full duration-300 border-l border-l-gray-300" :class="{'bg-green-400':percentage>=100,'bg-sky-400':percentage<100}" :style="{'width': percentage + '%'}">
        &nbsp;
        </div>
        <div class="px-1 text-right absolute right-0 z-10 top-0">
          {{ utils.formatter.number(props.value) }}/{{ utils.formatter.number(props.total) }}
        </div>
      </div>
    </div>
  </div>
</template>

