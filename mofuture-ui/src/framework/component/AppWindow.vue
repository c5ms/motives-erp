<template>
  <el-dialog v-model="visible"
             append-to-body
             destroy-on-close
             close-on-press-escape
             :show-close="false"
             @closed="onClosed"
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
              <el-button link :icon="OverallReduction" @click="handleFull" v-if="state.full"/>
              <el-button link :icon="Close" @click="onClosed"/>
            </div>
          </div>
          <div class="app-window--body" @drag.prevent.stop>
            <slot/>
          </div>
        </div>
      </div>
    </div>
  </el-dialog>

</template>

<script lang="ts" setup>

import {type Component, computed, reactive} from "vue";
import {Close, FullScreen, OverallReduction} from "@icon-park/vue-next";
import AppIcon from "@/framework/component/AppIcon.vue";

const visible = defineModel();

interface Props {
  icon?: Component
  title?: string
  height?: string
  width?: string
}

const props = withDefaults(defineProps<Props>(), {
  height: '90%',
  width: '90%'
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

const onClosed = () => {
  emits('close')
  // visible.value = false
  state.full = false;
}

const onOpened = () => {
  emits('open')
}

const handleFull = () => {
  state.full = !state.full;
}

</script>

<style>
@import "tailwindcss";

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
  @apply grow overflow-auto bg-white relative;
}
</style>
