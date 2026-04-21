<template>
  <div class="flex flex-col h-full overflow-y-scroll">
    <!-- 导航条 -->
    <nav class="bg-gray-200 border-b border-b-gray-300 shadow px-1 py-1.5 sticky top-0 z-20">
      <div class="flex justify-between items-center">
        <div class="flex items-center">
          <el-button link :icon="Back" @click="handleBack">
            <span class="text-gray-800 font-semibold">{{ '返回' }}</span>
          </el-button>
          <el-button link :icon="route.meta['icon'] || HomeFilled">
            <span class="text-gray-800 font-semibold">{{ route.meta['group'] || '首页' }}</span>
          </el-button>
          <app-icon v-if="route.meta['group']" :icon="ArrowRight" />
          <el-button v-if="route.meta['group'] && route.meta['title']" link :icon="Menu">
            <span class="text-gray-800 font-semibold">{{ route.meta['title'] }}</span>
          </el-button>
        </div>
        <div class="space-x-1">
          <slot name="buttons" />
          <el-button-group>
            <el-button @click="handleRefresh" title="刷新" :icon="Refresh" type="primary" />
            <el-button @click="handleOpenInNewTab" title="在浏览器新标签页中打开" :icon="Share" type="primary" />
          </el-button-group>
        </div>
      </div>
    </nav>

    <!-- body  -->
    <main class="grow p-1 border-r border-r-gray-300" v-loading="props.isLoading" element-loading-text="服务器连接中...">
      <div class="size-full rounded overflow-auto">
        <slot v-if="props.isReady" />
      </div>
    </main>

    <!--  footer  -->
  </div>
</template>

<script lang="ts" setup>
import { ArrowRight, Back, HomeFilled, Menu, Refresh, Share } from '@element-plus/icons-vue';
import AppIcon from '@/framework/component/AppIcon.vue';
import { useRoute, useRouter } from 'vue-router';

const props = defineProps({
  isLoading: { type: Boolean, default: false },
  isReady: { type: Boolean, default: true },
  useScrollbar: { type: Boolean, default: false },
  showHeader: { type: Boolean, default: false },
  title: { type: String, default: '' },
  meta: { type: String, default: '' },
});

const route = useRoute();
const router = useRouter();

const handleOpenInNewTab = () => {
  window.open(window.location.href, route.name?.toString());
};

const handleRefresh = () => {
  window.document.body.dispatchEvent(new Event('refresh_app_page'));
};
const handleBack = () => {
  router.back();
};
</script>
