<template>
  <div :class="{'rich-cell-box': border}">
    <div class="font-semibold">
      <span>{{ props.style?.styleNo }}</span>
    </div>
    <div class="text-xs text-gray-500">
      <span>季节：</span>
      <span>{{ props.style?.styleSeason || '-' }}</span>
    </div>
    <div class="text-xs text-gray-500">
      <span>年份：</span>
      <span>{{ props.style?.styleYear || '-' }}</span>
    </div>
  </div>
</template>

<script lang="ts" setup>
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

const props = defineProps<{
  style?: Partial<StyleDto>;
  border?: boolean;
}>();
</script>
