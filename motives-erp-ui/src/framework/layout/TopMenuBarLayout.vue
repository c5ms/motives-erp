<template>
  <div class="top-menu-bar-layout">
    <div class="top-menu-bar">
      <div class="top-menu-bar-extra">
        <slot name="menuHeader"/>
      </div>
      <div class="top-menu-bar-content">
        <div v-for="(group, groupIndex) in menus"
             :key="group.label"
             class="top-menu-bar-group"
             @mouseenter="handleGroupEnter(groupIndex)"
             @mouseleave="handleGroupLeave(groupIndex)">
          <div class="top-menu-bar-item">
            <app-icon v-if="group.icon" :icon="group.icon" class="mr-1"/>
            <span>{{ formatGroupLabel(group.label) }}</span>
          </div>
          <div
            v-if="hoveredGroupIndex === groupIndex && group.children"
            class="top-menu-bar-dropdown"
            @mouseenter="handleGroupEnter(groupIndex)"
            @mouseleave="handleGroupLeave(groupIndex)"
          >
            <div
              v-for="menu in group.children"
              :key="menu.name || menu.path"
              class="top-menu-bar-dropdown-item"
              :class="{
                'is-disabled': menu.isDeveloping,
                'is-active': route.name === menu.name
              }"
              @click="handleMenuClick(menu)"
            >
              <app-icon :icon="Dot" class="mr-2"/>
              <span class="flex-1">{{ menu.label }}</span>
              <span v-if="menu.isDeveloping" class="text-xs text-gray-400 ">开发中</span>
              <el-button
                link
                type="primary"
                class="top-menu-bar-dropdown-item-icon"
                @click.stop="handleOpenMenuInNewTab(menu)"
                title="在新标签页中打开">
                <app-icon :icon="Share" size="0.9em" />
              </el-button>
            </div>
          </div>
        </div>
      </div>
      <div class="top-menu-bar-extra">
        <slot name="menuUser"/>
      </div>
    </div>
    <div class="top-menu-bar-body">
      <div class="top-menu-bar-view-container">
        <div class="top-menu-bar-view-header">
          <div class="flex justify-between items-center w-full px-2">
            <div class="flex items-center">
              <div class="flex items-center rounded-md py-1.5">
                <div class="flex items-center space-x-1 px-2 py-1 rounded hover:bg-blue-50 cursor-pointer transition-colors duration-150 bg-stone-100 mr-2" @click="handleBack">
                  <app-icon size="1em" :icon="Back" class="text-blue-600"/>
                  <span class="text-sm font-medium text-gray-700 hover:text-blue-600 transition-colors duration-150">返回</span>
                </div>

                <div class="flex items-center space-x-1 px-2 py-1 rounded hover:bg-blue-50 cursor-pointer transition-colors duration-150 bg-stone-100">
                  <app-icon size="1.1em" :icon="route.meta['icon'] || Home" class="text-blue-600"/>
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
              <div class="flex items-center rounded-lg px-2 py-1">
                <button @click="handleOpenInNewTab" title="在浏览器新标签页中打开" class="p-2 rounded-md hover:bg-blue-50 text-gray-600 hover:text-blue-600 transition-all duration-200 group">
                  <app-icon size="1.2em" :icon="openInNewTab" class="group-hover:scale-110 transition-transform duration-200"/>
                </button>

                <div class="w-px h-6 bg-gray-200 mx-1"></div>

                <button @click="handleRefresh" title="刷新" class="p-2 rounded-md hover:bg-blue-50 text-gray-600 hover:text-blue-600 transition-all duration-200 group" :class="{'animate-spin': isRefreshing}">
                  <app-icon size="1.2em" :icon="Refresh" class="group-hover:scale-110 transition-transform duration-200"/>
                </button>
              </div>
            </div>
          </div>
        </div>
        <div class="top-menu-bar-view-content">
          <div class="absolute h-full w-full" v-loading="isRefreshing">
            <router-view v-slot="{ Component }" v-if="!isRefreshing" :key="route.name">
              <keep-alive>
                <div class="h-full w-full p-1 animate__animated animate__fadeIn animate__faster">
                  <component :is="Component"/>
                </div>
              </keep-alive>
            </router-view>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import {nextTick, ref} from "vue";
import AppIcon from "@/framework/component/AppIcon.vue";
import {useRoute, useRouter} from "vue-router";
import {Back, BrowserChrome as openInNewTab, Dot, Folder, Home, Refresh, Right, Share} from '@icon-park/vue-next';
import type Menu from "@/framework/util/Menu.ts";

const router = useRouter();
const route = useRoute();

withDefaults(defineProps<{
  menus: Array<Menu>,
  collapseMenu?: boolean
}>(), {});

const hoveredGroupIndex = ref<number | null>(null);
const isRefreshing = ref(false);
const closeTimers = new Map<number, ReturnType<typeof setTimeout>>();

const handleGroupEnter = (index: number) => {
  // 清除该组的所有关闭定时器
  const timer = closeTimers.get(index);
  if (timer) {
    clearTimeout(timer);
    closeTimers.delete(index);
  }
  
  // 清除其他组的定时器（切换菜单组时）
  closeTimers.forEach((timer, key) => {
    if (key !== index) {
      clearTimeout(timer);
      closeTimers.delete(key);
    }
  });
  
  // 立即显示当前菜单组
  hoveredGroupIndex.value = index;
};

const handleGroupLeave = (index: number) => {
  // 清除该组已有的定时器
  const existingTimer = closeTimers.get(index);
  if (existingTimer) {
    clearTimeout(existingTimer);
  }
  
  // 设置延迟关闭定时器
  const timer = setTimeout(() => {
    // 只有当当前悬停的组仍然是这个组时才关闭
    if (hoveredGroupIndex.value === index) {
      hoveredGroupIndex.value = null;
    }
    closeTimers.delete(index);
  }, 300); // 增加到300ms延迟，给用户更多时间移动鼠标
  
  closeTimers.set(index, timer);
};

const handleMenuClick = (menu: Menu) => {
  if (menu.isDeveloping) return;
  if (menu.name && router.hasRoute(menu.name)) {
    router.push({name: menu.name});
  } else if (menu.path) {
    router.push(menu.path);
  }
  // 清除所有定时器并立即关闭
  closeTimers.forEach((timer) => {
    clearTimeout(timer);
  });
  closeTimers.clear();
  hoveredGroupIndex.value = null;
};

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

const handleOpenMenuInNewTab = (menu: Menu) => {
  if (menu.isDeveloping) return;
  
  let url = '';
  if (menu.name && router.hasRoute(menu.name)) {
    // 使用路由名称构建 URL
    const route = router.resolve({ name: menu.name });
    url = route.href;
  } else if (menu.path) {
    url = menu.path;
  }
  
  if (url) {
    // 如果是相对路径，转换为绝对路径
    if (url.startsWith('/')) {
      url = window.location.origin + url;
    } else if (!url.startsWith('http')) {
      url = window.location.origin + '/' + url;
    }
    window.open(url, '_blank');
  }
};

const formatGroupLabel = (label: string | undefined): string => {
  if (!label) return '';
  // 如果标签以"管理"结尾，去掉最后两个字
  if (label.endsWith('管理')) {
    return label.slice(0, -2);
  }

  if (label.endsWith('管理')) {
    return label.slice(0, -2);
  }
  return label;
};
</script>

<style>
@reference "tailwindcss";
@import "animate.css";

.top-menu-bar-layout {
  @apply h-full w-full flex flex-col;
}

.top-menu-bar {
  @apply bg-gray-900 text-white h-10 flex items-center justify-between px-2 flex-shrink-0;
}

.top-menu-bar-content {
  @apply flex items-center  flex-1 ;
}

.top-menu-bar-group {
  @apply relative;
}

.top-menu-bar-item {
  @apply flex items-center px-3 py-1 rounded cursor-pointer hover:bg-gray-700 transition-colors text-sm;
}

.top-menu-bar-dropdown {
  @apply absolute top-full left-0 bg-gray-800 border border-gray-700 rounded shadow-lg;
  @apply min-w-54 py-1 z-50;
  margin-top: 2px; /* 移除间隙，让菜单组和下拉菜单紧密连接 */
  /* 添加一个小的向上延伸区域，确保鼠标移动时不会触发 mouseleave */
  &::before {
    content: '';
    @apply absolute -top-1 left-0 right-0 h-1;
  }
}

.top-menu-bar-dropdown-item {
  @apply flex items-center px-3 py-2 cursor-pointer hover:bg-gray-700 transition-colors text-sm;
}

.top-menu-bar-dropdown-item-icon {
  @apply ml-2 p-1 rounded  group-hover:opacity-100 transition-opacity;
  @apply hover:bg-gray-600 text-gray-300 hover:text-white;
  @apply flex items-center justify-center;
}

.top-menu-bar-dropdown-item.is-disabled {
  @apply opacity-50 cursor-not-allowed;
}

.top-menu-bar-dropdown-item.is-active {
  @apply bg-blue-600 hover:bg-blue-700;
}

.top-menu-bar-extra {
  @apply flex items-center;
}

.top-menu-bar-body {
  @apply h-full box-border grow flex flex-col relative overflow-auto;
}

.top-menu-bar-view-container {
  @apply flex flex-col h-full overflow-hidden bg-white;

  &.is-full {
    @apply absolute left-0 top-0 w-full h-full bg-gray-50 z-10;
    animation: top-menu-bar-view-zoomIn 150ms;
  }
}

@keyframes top-menu-bar-view-zoomIn {
  from {
    transform: scale3d(0.98, 0.98, 0.98);
  }
}

.top-menu-bar-view-header {
  @apply relative items-center h-10 text-sm flex  border-gray-200 overflow-hidden bg-gray-200 border-b border-b-gray-300;
}

.top-menu-bar-view-content {
  @apply grow relative overflow-auto;
}


</style>
