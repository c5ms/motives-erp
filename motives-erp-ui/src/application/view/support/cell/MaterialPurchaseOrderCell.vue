<template>
  <div :class="{'rich-cell-box':border}">
    <div class="font-semibold space-x-1">
      <app-tag plain>{{ sysDictionary.MaterialPurchaseOrderPurpose.findLabel(props.order?.purpose!) }}</app-tag>
      <span>{{ props.order?.no }}</span>
    </div>
    <div class="grid grid-cols-2">
      <div class="text-xs text-gray-800 font-semibold">
        <span>类型：</span>
        <span>{{ sysDictionary.MaterialCategory.findLabel(props.order?.category!) || '-' }}</span>
      </div>
      <div class="text-xs text-gray-500">
        <span>款号：</span>
        <span>{{ props.order?.styleNo || '-' }}</span>
      </div>
      <div class="text-xs text-gray-500">
        <span>季节：</span>
        <span>{{ props.order?.season || '-' }}</span>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import sysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";
import type {MaterialPurchaseOrderDto} from "@/application/model/dto/MaterialPurchaseOrderDto.ts";

const props = defineProps<{
  order?: Partial<MaterialPurchaseOrderDto>;
  showBizType?: boolean;
  border?: boolean;
}>();
</script>
