<template>
  <div class="app-pager"
       v-loading="props.isLoading"
       :element-loading-text="props.loadingMessage"
       :class="{'animate__animated animate__fadeIn animate__faster':props.animated}">
    <template v-if="props.isError">
      <el-result title="系统错误" sub-title="系统错误，请稍后再试。" icon="error"/>
    </template>
    <template v-else>
      <template v-if="props.useScroll">
        <el-scrollbar>
          <slot/>
        </el-scrollbar>
      </template>
      <template v-else>
        <slot/>
      </template>
    </template>
  </div>
</template>


<script lang="ts" setup>
const props = defineProps({
  isError: {type: Boolean, default: false},
  isLoading: {type: Boolean, default: false},
  loadingMessage: {type: String, default: '服务器连接中...'},
  useScroll: {type: Boolean, default: false},
  animated: {type: Boolean, default: false},
});

</script>

<style>
@reference "tailwindcss";

.app-pager {
  @apply size-full relative overflow-auto ;
}

</style>
