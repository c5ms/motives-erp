<template>
  <div :class="{'rich-cell-box':border}">
    <div class="font-semibold">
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
import type { SupplierVo } from "@/application/model/vo/SupplierVo"

const props = defineProps<{
  supplier?: SupplierVo;
  border?: boolean;
}>();
</script>

