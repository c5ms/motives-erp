<template>
  <div class="size-full space-y-2 rounded flex flex-col justify-between">
    <div class="flex-1 min-w-0 space-y-1 text-sm">
      <div class="flex items-center">
        <span class="text-gray-500 w-18 shrink-0">款号：</span>
        <span class="font-medium text-gray-800 truncate">{{ style?.styleNo ?? '-' }}</span>
      </div>
      <div class="flex items-center">
        <span class="text-gray-500 w-18 shrink-0">款名：</span>
        <span class="font-medium text-gray-800 truncate">{{ style?.styleName ?? '-' }}</span>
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
      <el-image v-if="imageUrl" fit="cover" :src="imageUrl"/>
      <el-image v-else fit="cover" src="https://pica.zhimg.com/v2-65f40967151b99f8e303b6a91b026104_r.jpg"/>
    </div>
  </div>
</template>

<script lang="ts" setup>
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import type { CustomerDto } from "@/application/model/dto/CustomerDto.ts";
import type {StyleDto} from "@/application/model/dto/StyleDto.ts";

defineProps<{
  style?: Partial<StyleDto>;
  imageUrl?: string;
}>()
</script>
