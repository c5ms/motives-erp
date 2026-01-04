<template>
  <div class="h-[5em]">
    <div class="flex items-center space-x-2">
      <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="props.material?.category" plain/>
      <div class="font-semibold">{{ props.material?.name }}</div>
    </div>
    <div class="text-xs text-gray-500">品号：{{ props.material?.supplierProductNo }}</div>
<!--    <div class="text-xs text-gray-500">开票：{{ props.material?.invoiceName }}</div>-->
    <div class="text-xs text-gray-500" v-if="props.showComposition">成分：{{ props.material?.composition }}</div>
    <div class="text-xs text-gray-500" v-if="props.showColorAndSize && (props.materialColor || props.materialSize)">规格：<span>{{ props.materialColor }}</span> / <span>{{ props.materialSize }}</span></div>
  </div>
</template>

<script setup lang="ts">
import type MaterialVo from "@/application/model/vo/MaterialVo.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";

const props = defineProps<{
  material?: MaterialVo;
  showComposition?: boolean
  showColorAndSize?: boolean
  materialColor?: string;
  materialSize?: string;
}>();
</script>

