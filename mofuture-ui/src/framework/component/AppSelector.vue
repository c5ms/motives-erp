<template>
  <div class="app-selector el-input--small" :class="classes">
    <div class="app-selector-container">
      <div class="app-selector-display" :class="classes">
        <div class="absolute w-full px-2 inline-block truncate" v-if="!props.selector.isLoading">
          <slot name="label" v-if="selector.data"/>
        </div>
        <span class="text-xs text-gray-500" v-if="props.selector.isLoading">数据载入中...</span>
      </div>
      <div v-if="!disabled" class="flex">
        <div class="app-selector-button clear" @click="clearValue" v-if="props.selector.data">
          <el-icon>
            <Close/>
          </el-icon>
        </div>
        <div class="app-selector-button query" @click="showDialog">
          <el-icon>
            <Search/>
          </el-icon>
        </div>
      </div>
    </div>
    <el-drawer v-model="selector.isOpening" @opened="onOpened" :title="props.title" :size="props.size" append-to-body :with-header="false" destroy-on-close lock-scroll>
      <slot name="data"/>
    </el-drawer>
  </div>
</template>


<script setup lang="ts">

import {Close, Search} from "@icon-park/vue-next";
import type {UseDataSelector} from "@/framework/util/useDataSelector.ts";
import {computed} from "vue";

interface Props {
  title?: string
  size?: string,
  selector: UseDataSelector<any>
  disabled?: boolean
}

const emits = defineEmits(['clear', 'opened'])

const props = withDefaults(defineProps<Props>(),
  {
    title: '请选择',
    size: '50%'
  }
)

const selector = props.selector

const showDialog = () => {
  selector.showDialog()
}

const clearValue = () => {
  selector.clear();
  emits('clear')
}

const classes = computed(() => {
  return {
    'is-disabled': props.disabled
  }
})

const onOpened = () => {
  setTimeout(() => {
    emits('opened')
  }, 75)
}

</script>

<style>
@import "tailwindcss";

.app-selector {
  @apply w-full;

  &.is-disabled {
    @apply bg-stone-50;
  }
}

.app-selector-container {
  @apply flex bg-white border border-gray-300 overflow-hidden rounded-md justify-center items-center box-border transition-all duration-200;

}

.app-selector-display {
  @apply grow relative overflow-hidden;
  height: var(--el-input-inner-height);
  line-height: var(--el-input-inner-height);

  &.is-disabled {
    @apply bg-stone-50 text-gray-400;
  }
}

.app-selector-button {
  @apply px-2 flex justify-center items-center cursor-pointer transition-all duration-200;
  height: var(--el-input-inner-height);
  line-height: var(--el-input-inner-height);

  &.clear {
    @apply opacity-0 hover:opacity-100 hover:bg-red-50 hover:text-red-500;
  }

  &.query {
    @apply bg-stone-100 hover:bg-blue-50 hover:text-blue-500 border-l border-l-gray-300;
  }
}

</style>
