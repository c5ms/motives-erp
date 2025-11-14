<script setup lang="ts">

import type Message from "@/framework/util/Message.ts";
import {format} from "timeago.js";
import {computed} from "vue";

const props = defineProps<{
  msg?: Message | null
}>()


const formatHappenTime = () => {
  return format(props.msg?.time || new Date(), 'zh_CN', {minInterval: 1000})
}

const classes = computed(() => {
  return {
    'is-success': props.msg?.type === 'success',
    'is-error': props.msg?.type === 'error',
    'is-warning': props.msg?.type === 'warning'
  }
})

</script>

<template>
  <div class="app-editor-view__logs">
    <div class="app-editor-view__logs-container">
      <template v-if="msg" :key="msg.id">
        <transition name="app-editor-view__log-show" mode="out-in" appear>
          <div class="app-editor-view__log-line" :key="msg.id" :class="classes">
            <div class="app-editor-view__log-content" :key="msg.id">
              <div class="app-editor-view__log-time">
                <span>{{ formatHappenTime() }}</span>
              </div>
              <div class="app-editor-view__log-message">
                <div class="app-editor-view__log-text">
                  {{ msg.message }}
                </div>
              </div>
              <div class="app-editor-view__log-errors">
                <span v-for="e in msg.validationErrors">&nbsp;{{ e }}&nbsp;</span>
              </div>
            </div>
          </div>
        </transition>
      </template>
      <template v-if="!msg">
        <div class="app-editor-view__log-line">您还没有执行任何操作</div>
      </template>
    </div>
  </div>
</template>

<style>
@import "tailwindcss";

.app-editor-view__logs {
  @apply text-sm p-2 bg-gray-100 border-t border-t-gray-200 overflow-hidden ;
}

.app-editor-view__logs-container {
  @apply w-full;
}

.app-editor-view__log-line {
  @apply text-gray-800 font-medium;
}

.app-editor-view__log-line.is-error {
  @apply text-red-700;
}

.app-editor-view__log-line.is-success {
  @apply text-emerald-700;
}

.app-editor-view__log-line.is-warning {
  @apply text-yellow-700;
}

.app-editor-view__log-line.is-info {
  @apply text-gray-700;
}

.app-editor-view__log-content {
  @apply w-full flex justify-center items-center space-x-1;
}

.app-editor-view__log-time {
  @apply pl-1 font-bold;
}

.app-editor-view__log-message {
  @apply grow truncate overflow-hidden cursor-default;
}

.app-editor-view__log-text {
  @apply space-x-1 flex items-center;
}

.app-editor-view__log-errors {
  @apply text-yellow-800;
}


@keyframes app-editor-view__log-slide-in {
  from {
    transform: translateY(-100%);
  }
  to {
    transform: translateY(0);
  }
}

@keyframes app-editor-view__log-slide-out {
  from {
  }
  to {
    transform: translateY(100%);
  }
}

.app-editor-view__log-show-enter-active {
  animation: app-editor-view__log-slide-in 0.1s linear;
}

.app-editor-view__log-show-leave-active {
  animation: app-editor-view__log-slide-out 0.1s linear;
}
</style>
