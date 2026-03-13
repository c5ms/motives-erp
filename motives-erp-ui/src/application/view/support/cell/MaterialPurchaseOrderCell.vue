<template>
  <div :class="{'rich-cell-box':border}" class="space-y-1">
    <div class="font-semibold space-x-1">
      <app-tag plain>备料采购</app-tag>
      <span>{{ props.order?.no }}</span>
    </div>
    <div class="grid grid-cols-2">
      <div class="text-xs text-gray-500 ">
        <span>类型：</span>
        <span>{{ sysDictionary.MaterialCategory.findLabel(props.order?.category!) || '-' }}</span>
      </div>
      <div class="text-xs text-gray-500">
        <span>原因：</span>
        <span>{{ sysDictionary.MaterialPurchaseOrderPurpose.findLabel(props.order?.purpose!) || '-' }}</span>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import sysDictionary from "@/application/dictionary/SysDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";
import type {MaterialPurchaseOrderDto} from "@/application/model/dto/MaterialPurchaseOrderDto.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";

const props = defineProps<{
  order?: Partial<MaterialPurchaseOrderDto>;
  showBizType?: boolean;
  border?: boolean;
}>();
</script>
