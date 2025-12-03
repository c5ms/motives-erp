<template>
  <div class="mt-2 text-right bg-white p-2 ">
    <div class="text-red-600 font-bold text-lg">
      <span>总件数：{{ totalQuantity }}</span>
      <template v-if="amountByCurrency.length === 1">
        <span class="ml-4">总金额：{{ formattedTotalAmount }}</span>
      </template>
      <template v-else>
        <span class="ml-4">总金额：</span>
        <span v-for="(amount, index) in amountByCurrency" :key="index" class="ml-2">
          {{ amount.formatted }}<span v-if="index < amountByCurrency.length - 1">，</span>
        </span>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import {computed} from "vue";
import type {SalesOrderDto} from "@/application/model/dto/SalesOrderDto";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  salesOrders?: SalesOrderDto[];
}>()

const orders = computed(() => {
  return props.salesOrders || []
})

const totalQuantity = computed(() => {
  let total = 0
  for (const order of orders.value) {
    const items = order.items || []
    if (Array.isArray(items) && items.length > 0) {
      total += items.reduce((sum, item) => sum + (item.originalQuantity || 0), 0)
    }
  }
  return total
})

const amountByCurrency = computed(() => {
  const currencyMap = new Map<string, number>()
  
  for (const order of orders.value) {
    const items = order.items || []
    if (!Array.isArray(items) || items.length === 0) {
      continue
    }
    const quantity = items.reduce((sum, item) => sum + (item.originalQuantity || 0), 0)
    const unitPrice = order.unitPrice || 0
    const amount = quantity * unitPrice
    const currency = order.currency || 'CNY'
    
    const currentAmount = currencyMap.get(currency) || 0
    currencyMap.set(currency, currentAmount + amount)
  }
  
  return Array.from(currencyMap.entries()).map(([currency, amount]) => ({
    currency,
    amount,
    formatted: utils.formatter.money(amount, {currency, digits: 2})
  }))
})

const formattedTotalAmount = computed(() => {
  if (amountByCurrency.value.length === 0) {
    return utils.formatter.money(0, {currency: 'CNY', digits: 2})
  }
  return amountByCurrency.value[0].formatted
})
</script>

