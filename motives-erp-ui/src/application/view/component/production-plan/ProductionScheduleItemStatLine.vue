<template>
  <div class="text-right p-2 bg-gray-50 px-3 py-2 border border-gray-200 mt-2">
    <div class="text-red-600 font-bold text-lg">
      <span>排产数量合计：{{ totalQuantity }} 件</span>
      <template v-if="hasPriceInfo">
        <span class="ml-4">总金额：{{ formattedTotalAmount }}</span>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import {computed} from "vue";
import utils from "@/framework/util/Utils.ts";
import type ProductionScheduleItemDto from "@/application/model/dto/ProductionScheduleItemDto.ts";

const props = defineProps<{
  items?: Array<ProductionScheduleItemDto>;
  unitPrice?: number;
  currency?: string;
}>()

const totalQuantity = computed(() => {
  if (!props.items || !Array.isArray(props.items)) {
    return 0
  }
  return props.items.reduce((sum, item) => sum + (Number(item.quantity) || 0), 0)
})

const totalAmount = computed(() => {
  if (!hasPriceInfo.value) {
    return 0
  }
  const qty = totalQuantity.value
  const price = Number(props.unitPrice) || 0
  return qty * price
})

const hasPriceInfo = computed(() => {
  return props.unitPrice != null && props.unitPrice > 0 && props.currency != null
})

const formattedTotalAmount = computed(() => {
  if (!hasPriceInfo.value || !props.currency) {
    return utils.formatter.money(0, {currency: props.currency || 'CNY', digits: 2})
  }
  return utils.formatter.money(totalAmount.value, {currency: props.currency, digits: 2})
})
</script>

