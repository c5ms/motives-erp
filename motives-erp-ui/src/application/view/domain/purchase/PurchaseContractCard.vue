<template>
  <div class=" border border-gray-300 rounded bg-white overflow-hidden flex flex-col cursor-pointer hover:shadow-md hover:border-blue-300 transition-all duration-150" @click="handleClick">
    <div class="border-b border-b-gray-200 p-2 min-h-11 bg-gray-100 flex justify-between items-center">
      <div class="text-sm font-semibold  truncate">{{ contract.no  }}</div>
      <div class="flex items-center gap-1">
        <el-button :disabled="!canReview" :icon="Check" circle  type="warning" @click.stop="handleReview"/>
        <el-button :icon="Copy" circle  type="primary" @click.stop="handleCopy"/>
        <el-button :disabled="!canDelete" :icon="Delete" circle  type="danger" @click.stop="handleDelete"/>
      </div>
    </div>
    <div class="p-2 grow space-y-1 text-xs">
      <div class="flex items-center gap-1">
        <span class="text-gray-500 w-18 flex-shrink-0">供应商：</span>
        <span class="font-medium text-gray-800 truncate">{{ contract.supplier?.shortName || contract.supplier?.name || '-' }}</span>
      </div>
      <div class="flex items-center gap-1">
        <span class="text-gray-500 w-18 flex-shrink-0">客户：</span>
        <span class="font-medium text-gray-800 truncate">{{ contract.customer?.shortName || contract.customer?.name || '-' }}</span>
      </div>
      <div class="flex items-center gap-1">
        <span class="text-gray-500 w-18 flex-shrink-0">物料大类：</span>
        <span>{{SysDictionary.MaterialCategory.findLabel(contract.materialCategory!)}}</span>
      </div>
      <div class="flex items-center gap-1">
        <span class="text-gray-500 w-18 flex-shrink-0">物料类型：</span>
        <span>{{ SysDictionary.MaterialSource.findLabel(contract.materialSource!) }}</span>
      </div>
      <div class="flex items-center gap-1">
        <span class="text-gray-500 w-18 flex-shrink-0">采购原因：</span>
        <span>{{ SysDictionary.MaterialPlanPurpose.findLabel(contract.purpose!) }}</span>
      </div>
      <div class="flex items-center gap-1">
        <span class="text-gray-500 w-18 flex-shrink-0">往来账户：</span>
        <span class="text-gray-800 truncate">{{ contract.companyProfile?.name || '-' }}</span>
      </div>
    </div>
    <div class="border-t border-t-gray-200 p-2 space-y-1">
      <div class="flex items-center gap-1 mb-1">
        <app-dict-render :dictionary="SysDictionary.PurchaseContractStatus" :value="contract.status" />
        <app-dict-render :dictionary="SysDictionary.PurchaseContractSettlementStatus" :value="contract.settlementStatus"  />
        <app-dict-render :dictionary="BizDictionary.Currency" :value="contract.currency"  />
        <app-dict-render :dictionary="SysDictionary.MaterialPlanPurpose" :value="contract.purpose"  />
        <app-dict-render :dictionary="SysDictionary.MaterialSource" :value="contract.materialSource"  />
        <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="contract.materialCategory"  />
      </div>
      <div class="bg-gradient-to-r from-blue-50 to-indigo-50 rounded p-1.5 mb-1 border border-gray-100">
        <div class="flex justify-between items-center mb-0.5">
          <span class="text-xs text-gray-600">含税总金额</span>
          <span class="text-sm font-bold text-orange-600">{{ contract.totalAmountWithTax != null ? utils.formatter.money(contract.totalAmountWithTax, {currency: contract.currency}) : '-' }}</span>
        </div>
        <div class="flex justify-between items-center text-xs text-gray-500">
          <span>不含税：{{ contract.totalAmount != null ? utils.formatter.money(contract.totalAmount, {currency: contract.currency}) : '-' }}</span>
          <span>税额：{{ contract.taxAmount != null ? utils.formatter.money(contract.taxAmount, {currency: contract.currency}) : '-' }}</span>
        </div>
      </div>
      <div class="flex justify-between items-center text-xs text-gray-500">
        <div class="flex items-center gap-2">
          <span>付款方式：<app-dict-render :dictionary="BizDictionary.PaymentMethod" :value="contract.paymentMethod" plain/></span>
        </div>
        <span>创建于 {{ contract.createAt ? utils.formatter.date(contract.createAt, SystemFormats.date) : '' }}</span>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import {computed} from "vue";
import {Check, Copy, Delete} from "@icon-park/vue-next";
import type {PurchaseContractDto} from '@/application/model/dto/PurchaseContractDto.ts';
import PurchaseContractService from "@/application/service/PurchaseContractService.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";
import sysDictionary from "@/application/model/dictionary/SysDictionary.ts";

const props = defineProps<{
  contract: PurchaseContractDto;
}>();

const emits = defineEmits<{
  click: [contract: PurchaseContractDto];
  delete: [contract: PurchaseContractDto];
  copy: [contract: PurchaseContractDto];
  review: [contract: PurchaseContractDto];
}>();

const canDelete = computed(() => PurchaseContractService.canDelete(props.contract));
const canReview = computed(() => PurchaseContractService.canReview(props.contract));

const handleClick = () => {
  emits('click', props.contract);
};

const handleDelete = () => {
  emits('delete', props.contract);
};

const handleCopy = () => {
  emits('copy', props.contract);
};

const handleReview = () => {
  emits('review', props.contract);
};
</script>

