<template>
  <div class="size-full" v-loading="props.isLoading" element-loading-text="服务器连接中...">
      <template v-if="props.isError">
        <slot name="error">
          <div class="size-full flex items-center justify-center p-8">
            <el-result title="系统错误" sub-title="系统错误，请稍后再试。" icon="error"/>
          </div>
        </slot>
      </template>
      <template v-else-if="props.isReady">
        <el-scrollbar v-if="useScrollbar" class="size-full">
          <slot/>
        </el-scrollbar>
        <div v-else class="size-full">
          <slot/>
        </div>
      </template>
  </div>
</template>

<script lang="ts" setup>

const props = defineProps({
  isError: {type: Boolean, default: false},
  isLoading: {type: Boolean, default: false},
  isReady: {type: Boolean, default: true},
  useScrollbar: {type: Boolean, default: false},
});

</script>
