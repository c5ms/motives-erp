<template>
  <div class="space-y-0.5">
    <div class="flex font-semibold items-center space-x-2">
      <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="props.material?.category" plain/>
      <div class="font-semibold">{{ props.material?.name }}</div>
      <div class="font-semibold">#{{ props.material?.id }}</div>
    </div>
    <div class="text-xs text-orange-500">
      价格：
      {{ props.material?.purchasePrice }}
      {{ bizDictionary.Currency.findLabel(props.material?.purchaseCurrency!) }}
      /
      {{ bizDictionary.MaterialUnit.findLabel(props.material?.purchaseUnit!) }}
      =
      {{ props.material?.conversionRate }}
      {{ bizDictionary.MaterialUnit.findLabel(props.material?.baseUnit!) }}
    </div>
    <div v-if="props.showComposition" class="text-xs text-gray-500">成分：{{ props.material?.composition }}</div>
    <div v-if="props.materialColor || props.materialSize " class="text-xs  space-x-2">
      <template v-if="props.materialColor">
        <span class="text-gray-500">颜色：</span>
        <span>{{ props.materialColor }}</span>
      </template>
      <template v-if="props.materialColor">
        <span class="text-gray-500">尺码：</span>
        <span>{{ props.materialSize }}</span>
      </template>
    </div>
  </div>
</template>

<script lang="ts" setup>
import type MaterialVo from "@/application/model/vo/MaterialVo.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";

const props = defineProps<{
  material?: MaterialVo;
  showComposition?: boolean
  materialColor?: string;
  materialSize?: string;
}>();
</script>

