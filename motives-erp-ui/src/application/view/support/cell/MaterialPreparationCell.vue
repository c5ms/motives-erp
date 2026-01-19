<template>
  <div :class="{'rich-cell-box':border}">
    <div class="font-semibold">
      <app-tag plain>备料单</app-tag>
      <span>{{ props.preparation?.no }}</span>
    </div>
    <div class="grid grid-cols-2">
      <div class="text-xs text-gray-800 font-semibold">
        <span>原因：</span>
        <app-dict-render :dictionary="SysDictionary.MaterialPreparationPurpose" :value="props.preparation?.purpose" plain/>
      </div>
      <div class="text-xs text-gray-800 font-semibold">
        <span>类型：</span>
        <span>{{ sysDictionary.MaterialCategory.findLabel(props.preparation?.category!) || '-' }}</span>
      </div>
      <div class="text-xs text-gray-500">
        <span>款号：</span>
        <span>{{ props.preparation?.styleNo || '-' }}</span>
      </div>
      <div class="text-xs text-gray-500">
        <span>季节：</span>
        <span>{{ props.preparation?.season || '-' }}</span>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import type MaterialPreparationDto from "@/application/model/dto/MaterialPreparationDto.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import sysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";

const props = defineProps<{
  preparation?: MaterialPreparationDto;
  showBizType?: boolean;
  border?: boolean;
}>();
</script>
