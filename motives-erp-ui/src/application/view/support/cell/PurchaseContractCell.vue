<template>
  <div class="h-[5em]">
    <div class="font-semibold space-x-2">
      <purchase-contract-link :contract-no="props.contract?.no!" :contract-id="props.contract?.id"/>
      <app-dict-render :dictionary="SysDictionary.PurchaseContractStatus" :value="props.contract?.status"/>
    </div>
    <div class="text-xs text-orange-500" v-if="props.contract?.totalAmountWithTax">
      <span>总额：</span>
      <span>{{ formatMoney(props.contract.totalAmountWithTax) }}</span>
    </div>
  
  </div>
</template>

<script setup lang="ts">
import type PurchaseContractVo from "@/application/model/vo/PurchaseContractVo.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import PurchaseContractLink from "@/application/view/support/link/PurchaseContractLink.vue";

const props = defineProps<{
  contract?: PurchaseContractVo;
}>();

const formatMoney = (amount?: number) => {
  if (amount == null) return '-';
  return utils.formatter.money(amount);
};
</script>

