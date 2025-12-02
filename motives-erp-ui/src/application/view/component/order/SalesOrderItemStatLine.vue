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

<script setup lang="ts">
import {computed} from "vue";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  items?: Array<{ quantity?: number; totalQuantity?: number }>;
  unitPrice?: number | null;
  currency?: string;
}>()

const totalQuantity = computed(() => {
  if (!props.items || !Array.isArray(props.items)) {
    return 0
  }
  return props.items.reduce((sum, item) => {
    const base = typeof item.totalQuantity === 'number' ? item.totalQuantity : item.quantity || 0
    return sum + (base || 0)
  }, 0)
})

const formattedTotalAmount = computed(() => {
  if (!props.unitPrice || !props.currency) {
    return utils.formatter.money(0, {currency: props.currency || 'CNY', digits: 2})
  }
  const totalAmount = totalQuantity.value * props.unitPrice
  return utils.formatter.money(totalAmount, {currency: props.currency, digits: 2})
})
</script>

