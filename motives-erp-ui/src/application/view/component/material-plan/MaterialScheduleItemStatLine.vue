<template>
  <div class=" text-right  p-2 bg-gray-50 px-3 py-2 border border-gray-200 mt-2">
    <div class="text-red-600 font-bold">
      <span>采购数量合计：{{ totalQuantity }}</span>
      <template v-if="hasPriceInfo">
        <span class="ml-4">总金额：{{ formattedTotalAmount }}</span>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import {computed} from "vue";
import utils from "@/framework/util/Utils.ts";
import type MaterialScheduleItemDto from "@/application/model/dto/MaterialScheduleItemDto.ts";

const props = defineProps<{
  items?: Array<MaterialScheduleItemDto>;
  currency?: string;
}>()

const totalQuantity = computed(() => {
  if (!props.items || !Array.isArray(props.items)) {
    return 0
  }
  return utils.formatter.number(props.items.reduce((sum, item) => sum + (Number(item.quantity) || 0), 0), {digits: 2})
})

const totalAmount = computed(() => {
  if (!props.items || !Array.isArray(props.items)) {
    return 0
  }
  return props.items.reduce((sum, item) => {
    const qty = Number(item.quantity) || 0
    const price = Number(item.unitPrice) || 0
    return sum + (qty * price)
  }, 0)
})

const hasPriceInfo = computed(() => {
  if (!props.items || !Array.isArray(props.items)) {
    return false
  }
  return props.items.some(item => item.unitPrice != null && item.unitPrice > 0)
})

const formattedTotalAmount = computed(() => {
  if (!hasPriceInfo.value || !props.currency) {
    return utils.formatter.money(0, {currency: props.currency || 'CNY', digits: 2})
  }
  return utils.formatter.money(totalAmount.value, {currency: props.currency, digits: 2})
})
</script>

