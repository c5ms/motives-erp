<template>
  <div class="flex flex-col h-full ">

    <!-- 导航条 -->
    <nav class="bg-gray-200 border-b border-b-gray-300 shadow  px-1 py-1.5 sticky top-0 z-20">
      <div class="flex justify-between items-center">
        <div class="flex items-center ">
          <el-button link :icon="route.meta['icon'] || Home">
            <span class="text-gray-800">{{ route.meta['group'] || '首页' }}</span>
          </el-button>
          <app-icon v-if="route.meta['group']" :icon="Right"/>
          <el-button v-if="route.meta['group'] && route.meta['title']" link :icon="ApplicationOne">
            <span class="text-gray-800">{{ route.meta['title'] }}</span>
          </el-button>
        </div>
        <div class="space-x-1 ">
          <slot name="buttons"/>
          <el-button-group>
            <el-button @click="handleRefresh" title="刷新" :icon="Refresh" type="primary" />
            <el-button @click="handleOpenInNewTab" title="在浏览器新标签页中打开" :icon="Share" type="primary" />
          </el-button-group>
        </div>
      </div>
    </nav>

    <!--  页面头  -->
    <header class="shrink-0 text-gray-50 bg-gray-700" v-if="showHeader">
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

    <!-- body  -->
    <main class="grow p-1" v-loading="props.isLoading || isRefreshing" element-loading-text="服务器连接中...">
      <div class="size-full" v-if="!isRefreshing && props.isReady">
        <el-scrollbar v-if="useScrollbar" class="size-full">
          <slot/>
        </el-scrollbar>
        <div v-else class="size-full">
          <slot/>
        </div>
      </div>
    </main>

    <!--  footer  -->

  </div>
</template>

<script lang="ts" setup>

import {ApplicationOne, Home, Refresh, Right, Share} from "@icon-park/vue-next";
import AppIcon from "@/framework/component/AppIcon.vue";
import {useRoute} from "vue-router";
import {nextTick, ref} from "vue";

const props = defineProps({
  isError: {type: Boolean, default: false},
  isLoading: {type: Boolean, default: false},
  isReady: {type: Boolean, default: true},
  useScrollbar: {type: Boolean, default: false},
  showHeader: {type: Boolean, default: false},
  title: {type: String, default: ''},
  meta: {type: String, default: ''},
});


const route = useRoute();
const emits = defineEmits(['refresh']);
const isRefreshing = ref(false);

const handleOpenInNewTab = () => {
  window.open(window.location.href, route.name?.toString());
};

const handleRefresh = () => {
  isRefreshing.value = true
  nextTick(() => {
    isRefreshing.value = false
  })
}


</script>
