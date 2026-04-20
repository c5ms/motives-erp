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
            <span>{{ group.label }}</span>
          </div>
          <div v-if="hoveredGroupIndex === groupIndex && group.children"
               class="top-menu-bar-dropdown"
               @mouseenter="handleGroupEnter(groupIndex)"
               @mouseleave="handleGroupLeave(groupIndex)">
            <div v-for="menu in group.children" :key="menu.name || menu.path"
                 class="top-menu-bar-dropdown-item"
                 :class="{ 'is-disabled': menu.isDeveloping || menu.isForbidden,'is-active': route.name === menu.name  }"
                 @click="handleMenuClick(menu)"
                 @mousedown.ctrl.stop.prevent="handleOpenMenuInNewTab(menu)">
              <app-icon :icon="Link" class="mr-2"/>
              <span class="flex-1">{{ menu.label }}</span>
              <span v-if="menu.isForbidden" class="text-xs text-gray-400 ">未授权</span>
              <span v-else-if="menu.isDeveloping" class="text-xs text-gray-400 ">开发中</span>
              <el-button
                link
                type="primary"
                class="top-menu-bar-dropdown-item-icon"
                @click.stop="handleOpenMenuInNewTab(menu)"
                title="在新标签页中打开">
                <app-icon :icon="Share" size="0.9em"/>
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
      <router-view v-slot="{ Component }" v-if="!isRefreshing  && !isForbidden" :key="route.name">
        <component :is="Component"/>
      </router-view>
      <el-result icon="warning" v-if="isForbidden" title="未授权" sub-title="您无权访问">
      </el-result>
    </div>
  </div>
</template>

<script lang="ts" setup>
import {computed, nextTick, provide, ref, watch} from "vue";
import AppIcon from "@/framework/component/AppIcon.vue";
import {useRoute, useRouter} from "vue-router";
import {Link, Paperclip, Share} from "@element-plus/icons-vue";
import type Menu from "@/framework/util/Menu.ts";
import type {UserDetails} from "@/framework/util/Security.ts";

const router = useRouter();
const route = useRoute();


withDefaults(defineProps<{
  menus: Array<Menu>,
  userDetails: UserDetails,
}>(), {});

const hoveredGroupIndex = ref<number | null>(null);
const isRefreshing = ref(false);
const closeTimers = new Map<number, ReturnType<typeof setTimeout>>();
const isForbidden = computed(() => (route.meta.menu as Menu)?.isForbidden);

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
  if (menu.isForbidden) return;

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

const handleOpenMenuInNewTab = (menu: Menu) => {
  if (menu.isDeveloping) return;
  if (menu.isForbidden) return;
  let url = '';
  if (menu.name && router.hasRoute(menu.name)) {
    // 使用路由名称构建 URL
    const route = router.resolve({name: menu.name});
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

window.document.body.addEventListener('refresh_app_page', () => {
  isRefreshing.value = true;
  nextTick(() => {
    isRefreshing.value = false;
  })
})


</script>

<style>
@reference "tailwindcss";

.top-menu-bar-layout {
  @apply h-full w-full flex flex-col;
}

.top-menu-bar {
  @apply bg-gray-900 text-white h-10 flex items-center justify-between px-2 ;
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


</style>
