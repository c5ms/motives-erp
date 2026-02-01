<template>
  <div :class="{'rich-cell-box':border}">
    <div class="font-semibold space-x-2">
      <purchase-contract-link :contract-id="props.contract?.id" :contract-no="props.contract?.no!"/>
      <app-dict-render :dictionary="SysDictionary.MaterialPurchaseContractStatus" :value="props.contract?.status"/>
      <el-button :icon="Edit" link @click="handleEditContract"/>
    </div>
<!--    <div v-if="props.contract?.totalAmountWithTax" class="text-xs text-orange-500">
      <span>总额：</span>
      <span>{{ formatMoney(props.contract.totalAmountWithTax) }}</span>
    </div>-->
  </div>
</template>

<script lang="ts" setup>
import type MaterialPurchaseContractVo from "@/application/model/vo/MaterialPurchaseContractVo.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import PurchaseContractLink from "@/application/view/support/link/MaterialPurchaseContractLink.vue";
import {Edit} from "@icon-park/vue-next";
import {useRouter} from "vue-router";
import {SystemPages} from "@/application/common/const.ts";

const router = useRouter();

const props = defineProps<{
  contract?: MaterialPurchaseContractVo;
  border?: boolean;
}>();

const formatMoney = (amount?: number) => {
  if (amount == null) return '-';
  return utils.formatter.money(amount);
};

const handleEditContract = () => {
  router.push({name: SystemPages.purchase_contract_mgr, query: {id: props.contract?.id}})
}
</script>

