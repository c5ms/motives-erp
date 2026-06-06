<template>
  <div class="size-full space-y-2 rounded flex flex-col justify-between">
    <div class="flex-1 min-w-0 space-y-1 text-sm">
      <div class="flex items-center">
        <span class="text-gray-500 w-18 shrink-0">大货款号：</span>
        <span class="font-medium text-gray-800 truncate">{{ style?.bulkStyleNo ?? '-' }}</span>
      </div>
      <div v-if="style?.devStyleNo" class="flex items-center">
        <span class="text-gray-500 w-18 shrink-0">开发款号：</span>
        <span class="font-medium text-gray-800 truncate">{{ style?.devStyleNo ?? '-' }}</span>
      </div>
      <div class="flex items-center">
        <span class="text-gray-500 w-18 shrink-0">款名：</span>
        <span class="font-medium text-gray-800 truncate">{{ style?.styleName ?? '-' }}</span>
      </div>
      <div v-if="style?.productNameCn" class="flex items-center">
        <span class="text-gray-500 w-18 shrink-0">品名（中）：</span>
        <span class="font-medium text-gray-800 truncate">{{ style?.productNameCn ?? '-' }}</span>
      </div>
      <div v-if="style?.productNameEn" class="flex items-center">
        <span class="text-gray-500 w-18 shrink-0">品名（英）：</span>
        <span class="font-medium text-gray-800 truncate">{{ style?.productNameEn ?? '-' }}</span>
      </div>
      <div class="flex items-center">
        <span class="text-gray-500 w-18 shrink-0">季节：</span>
        <span class="font-medium text-gray-800 truncate">{{ style?.styleSeason ?? '-' }}</span>
      </div>
      <div class="flex items-center">
        <span class="text-gray-500 w-18 shrink-0">年份：</span>
        <span class="font-medium text-gray-800 truncate">{{ style?.styleYear ?? '-' }}</span>
      </div>
      <div v-if="style?.garmentUnit" class="flex items-center">
        <span class="text-gray-500 w-18 shrink-0">成衣单位：</span>
        <span class="font-medium text-gray-800 truncate">{{ bizDictionary.GarmentUnit.findLabel(style.garmentUnit) }}</span>
      </div>
      <div v-if="style?.styleDescription" class="flex items-start">
        <span class="text-gray-500 w-18 shrink-0">款式描述：</span>
        <span class="text-gray-800 line-clamp-2">{{ style.styleDescription }}</span>
      </div>
    </div>
    <div class="w-50 text-center border border-gray-200 bg-gray-100 flex items-center justify-center overflow-hidden rounded">
      <el-image v-if="styleImageUrl" fit="cover" :src="styleImageUrl" />
      <div v-else class="w-full h-32 flex items-center justify-center text-gray-400 text-xs">暂无款式图片</div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed } from 'vue';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import sysFileApi from '@/application/api/sysFileApi.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

const props = defineProps<{
  style?: Partial<StyleDto>;
}>();

const styleImageUrl = computed(() => {
  const id = props.style?.styleImageFileId ?? props.style?.styleImageFile?.id;
  return id ? sysFileApi.getPreviewUrl(id) : '';
});
</script>
