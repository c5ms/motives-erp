<script setup lang="ts">
import type Menu from "@/framework/util/Menu.ts";
import {computed, nextTick, reactive} from "vue";
import {useRoute, useRouter} from "vue-router";
import {Back, BrowserChrome as openInNewTab, Folder, FullScreen, Home, OverallReduction, Refresh, Right} from '@icon-park/vue-next'
import {useRouteQuery} from "@vueuse/router";
import AppIcon from "@/framework/component/AppIcon.vue";

const full = useRouteQuery('full', 'false', {transform: String})
const route = useRoute();
const router = useRouter();

const state = reactive({
  currentGroup: null as Menu | null,
  currentMenu: null as Menu | null,
  isRefreshing: false
})


const handleFull = () => {
  full.value = full.value === 'true' ? 'false' : 'true';
}

const handleRefresh = () => {
  state.isRefreshing = true;
  nextTick(() => {
    state.isRefreshing = false;
  });
}

const handleOpenInNewTab = () => {
  window.open(window.location.href, route.name?.toString());
}

const isFullScreen = computed(() => {
  return full.value === 'true'
})

const handleBack = () => {
  router.back();
}


</script>

<template>
  <div class="app-admin-view">
    <div class="app-admin-view-container" :class="{'is-full':isFullScreen}">
      <div class="app-admin-view-header">
        <div class="flex justify-between items-center w-full px-2">
          <div class="flex items-center">
            <div class="flex items-center  rounded-md  py-1.5">

              <div class="flex items-center space-x-1 px-2 py-1 rounded hover:bg-blue-50 cursor-pointer transition-colors duration-150  bg-stone-100 mr-2" @click="handleBack">
                <app-icon size="1em" :icon="Back" class="text-blue-600"/>
                <span class="text-sm font-medium text-gray-700 hover:text-blue-600 transition-colors duration-150">{{ '返回' }}</span>
              </div>

              <div class="flex items-center space-x-1 px-2 py-1 rounded hover:bg-blue-50 cursor-pointer transition-colors duration-150 bg-stone-100">
                <app-icon size="1.1em" :icon="route.meta['icon']??Home" class="text-blue-600"/>
                <span class="text-sm font-medium text-gray-700 hover:text-blue-600 transition-colors duration-150">{{ route.meta['group'] || '首页' }}</span>
              </div>

              <div v-if="route.meta['group']" class="flex items-center mx-1">
                <app-icon size="0.9em" :icon="Right" class="text-gray-400"/>
              </div>

              <div v-if="route.meta['group'] && route.meta['title']" class="flex items-center space-x-1 px-2 py-1 rounded hover:bg-blue-50 cursor-pointer transition-colors duration-150 bg-stone-100">
                <app-icon size="1.1em" :icon="Folder" class="text-blue-500"/>
                <span class="text-sm font-medium text-gray-900 hover:text-blue-600 transition-colors duration-150">{{ route.meta['title'] }}</span>
              </div>
            </div>
          </div>

          <div class="flex items-center space-x-1">
            <div class="flex items-center  rounded-lg  px-2 py-1 ">
              <button @click="handleOpenInNewTab" title="在浏览器新标签页中打开" class="p-2 rounded-md hover:bg-blue-50 text-gray-600 hover:text-blue-600 transition-all duration-200 group">
                <app-icon size="1.2em" :icon="openInNewTab" class="group-hover:scale-110 transition-transform duration-200"/>
              </button>

              <div class="w-px h-6 bg-gray-200 mx-1"></div>

              <button v-if="!isFullScreen" @click="handleFull" title="全屏" class="p-2 rounded-md hover:bg-blue-50 text-gray-600 hover:text-blue-600 transition-all duration-200 group">
                <app-icon size="1.2em" :icon="FullScreen" class="group-hover:scale-110 transition-transform duration-200"/>
              </button>

              <button v-if="isFullScreen" @click="handleFull" title="还原" class="p-2 rounded-md hover:bg-blue-50 text-gray-600 hover:text-blue-600 transition-all duration-200 group">
                <app-icon size="1.2em" :icon="OverallReduction" class="group-hover:scale-110 transition-transform duration-200"/>
              </button>

              <div class="w-px h-6 bg-gray-200 mx-1"></div>

              <button @click="handleRefresh" title="刷新" class="p-2 rounded-md hover:bg-blue-50 text-gray-600 hover:text-blue-600 transition-all duration-200 group" :class="{'animate-spin': state.isRefreshing}">
                <app-icon size="1.2em" :icon="Refresh" class="group-hover:scale-110 transition-transform duration-200"/>
              </button>
            </div>
          </div>
        </div>
      </div>
      <div class="grow relative overflow-auto">
        <div class="absolute h-full w-full" v-loading="state.isRefreshing">
          <router-view v-slot="{ Component }" v-if="!state.isRefreshing" :key="route.name">
            <keep-alive>
              <div class="h-full w-full p-1 paper-texture bg-sky-50 animate__animated animate__fadeIn animate__faster">
                <component :is="Component"/>
              </div>
            </keep-alive>
          </router-view>
        </div>
      </div>
    </div>
  </div>
</template>

<style>
@import "tailwindcss";
@import "animate.css";

@keyframes app-admin-view-zoomIn {
  from {
    transform: scale3d(0.98, 0.98, 0.98);
  }
}

.app-admin-view {
  @apply w-full h-full relative p-1;
}

.app-admin-view-header {
  @apply relative items-center h-10 text-sm flex shadow-sm  border-gray-200  overflow-hidden bg-gray-200 border-b border-b-gray-300;
}

.app-admin-view-container {
  @apply flex flex-col h-full  border-1 border-gray-300 rounded-lg  shadow-gray-400 overflow-hidden  bg-white;

  &.is-full {
    @apply fixed left-0 top-0 w-full h-full  bg-gray-50 z-10;
    animation: app-admin-view-zoomIn 150ms;
  }
}

.paper-texture {
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='100' height='100' viewBox='0 0 100 100'%3E%3Cg fill-rule='evenodd'%3E%3Cg fill='%23bfa98e' fill-opacity='0.05'%3E%3Cpath opacity='.5' d='M96 95h4v1h-4v4h-1v-4h-9v4h-1v-4h-9v4h-1v-4h-9v4h-1v-4h-9v4h-1v-4h-9v4h-1v-4h-9v4h-1v-4h-9v4h-1v-4H0v-1h15v-9H0v-1h15v-9H0v-1h15v-9H0v-1h15v-9H0v-1h15v-9H0v-1h15v-9H0v-1h15v-9H0v-1h15V0h1v15h9V0h1v15h9V0h1v15h9V0h1v15h9V0h1v15h9V0h1v15h9V0h1v15h9V0h1v15h4v1h-4v9h4v1h-4v9h4v1h-4v9h4v1h-4v9h4v1h-4v9h4v1h-4v9h4v1h-4v9zm-1 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-9-10h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm9-10v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-9-10h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm9-10v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-9-10h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm9-10v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-10 0v-9h-9v9h9zm-9-10h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9zm10 0h9v-9h-9v9z'/%3E%3Cpath d='M6 5V0H5v5H0v1h5v94h1V6h94V5H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E"),
  radial-gradient(rgba(187, 166, 130, 0.1) 1px, transparent 1px);
  background-size: 100px 100px, 20px 20px;
}

</style>
