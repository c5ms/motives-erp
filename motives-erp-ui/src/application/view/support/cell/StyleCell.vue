<template>
  <div :class="{ 'rich-cell-box': border }">
    <div class="font-semibold">
      <span>{{ props.style?.bulkStyleNo }}</span>
    </div>
    <div class="text-xs text-gray-500 space-x-2 flex flex-wrap">
      <div>
        <span>季节：</span>
        <span class="text-black">{{ props.style?.styleSeason || '-' }}</span>
      </div>
      <div>
        <span>年份：</span>
        <span class="text-black">{{ props.style?.styleYear || '-' }}</span>
      </div>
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
