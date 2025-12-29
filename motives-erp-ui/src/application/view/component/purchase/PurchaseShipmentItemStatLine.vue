<template>
  <div class="text-right p-2 bg-gray-50 border border-gray-200 my-1 w-full">
    <div class="text-red-600 font-bold">
      <span>发货数量合计：{{ totalQty }}</span>
      <span class="ml-4">基础数量合计：{{ totalBaseQty }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import {computed} from "vue";
import utils from "@/framework/util/Utils.ts";
import type {PurchaseShipmentItemDto} from "@/application/model/dto/PurchaseShipmentItemDto.ts";

const props = defineProps<{
  items?: Array<PurchaseShipmentItemDto>;
}>()

const totalQty = computed(() => {
  if (!props.items || !Array.isArray(props.items)) {
    return utils.formatter.number(0, {digits: 2})
  }
  const sum = props.items.reduce((sum, item) => sum + (Number(item.qty) || 0), 0)
  return utils.formatter.number(sum, {digits: 2})
})

const totalBaseQty = computed(() => {
  if (!props.items || !Array.isArray(props.items)) {
    return utils.formatter.number(0, {digits: 2})
  }
  const sum = props.items.reduce((sum, item) => {
    const qty = Number(item.qty) || 0;
    const rate = Number(item.supplierMaterial?.conversionRate) || 1;
    return sum + (qty * rate);
  }, 0)
  return utils.formatter.number(sum, {digits: 2})
})
</script>

