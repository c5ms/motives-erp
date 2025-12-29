<template>
  <div class="text-right p-2 bg-gray-50 border border-gray-200 my-1 w-full">
    <div class="text-red-600 font-bold">
      <span>数量合计：{{ totalQuantity }}</span>
      <span class="ml-4">含税金额：{{ formattedTotalAmountWithTax }}</span>
<!--      <span class="ml-4">不含税总金额：{{ formattedTotalAmount }}</span>-->
      <span class="ml-4">税额：{{ formattedTaxAmount }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import {computed} from "vue";
import utils from "@/framework/util/Utils.ts";
import type {PurchaseContractItemDto} from "@/application/model/dto/PurchaseContractItemDto";

const props = defineProps<{
  items?: Array<PurchaseContractItemDto>;
  currency?: string;
}>()

const totalQuantity = computed(() => {
  if (!props.items || !Array.isArray(props.items)) {
    return utils.formatter.number(0, {digits: 2})
  }
  const sum = props.items.reduce((sum, item) => sum + (Number(item.quantity) || 0), 0)
  return utils.formatter.number(sum, {digits: 2})
})

const totalAmountWithTax = computed(() => {
  if (!props.items || !Array.isArray(props.items)) {
    return 0
  }
  return props.items.reduce((sum, item) => {
    const itemAmount = Number(item.totalAmountWithTax) || 0
    return sum + itemAmount
  }, 0)
})

const totalAmount = computed(() => {
  if (!props.items || !Array.isArray(props.items)) {
    return 0
  }
  return props.items.reduce((sum, item) => {
    const itemAmount = Number(item.totalAmount) || 0
    const feesAmount = item.fees?.reduce((feeSum, fee) => feeSum + (Number(fee.amount) || 0), 0) || 0
    return sum + itemAmount + feesAmount
  }, 0)
})

const taxAmount = computed(() => {
  if (!props.items || !Array.isArray(props.items)) {
    return 0
  }
  return props.items.reduce((sum, item) => {
    const itemTax = Number(item.taxAmount) || 0
    return sum + itemTax
  }, 0)
})

const formattedTotalAmountWithTax = computed(() => {
  return utils.formatter.money(totalAmountWithTax.value, {currency: props.currency || 'CNY', digits: 2})
})

const formattedTotalAmount = computed(() => {
  return utils.formatter.money(totalAmount.value, {currency: props.currency || 'CNY', digits: 2})
})

const formattedTaxAmount = computed(() => {
  return utils.formatter.money(taxAmount.value, {currency: props.currency || 'CNY', digits: 2})
})
</script>

