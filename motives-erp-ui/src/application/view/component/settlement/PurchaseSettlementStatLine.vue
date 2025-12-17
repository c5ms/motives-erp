<template>
  <div class="mt-2 text-left bg-blue-50 p-2 text-sm text-blue-800 rounded">
    <span class="font-semibold mr-10">结算项汇总：</span>
    <span class="mr-10">结算金额：{{ formatMoney(settlement.totalAmount) }}</span>
    <span class="mr-10">应付金额：{{ formatMoney(settlement.payableAmount) }}</span>
    <span class="mr-10">已付金额：{{ formatMoney(settlement.paidAmount) }}</span>
    <span class="mr-10">未付金额：{{ formatMoney(settlement.unpaidAmount) }}</span>
    <span>结算中金额：{{ formatMoney(settlement.pendingAmount) }}</span>
  </div>
</template>

<script setup lang="ts">
import type PurchaseSettlementDto from "@/application/model/dto/PurchaseSettlementDto";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  settlement: PurchaseSettlementDto;
}>()

const formatMoney = (amount?: number | null) => {
  const currency = props.settlement.currency || 'CNY'
  return utils.formatter.money(amount || 0, {currency})
}
</script>


