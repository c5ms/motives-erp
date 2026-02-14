<template>
  <div :class="{'rich-cell-box':border}">
    <div class="font-semibold flex space-x-2 items-center">
      <app-tag v-if="showBizType" plain>加工厂</app-tag>
      <span>{{ props.factory?.shortName }}</span>
    </div>
    <div class="text-xs text-gray-500">
      <span>{{ props.factory?.code }}</span>
    </div>
    <div class="text-xs text-gray-500">
      <span>{{ props.factory?.name }}</span>
    </div>
  </div>
</template>

<script lang="ts" setup>
import type FactoryVo from "@/application/model/vo/FactoryVo.ts";
import AppTag from "@/framework/component/AppTag.vue";

const props = defineProps<{
  factory?: FactoryVo;
  border?: boolean;
  showBizType?: boolean;
}>();
</script>

