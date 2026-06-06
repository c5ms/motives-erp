<template>
  <div v-if="contractFees && contractFees.length > 0">
    <!-- 合同附加费用说明 -->
    <div class="mt-4 flex items-center">
      <span class="text-red-600 font-bold">合同附加费用：</span>
      <span class="text-red-500 font-bold ml-1">{{ contractFees.length }}项</span>
      <span class="text-red-500 font-bold ml-2">（合计：{{ utils.formatter.money(totalFeeAmount) }}）</span>
      <el-button size="small" type="danger" link class="ml-2" @click="showFeeDialog = true">
        <el-icon><View /></el-icon>
        <span class="ml-1">查看</span>
      </el-button>
    </div>

    <!-- 合同附加费用详情对话框 -->
    <el-dialog v-model="showFeeDialog" title="合同附加费用明细" width="700px">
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
        <el-table-column align="right" label="金额" prop="amount" width="120">
          <template #default="{ row }">
            {{ utils.formatter.money(row.amount) }}
          </template>
        </el-table-column>
        <el-table-column label="备注" prop="remark" />
      </el-table>
      <div class="text-right mt-2">
        <span class="text-gray-600">已选合计：</span>
        <span class="font-bold text-red-600">{{ utils.formatter.money(totalAmount) }}</span>
      </div>
    </el-dialog>
  </div>
</template>

<script lang="ts" setup>
import { computed, ref, toRefs, watch } from 'vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';

import { View } from '@element-plus/icons-vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import utils from '@/framework/util/Utils';
import productionSettlementApi from '@/application/api/productionSettlementApi';
import Notifier from '@/framework/util/Notifier';
import type { ProductionContractFeeDto } from '@/application/model/dto/ProductionContractFeeDto';

const props = withDefaults(
  defineProps<{
    settlementId: number;
    contractFees?: ProductionContractFeeDto[];
    contractFeeIds?: number[];
    canEdit: boolean;
  }>(),
  {
    contractFees: () => [],
    contractFeeIds: () => [],
  },
);

const emits = defineEmits<{ (e: 'changed'): void }>();

const { contractFees, contractFeeIds, canEdit } = toRefs(props);

const roundMoney = (n: number): number => Math.round(Number(n) * 100) / 100;

const showFeeDialog = ref(false);
const selectedContractFeeIds = ref<number[]>([]);

const totalFeeAmount = computed(() => {
  return contractFees.value?.reduce((sum, f) => sum + roundMoney(f.amount ?? 0), 0) ?? 0;
});

const totalAmount = computed(() => {
  return contractFees.value?.filter(f => selectedContractFeeIds.value.includes(f.id!)).reduce((sum, f) => sum + roundMoney(f.amount ?? 0), 0) ?? 0;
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
    await productionSettlementApi.selectContractFees(props.settlementId, newIds);
    Notifier.messageSuccess('已选择合同附加费用');
    emits('changed');
  } catch {
    selectedContractFeeIds.value = contractFeeIds.value ?? [];
  }
};
</script>