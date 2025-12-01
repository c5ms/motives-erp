<template>
  <div class="mt-2 text-right bg-white p-2 ">
    <div class="text-red-600 font-bold text-lg">
      <span>总件数：{{ totalQuantity }}</span>
      <span class="ml-4">总金额：{{ formattedTotalAmount }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import {computed} from "vue";
import type {SalesOrderDto} from "@/application/model/dto/SalesOrderDto";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  salesOrder: SalesOrderDto
}>()

const totalQuantity = computed(() => {
  const items = props.salesOrder.items || []
  if (!Array.isArray(items) || items.length === 0) {
    return 0
  }
  return items.reduce((sum, item) => sum + (item.quantity || 0), 0)
})

const totalAmount = computed(() => {
  const quantity = totalQuantity.value
  const unitPrice = props.salesOrder.unitPrice || 0
  return quantity * unitPrice
})

const formattedTotalAmount = computed(() => {
  const currency = props.salesOrder.currency || 'CNY'
  return utils.formatter.money(totalAmount.value, {currency, digits: 2})
})
</script>

