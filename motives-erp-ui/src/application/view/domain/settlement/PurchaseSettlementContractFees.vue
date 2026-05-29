<template>
  <app-panel v-if="contractFees && contractFees.length > 0" :icon="Document" title="合同附加费用">
    <el-table :data="contractFees" border show-overflow-tooltip size="small">
      <el-table-column align="center" label="选择" width="50">
        <template #default="{ row }">
          <el-checkbox v-if="canEdit && !row.isSettled" :model-value="selectedContractFeeIds.includes(row.id)" @change="handleSelectContractFee(row.id, $event)" />
          <el-tag v-else-if="row.isSettled" size="small" type="success">已结算</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="费用类型" prop="feeType" width="100">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.FeeType" :value="row.feeType" />
        </template>
      </el-table-column>
      <el-table-column align="right" label="金额" prop="amount" width="100">
        <template #default="{ row }">
          {{ utils.formatter.money(row.amount, { currency: currency }) }}
        </template>
      </el-table-column>
      <el-table-column label="备注" prop="remark" />
    </el-table>
    <div class="text-right p-2 bg-gray-50 border border-t-0">
      <span class="text-red-600 font-bold">合计：{{ utils.formatter.money(totalAmount, { currency: currency }) }}</span>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';

import { Document } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import BizDictionary from '@/application/dictionary/BizDictionary';
import utils from '@/framework/util/Utils';
import purchaseSettlementApi from '@/application/api/purchaseSettlementApi';
import Notifier from '@/framework/util/Notifier';
import type { PurchaseOrderFeeDto } from '@/application/model/dto/PurchaseOrderFeeDto';
import type { PurchaseSettlementDto } from '@/application/model/dto/PurchaseSettlementDto';

const props = defineProps<{
  settlement: PurchaseSettlementDto;
  contractFees?: PurchaseOrderFeeDto[];
  canEdit: boolean;
}>();

const emits = defineEmits<{ (e: 'changed'): void }>();

const settlementId = computed(() => props.settlement?.id ?? 0);
const contractFeeIds = computed(() => props.settlement?.contractFeeIds ?? []);
const currency = computed(() => props.settlement?.purchaseOrder?.currency ?? '');

const selectedContractFeeIds = ref<number[]>([]);

const roundMoney = (n: number): number => Math.round(Number(n) * 100) / 100;

const totalAmount = computed(() => {
  return props.contractFees?.filter(f => selectedContractFeeIds.value.includes(f.id!)).reduce((sum, f) => sum + roundMoney(f.amount ?? 0), 0) ?? 0;
});

watch(
  () => contractFeeIds.value,
  ids => {
    selectedContractFeeIds.value = ids ?? [];
  },
  { immediate: true },
);

const handleSelectContractFee = async (feeId: number, selected: boolean) => {
  const newIds = selected ? [...selectedContractFeeIds.value, feeId] : selectedContractFeeIds.value.filter(id => id !== feeId);
  selectedContractFeeIds.value = newIds;

  try {
    await purchaseSettlementApi.selectContractFees(settlementId.value, newIds);
    Notifier.messageSuccess('已选择合同附加费用');
    emits('changed');
  } catch {
    selectedContractFeeIds.value = contractFeeIds.value ?? [];
  }
};
</script>
