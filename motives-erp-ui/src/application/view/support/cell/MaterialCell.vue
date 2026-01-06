<template>
  <div class="h-[5em]">
    <div class="flex items-center space-x-2">
      <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="props.material?.category" plain/>
      <div class="font-semibold">{{ props.material?.name }}</div>
      <div class="font-semibold">
        {{ props.material?.supplierProductNo }}
      </div>
    </div>
    <div class="text-xs text-orange-500">
      价格：
      {{ props.material?.purchasePrice }}
      {{bizDictionary.Currency.findLabel(props.material?.purchaseCurrency!)}}
      /
      {{ bizDictionary.MaterialUnit.findLabel(props.material?.purchaseUnit!)}}
      =
      {{ props.material?.conversionRate}}
      {{ bizDictionary.MaterialUnit.findLabel(props.material?.baseUnit!)}}
    </div>
    <div class="text-xs text-gray-500" v-if="props.showComposition">成分：{{ props.material?.composition }}</div>
    <div class="text-xs text-gray-500" v-if="props.showColorAndSize && (props.materialColor || props.materialSize)">色码：<span>{{ props.materialColor }}</span> / <span>{{ props.materialSize }}</span></div>
  </div>
</template>

<script setup lang="ts">
import type MaterialVo from "@/application/model/vo/MaterialVo.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";

const props = defineProps<{
  material?: MaterialVo;
  showComposition?: boolean
  showColorAndSize?: boolean
  materialColor?: string;
  materialSize?: string;
}>();
</script>

