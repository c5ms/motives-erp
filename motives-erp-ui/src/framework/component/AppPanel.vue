<template>
  <div
    v-loading="isLoading"
    class="app-panel"
    :class="{
      'is-full': isFullScreen,
      'app-panel-interactive': props.interactive,
    }"
    element-loading-text="正在加载数据..."
    @click="handleRootClick"
  >
    <div class="app-panel-container" :class="{ 'is-full': isFullScreen }">
      <div
        v-if="shouldShowHeader"
        class="app-panel-header"
        :class="{
          'app-panel-header-collapsible': props.allowCollapse,
          'app-panel-header-expanded': !isCollapsed,
        }"
      >
        <div class="app-panel-title">
          <app-icon color="var(--el-color-primary)" v-if="props.icon" :icon="props.icon" />
          <span v-if="props.title && !slots.title">{{ props.title }}</span>
          <slot v-if="slots.title" name="title" />
        </div>
        <div class="app-panel-buttons" @click.stop>
          <slot name="buttons" />
          <template v-if="props.allowMaximize">
            <div class="w-2 inline-block" />
            <el-button type="primary" link :icon="FullScreen" title="全屏" @click="handleFull" v-if="!isFullScreen" />
            <el-button type="primary" link :icon="Aim" title="还原" @click="handleFull" v-if="isFullScreen" />
          </template>
          <el-button v-if="props.allowCollapse" class="app-panel-chevron" :class="{ expanded: !isCollapsed }" :icon="ArrowDown" link @click="props.allowCollapse && handleCollapse()" />
        </div>
      </div>
      <div v-show="!props.allowCollapse || !isCollapsed" class="app-panel-body">
        <slot name="default" />
      </div>
      <div v-if="shouldShowFooter && (!props.allowCollapse || !isCollapsed)" class="app-panel-footer">
        <slot name="footer" />
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { type Component, computed, type PropType, ref, watch } from 'vue';
import AppIcon from '@/framework/component/AppIcon.vue';
import { Aim, ArrowDown, FullScreen } from '@element-plus/icons-vue';
import AppBlock from '@/framework/component/AppBlock.vue';

const slots = defineSlots<{
  default: () => any;
  title: () => any;
  buttons?: () => any;
  footer?: () => any;
}>();

const props = defineProps({
  maximizable: { type: Boolean, default: false },
  title: { type: String },
  allowMaximize: { type: Boolean, default: false },
  allowCollapse: { type: Boolean, default: false },
  collapsed: { type: Boolean, default: false },
  icon: { type: Object as PropType<Component>, default: undefined },
  isLoading: { type: Boolean, default: false },
  interactive: { type: Boolean, default: false },
});

const emit = defineEmits<{ click: [] }>();
const handleRootClick = () => {
  if (props.interactive) emit('click');
};

const isFullScreen = ref(false);
const isCollapsed = ref(props.collapsed);

const shouldShowHeader = computed(() => {
  return slots.buttons || props.title || props.icon || slots.title || props.allowMaximize || props.allowCollapse;
});

const shouldShowFooter = computed(() => {
  return slots.footer;
});

const handleFull = () => {
  isFullScreen.value = !isFullScreen.value;
};

const handleCollapse = () => {
  isCollapsed.value = !isCollapsed.value;
};

// 监听props.collapsed的变化
watch(
  () => props.collapsed,
  newValue => {
    isCollapsed.value = newValue;
  },
);
</script>

<style>
@reference "tailwindcss";

@keyframes app-panel-zoomIn {
  from {
    transform: scale3d(0.98, 0.98, 0.98);
  }
}

.app-panel {
  @apply overflow-hidden bg-white rounded border border-gray-200;

  &.is-full {
    @apply absolute left-0 top-0 w-full h-full z-50 bg-white p-2 border-0;
    animation: app-panel-zoomIn 150ms;
  }

  &.app-panel-interactive {
    @apply cursor-pointer border-gray-300 transition-all duration-150;
  }
  &.app-panel-interactive:hover {
    @apply shadow-md border-blue-300;
  }
}

.app-panel-container {
  @apply flex flex-col size-full;

  &.is-full {
    @apply rounded overflow-hidden border border-gray-300 h-full;
  }
}

.app-panel-header {
  @apply flex justify-between items-center bg-gray-50 px-2 py-1 border-b border-b-transparent transition-colors duration-150 h-10;
}
.app-panel-header-expanded {
  @apply border-b-gray-100;
}

.app-panel-header-collapsible {
  @apply cursor-pointer hover:bg-gray-100/80 transition-colors;
}

.app-panel-title {
  @apply flex space-x-1 items-center text-sm font-semibold min-w-0 flex-1;
}

.app-panel-chevron {
  @apply text-gray-400 transition-transform duration-200 shrink-0 ml-1;
}

.app-panel-chevron.expanded {
  transform: rotate(180deg);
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
