<script setup lang="ts">

import {ApplicationOne, Back, Home, Refresh, Right} from "@icon-park/vue-next";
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
  <div class="relative items-center  overflow-hidden bg-gray-200 border-b border-b-gray-300 shadow-lg  px-1 py-1.5">
    <div class="flex justify-between items-center">
      <div class="flex items-center ">
        <el-button link @click="handleBack" :icon="Back">
          <span class="text-gray-800">返回</span>
        </el-button>

        <el-button link :icon="route.meta['icon'] || Home">
          <span class="text-gray-800">{{ route.meta['group'] || '首页' }}</span>
        </el-button>

        <app-icon v-if="route.meta['group']" :icon="Right"/>

        <el-button v-if="route.meta['group'] && route.meta['title']" link :icon="ApplicationOne">
          <span class="text-gray-800">{{ route.meta['title'] }}</span>
        </el-button>
      </div>
      <div>
        <el-button @click="handleOpenInNewTab" title="在浏览器新标签页中打开" link :icon="openInNewTab"/>
        <el-button @click="handleRefresh" title="刷新" link :class="{'animate-spin': isRefreshing}" :icon="Refresh"/>
      </div>
    </div>
  </div>
</template>

