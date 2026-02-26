<template>
  <div class="text-right p-2 bg-gray-50 border border-gray-200 my-1 w-full">
    <div class="text-red-600 font-bold">
      <span>总金额：{{ formattedTotalAmount }}</span>
    </div>
  </div>
</template>

<script lang="ts" setup>
import {computed} from "vue";
import utils from "@/framework/util/Utils.ts";
import type {ProductionScheduleDto} from "@/application/model/dto/ProductionScheduleDto.ts";

const props = defineProps<{
  items?: Array<ProductionScheduleDto>;
  currency?: string;
}>()

const totalAmount = computed(() => {
  if (!props.items || !Array.isArray(props.items)) {
    return 0
  }
  return props.items.reduce((sum, item) => {
    const itemAmount = Number(item.productionAmount) || 0
    const feesAmount = item.fees?.reduce((feeSum, fee) => feeSum + (Number(fee.amount) || 0), 0) || 0
    return sum + itemAmount + feesAmount
  }, 0)
})

const formattedTotalAmount = computed(() => {
  return utils.formatter.money(totalAmount.value, {currency: props.currency || 'CNY', digits: 2})
})
</script>
