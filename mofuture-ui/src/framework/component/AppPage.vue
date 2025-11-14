<template>
  <div class="app-pager"
       v-loading="props.isLoading"
       :element-loading-text="props.loadingMessage"
       :class="{'scroll-y':props.scrollY,'animate__animated animate__fadeIn animate__faster':props.animated}">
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
  scrollY: {type: Boolean, default: false},
  loadingMessage: {type: String, default: '服务器连接中...'},
  useScroll: {type: Boolean, default: false},
  animated: {type: Boolean, default: false},
});

</script>

<style>
@import "tailwindcss";

.app-pager {
  @apply size-full relative overflow-auto;

  &.scroll-y {
    @apply overflow-y-scroll;
  }

  /* 设置滚动条的宽度 */

  &::-webkit-scrollbar {
    width: 10px;
    border-left: 1px solid gray;
  }

  /* 设置滚动条滑块的样式 */

  &::-webkit-scrollbar-thumb {
    background: #918888; /* 滑块颜色 */
  }

  /* 设置滚动条滑块的hover效果 */

  &::-webkit-scrollbar-thumb:hover {
    background: #af9b9b; /* 滑块颜色 */
  }

  /* 设置滚动条轨道的样式 */

  &::-webkit-scrollbar-track {
    border-radius: 10px; /* 轨道圆角 */
  }


}

</style>
