<template>
  <el-icon :size="size" :color="color">
    <component :is="icon" />
  </el-icon>
</template>

<script lang="ts" setup>
import type { Component } from 'vue';

interface Props {
  icon: Component;
  size?: number | string;
  color?: string;
}

defineProps<Props>();
</script>
