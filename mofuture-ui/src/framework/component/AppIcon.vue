<template>
  <el-icon :color="color">
    <component :is="props.icon"
               :size="props.size"
               :fill="props.fill"
               :strokeLinecap="props.strokeLinecap"
               :strokeLinejoin="props.strokeLinejoin"
               :strokeWidth="props.strokeWidth"
               :theme="props.theme"/>
  </el-icon>
</template>

<script lang="ts" setup>
import type {IIconBase, StrokeLinecap, StrokeLinejoin, Theme} from "@icon-park/vue-next/lib/runtime"
import type {Component} from "vue";

interface Props extends IIconBase {
  size?: string,
  color?: string,
  icon: Component,
  strokeWidth?: number;
  strokeLinecap?: StrokeLinecap;
  strokeLinejoin?: StrokeLinejoin;
  theme?: Theme;
  fill?: string | string[];
}

const props = defineProps<Props>()

</script>

<style>
@import "tailwindcss";

</style>
