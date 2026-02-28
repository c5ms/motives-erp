<template>
  <app-page :is-loading="isLoading" :is-ready="isReady" use-scrollbar class="border border-gray-200 rounded overflow-auto">
    <header class="shrink-0 text-gray-50 bg-gray-700 shadow">
      <div class="flex flex-wrap items-center justify-between gap-4 px-4 py-3">
        <div class="flex items-center gap-3 min-w-0 flex-1">
          <div class="min-w-0 flex-1">
            <div class="text-lg font-bold m-0 truncate">
              <slot name="title">
                <span v-if="title">{{ title }}</span>
              </slot>
            </div>
            <div class="text-sm m-0 mt-0.5 opacity-90 truncate">
              <!-- 通常放较少信息，用户阅读无歧义，理解成本很低的信息 -->
              <slot name="meta">
                <span v-if="meta">{{ meta }}</span>
              </slot>
            </div>
          </div>
        </div>
        <!-- 通常放非输入或者重要信息，理解成本较低的信息 -->
        <div v-if="$slots.stats" class="flex items-center gap-3 shrink-0">
          <slot name="stats"/>
        </div>
        <div v-if="$slots.actions" class="flex items-center gap-2 shrink-0">
          <slot name="actions"/>
        </div>
      </div>
    </header>
    <div class="p-1">
      <slot/>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import AppPage from "@/framework/component/AppPage.vue";

defineProps({
  isLoading: {type: Boolean, default: false},
  isReady: {type: Boolean, default: true},
  title: {type: String, default: ''},
  meta: {type: String, default: ''},
});
</script>
