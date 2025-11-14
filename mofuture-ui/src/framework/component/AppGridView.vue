<template>
  <div class="app-grid">

    <div v-if="$slots.form && props.showQueryForm" class="app-grid__params">
      <form @keydown.enter.prevent.stop="handleQuery">
        <slot name="form"/>
      </form>
    </div>

    <div class="app-grid__body">

      <div class="app-grid__toolbar">
        <div>
          <span v-if="!$slots.title">{{ title }}</span>
          <slot v-if="$slots.title" name="title"/>
        </div>

        <div class="flex justify-center">
          <slot name="buttons"/>
        </div>
      </div>

      <div class="app-grid__data" v-loading="props.grid.isLoading">
        <div class="app-grid__data-container">
          <slot v-if="!props.grid.isEmpty" name="data"/>
          <el-empty v-if="props.grid.isEmpty" description="暂无数据"/>
        </div>
      </div>

      <div class="app-grid__footer" v-if="$slots.tools || pagination">
        <div class="app-grid__tools">
          <slot name="tools"/>
        </div>
        <div v-if="pagination" class="app-grid__pager">
          <el-pagination v-model:currentPage="props.grid.page.curr"
                         v-model:pageSize="props.grid.page.size"
                         background
                         teleported
                         @change="emits('query')"
                         :layout="'prev, pager, next, sizes, total'"
                         :total="props.grid.total || 0"/>
        </div>
      </div>

    </div>

  </div>
</template>

<script lang="ts" setup>
import {UseDataGrid} from "@/framework/util/useDataGrid.ts";
import {computed, provide, watch} from "vue";

const props = withDefaults(defineProps<{
  title?: string
  grid: UseDataGrid<any>,
  queryFormLabelWidth?: string
  showQueryForm?: boolean
  showToolbar?: boolean
  pagination?: boolean
}>(), {
  showToolbar: false,
  pagination: false,
})


const emits = defineEmits(['query'])

watch(() => props.grid.changeVersion, (value, oldValue, onCleanup) => {
  if (value !== oldValue) {
    emits('query')
  }
})

const config = computed(oldValue => {
  return {
    paramLabelWidth: props.queryFormLabelWidth
  }
})

const handleQuery = () => {
  emits('query')
}

provide('app-grid-view-config', config)

</script>

<style>
@import "tailwindcss";

.app-grid {
  @apply space-y-1  h-full flex flex-col ;

  .app-grid__body {
    @apply flex flex-col;
  }

  .app-grid__data {
    @apply grow relative;
  }

  .app-grid__data-container {
    @apply absolute h-full w-full  overflow-auto;
  }

}

.app-grid__params {
  @apply bg-gray-50 rounded-lg p-2  border border-gray-200;
}

.app-grid__body {
  @apply grow bg-white overflow-hidden  rounded-lg  border border-gray-200;
}

.app-grid__toolbar {
  @apply bg-gray-50 p-2 flex  justify-between items-center  border-b border-gray-200;
}

.app-grid__data-container {
  @apply h-full relative p-1 ;
}

.app-grid__footer {
  @apply flex  justify-between items-center border-t border-t-gray-300 p-1;
  @apply overflow-hidden;
}

.app-grid__pager {
  @apply p-1;
}

.app-grid__tools {
  @apply p-1;
}


</style>
