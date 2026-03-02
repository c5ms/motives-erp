<template>
  <app-page-v2 :is-loading="isLoading" :is-ready="isReady" use-scrollbar class="border border-gray-200 rounded overflow-auto ">

    <template #buttons>
      <slot name="buttons"/>
    </template>

    <header class="shrink-0 text-gray-50 bg-gray-700">
      <div class="flex flex-wrap items-center justify-between  p-3">
        <div class="flex items-center  min-w-0 flex-1">
          <div class="min-w-0 flex-1">
            <div class="text-lg font-bold m-0 truncate">
              <slot name="title">
                <span v-if="title">{{ title }}</span>
              </slot>
            </div>
            <div class="text-sm m-0 mt-0.5 opacity-90 truncate">
              <!-- 放重要信息，比如客户，款式，加工厂，供应商 -->
              <slot name="meta">
                <span v-if="meta">{{ meta }}</span>
              </slot>
            </div>
          </div>
        </div>
        <!-- 通常放非输入或者重要信息，理解成本较低的信息 -->
        <div v-if="$slots.stats" class="flex items-center gap-1 shrink-0 divide-x divide-gray-500">
          <slot name="stats"/>
        </div>
      </div>
    </header>
    <div class="p-1">
      <slot/>
    </div>
  </app-page-v2>
</template>

<script lang="ts" setup>
import AppPageV2 from "@/framework/layout/AppPageV2.vue";

defineProps({
  isLoading: {type: Boolean, default: false},
  isReady: {type: Boolean, default: true},
  title: {type: String, default: ''},
  meta: {type: String, default: ''},
});
</script>
