<template>
  <div v-loading="isLoading" class="app-panel" :class="{'is-full':isFullScreen, 'is-collapsed':isCollapsed}" element-loading-text="正在加载数据...">
    <div class="app-panel-container" :class="{'is-full':isFullScreen, 'is-collapsed':isCollapsed}">
      <div class="app-panel-header" v-if="shouldShowHeader">
        <div class="app-panel-title">
          <app-icon color="var(--el-color-primary)" v-if="props.icon" :icon="props.icon"/>
          <span v-if="props.title && !slots.title">{{ props.title }}</span>
          <span v-if="props.description && !slots.title" class="text-xs">{{ props.description }}</span>
          <slot v-if="slots.title" name="title"/>
        </div>
        <div class="app-panel-buttons" @dblclick.prevent.stop>
          <slot name="buttons"/>
          <template v-if="props.allowCollapse">
            <div class="w-2 inline-block cursor-pointer"></div>
            <el-button type="primary" link :icon="Up" @click="handleCollapse" title="展开" v-if="isCollapsed"/>
            <el-button type="primary" link :icon="Down" @click="handleCollapse" title="收缩" v-if="!isCollapsed"/>
          </template>
          <template v-if="props.allowMaximize">
            <div class="w-2 inline-block  cursor-pointer"></div>
            <el-button type="primary" link :icon="FullScreen" @click="handleFull" title="全屏" v-if="!isFullScreen"/>
            <el-button type="primary" link :icon="OverallReduction" @click="handleFull" title="还原" v-if="isFullScreen"/>
          </template>
        </div>
      </div>
      <div class="app-panel-body">
        <slot name="default"/>
      </div>
      <div class="app-panel-footer" v-if="shouldShowFooter && !isCollapsed">
        <slot name="footer"/>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>

import {type Component, computed, type PropType, ref, watch} from 'vue'
import AppIcon from "@/framework/component/AppIcon.vue";
import {Down, FullScreen, OverallReduction, Up} from "@icon-park/vue-next";
import AppBlock from "@/framework/component/AppBlock.vue";

const slots = defineSlots<{
  default: () => any,
  title: () => any,
  buttons?: () => any,
  footer?: () => any,
}>()


const props = defineProps({
  maximizable: {type: Boolean, default: false},
  title: {type: String},
  description: {type: String},
  allowMaximize: {type: Boolean, default: true},
  allowCollapse: {type: Boolean, default: false},
  collapsed: {type: Boolean, default: false},
  icon: {type: Object as PropType<Component>, default: undefined},
  isLoading: {type: Boolean, default: false},
})

const isFullScreen = ref(false)
const isCollapsed = ref(props.collapsed)

const shouldShowHeader = computed(() => {
  return slots.buttons || props.title || props.icon || slots.title || props.allowMaximize || props.allowCollapse
})

const shouldShowFooter = computed(() => {
  return slots.footer
})


const handleFull = () => {
  isFullScreen.value = !isFullScreen.value
}

const handleCollapse = () => {
  isCollapsed.value = !isCollapsed.value
}

// 监听props.collapsed的变化
watch(() => props.collapsed, (newValue) => {
  isCollapsed.value = newValue
})


</script>

<style>
@reference "tailwindcss";

@keyframes app-panel-zoomIn {
  from {
    transform: scale3d(0.98, 0.98, 0.98);
  }
}

@keyframes app-panel-collapse {
  from {
    max-height: 100%;
  }
  to {
    max-height: 0;
  }
}

@keyframes app-panel-expand {
  from {
    max-height: 0;
  }
  to {
    max-height: 100%;
  }
}

.app-panel {
  @apply overflow-hidden  bg-white rounded  border border-gray-200;

  &.is-full {
    @apply absolute left-0 top-0 w-full h-full z-50 bg-white p-2 border-0;
    animation: app-panel-zoomIn 150ms;
  }
}

.app-panel-container {
  @apply flex flex-col size-full;

  &.is-full {
    @apply rounded  overflow-hidden border border-gray-300 h-full;
  }

  &.is-collapsed {
    .app-panel-body,
    .app-panel-footer {
      @apply h-1;
    }
  }
}

.app-panel-header {
  @apply flex justify-between items-center border-b border-b-gray-100  bg-gray-50;
}

.app-panel-title {
  @apply flex space-x-1 items-center p-1 px-2 text-sm font-semibold;
}

.app-panel-buttons {
  @apply p-1 px-2;
}

.app-panel-body {
  @apply p-2 transition-all duration-300 ease-in-out flex-1 overflow-auto;
}

.app-panel-footer {
  @apply bg-stone-50 p-2 border-t border-stone-200;
}


</style>
