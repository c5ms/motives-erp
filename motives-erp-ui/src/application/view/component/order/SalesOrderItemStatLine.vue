<template>
  <div class="mt-2 text-right bg-white p-2 ">
    <div class="text-red-600 font-bold text-lg">
      <span>总件数：{{ totalQuantity }}</span>
      <template v-if="unitPrice && currency">
        <span class="ml-4">总金额：{{ formattedTotalAmount }}</span>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">e
import {computed} from "vue";
import utils from "@/framework/util/Utils.ts";
import type {SalesOrderItemDto} from "@/application/model/dto/SalesOrderItemDto.ts";

const props = defineProps<{
  items?: Array<SalesOrderItemDto>;
  unitPrice?: number | null;
  currency?: string;
}>()

const totalQuantity = computed(() => {
  if (!props.items || !Array.isArray(props.items)) {
    return 0
  }
  return props.items
    .filter(item => {
      if ('isCharge' in item) {
        return item.isCharge === true
      }
      return true
    })
    .reduce((sum, item) => sum + ((item.originalQuantity ?? 0) +(item.cuttingQuantity ?? 0)), 0)
})

const formattedTotalAmount = computed(() => {
  if (!props.unitPrice || !props.currency) {
    return utils.formatter.money(0, {currency: props.currency || 'CNY', digits: 2})
  }
  const totalAmount = totalQuantity.value * props.unitPrice
  return utils.formatter.money(totalAmount, {currency: props.currency, digits: 2})
})
</script>

