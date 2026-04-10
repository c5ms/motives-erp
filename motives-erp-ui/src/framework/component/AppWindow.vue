<template>
  <el-dialog v-model="visible"
             append-to-body
             destroy-on-close
             close-on-press-escape
             :show-close="false"
             @closed="afterClosed"
             @opened="onOpened"
             header-class="hidden"
             class="p-0 m-0"
             style=" margin: 0;padding: 0;">
    <div class="app-window" v-if="visible">
      <div :style="[wrapStyle]" class="app-window--wrap" ref="$wrap">
        <div class="app-window--content">
          <div class="app-window--head" @dblclick.stop="handleFull">
            <div class="app-window--title">
              <app-icon :icon="props.icon" v-if="props.icon"/>
              <slot name="title"/>
              <span v-if="!$slots.title">{{ props.title }}</span>
            </div>
            <div class="app-window--button">
              <slot name="buttons"/>
              <span class="ml-2 select-none">&nbsp;</span>
              <el-button link :icon="FullScreen" @click="handleFull" v-if="!state.full"/>
              <el-button link :icon="Aim" @click="handleFull" v-if="state.full"/>
              <el-button link :icon="Close" @click="requestClose"/>
            </div>
          </div>
          <div class="app-window--body" @drag.prevent.stop>
            <slot/>
          </div>
          <div v-if="$slots.footer" class="app-window--footer">
            <slot name="footer"/>
          </div>
        </div>
      </div>
    </div>
  </el-dialog>

</template>

<script lang="ts" setup>

import {type Component, computed, reactive} from "vue";
import {Aim, Close, FullScreen} from "@element-plus/icons-vue";
import AppIcon from "@/framework/component/AppIcon.vue";

const visible = defineModel<boolean>({ default: false });

interface Props {
  icon?: Component
  title?: string
  height?: string
  width?: string
}

const props = withDefaults(defineProps<Props>(), {
  height: '90%',
  width: '95%'
})

const emits = defineEmits(['close', 'open'])

const state = reactive({
  full: false
})


const wrapStyle = computed<any>(_ => {
  return {
    maxHeight: '99%',
    maxWidth: '99%',
    height: state.full ? '98%' : props.height,
    width: state.full ? '98%' : props.width
  }
})

const requestClose = () => {
  visible.value = false
}

const afterClosed = () => {
  emits('close')
  state.full = false
}

const onOpened = () => {
  emits('open')
}

const handleFull = () => {
  state.full = !state.full;
}

</script>

<style>
@reference "tailwindcss";

.app-window {
  @apply flex justify-center items-center fixed inset-0  h-screen w-screen;
}

.app-window--wrap {
  @apply relative  duration-150 border rounded-lg border-gray-400 drop-shadow-md  overflow-hidden;
}

.app-window--content {
  @apply w-full h-full flex flex-col  outline-0  bg-white ;
}

.app-window--head {
  @apply flex items-center p-2 cursor-default z-20 border-b border-b-gray-300 bg-gray-200;
}

.app-window--title {
  @apply grow truncate flex items-center space-x-1 text-sm;
}

.app-window--button {
  @apply flex-none flex justify-center items-center;
}

.app-window--body {
  @apply grow min-h-0 overflow-auto bg-white relative;
}

.app-window--footer {
  @apply flex-none flex flex-wrap items-center justify-end gap-2 border-t border-gray-200 bg-gray-50 px-4 py-3;
}
</style>
