<template>
  <div :class="{'rich-cell-box':border}">
    <div class="font-semibold space-x-1">
      <app-tag v-if="showBizType" plain>供应商</app-tag>
      <span>{{ props.supplier?.shortName }}</span>
    </div>
    <div class="text-xs text-gray-500">
      <span>{{ props.supplier?.code }}</span>
    </div>
    <div class="text-xs text-gray-500">
      <span>{{ props.supplier?.name }}</span>
    </div>
  </div>
</template>

<script lang="ts" setup>
import type {SupplierDto} from "@/application/model/dto/SupplierDto.ts";
import AppTag from "@/framework/component/AppTag.vue";

const props = defineProps<{
  supplier?: Partial<SupplierDto>;
  border?: boolean;
  showBizType?: boolean;
}>();
</script>

