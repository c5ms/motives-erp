<script setup lang="ts">

import {Back, Folder, Home, Refresh, Right} from "@icon-park/vue-next";
import {BrowserChrome as openInNewTab} from "@icon-park/vue-next/lib/map";
import AppIcon from "@/framework/component/AppIcon.vue";
import {nextTick, ref} from "vue";
import {useRoute, useRouter} from "vue-router";

const router = useRouter();
const route = useRoute();
const isRefreshing = ref(false);

const handleRefresh = () => {
  isRefreshing.value = true;
  nextTick(() => {
    isRefreshing.value = false;
  });
};

const handleOpenInNewTab = () => {
  window.open(window.location.href, route.name?.toString());
};

const handleBack = () => {
  router.back();
};

</script>

<template>
  <div class="top-menu-bar-view-header">
    <div class="flex justify-between items-center  px-1 py-1">
      <div class="flex items-center">
        <el-button link @click="handleBack">
          <app-icon :icon="Back" class="text-blue-600"/>
          <span class="text-sm font-medium text-gray-700 hover:text-blue-600 transition-colors duration-150">返回</span>
        </el-button>

        <el-button link>
          <app-icon :icon="route.meta['icon'] || Home" class="text-blue-600"/>
          <span class="text-sm font-medium text-gray-700 hover:text-blue-600 transition-colors duration-150">{{ route.meta['group'] || '首页' }}</span>
        </el-button>

        <div v-if="route.meta['group']" class="flex items-center ">
          <app-icon :icon="Right" class="text-gray-400"/>
        </div>

        <el-button v-if="route.meta['group'] && route.meta['title']" link>
          <app-icon :icon="Folder" class="text-blue-500"/>
          <span class="text-sm font-medium text-gray-900 hover:text-blue-600 transition-colors duration-150">{{ route.meta['title'] }}</span>
        </el-button>
      </div>
      <div class="flex items-center">
        <el-button @click="handleOpenInNewTab" title="在浏览器新标签页中打开" link>
          <app-icon  :icon="openInNewTab" class="group-hover:scale-110 transition-transform duration-200"/>
        </el-button>

        <el-button @click="handleRefresh" title="刷新" link :class="{'animate-spin': isRefreshing}">
          <app-icon  :icon="Refresh" class="group-hover:scale-110 transition-transform duration-200"/>
        </el-button>
      </div>
    </div>
  </div>
</template>

