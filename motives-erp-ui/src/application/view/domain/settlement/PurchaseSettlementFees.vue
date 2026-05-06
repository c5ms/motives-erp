<template>
  <app-panel :icon="Document" :is-loading="loading.isLoading" title="扣款信息">
    <el-table v-if="allFees.length > 0" :data="allFees" border empty-text="暂无扣补款" show-overflow-tooltip size="small">
      <el-table-column label="批次" min-width="200">
        <template #default="{ row }">
          <div class="text-xs leading-relaxed">
            <div class="font-semibold">{{ row.materialName || '-' }}</div>
            <div class="text-gray-500">{{ row.materialReceiptNo || '-' }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="费用类型" min-width="100">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.FeeType" :value="row.feeType" text />
        </template>
      </el-table-column>
      <el-table-column align="right" label="金额" prop="amount" width="120">
        <template #default="{ row }">
          <span class="font-semibold">{{ utils.formatter.money(row.amount, { currency: currency }) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" min-width="160" prop="remark">
        <template #default="{ row }">
          <span>{{ row.remark || '-' }}</span>
        </template>
      </el-table-column>
    </el-table>
    <div v-else class="text-gray-400 text-center py-4">暂无扣补款</div>

    <div v-if="allFees.length > 0" class="flex justify-end items-center p-2 bg-gray-50 border border-t-0 border-gray-200">
      <span class="text-red-600 font-bold">合计：{{ utils.formatter.money(feeSummary, { currency: currency }) }}</span>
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
import { useLoading } from '@/framework/util/UseLoading';
import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto';
import type { PurchaseSettlementFeeDto } from '@/application/model/dto/PurchaseSettlementFeeDto';
import type { PurchaseSettlementDto } from '@/application/model/dto/PurchaseSettlementDto';

interface FeeWithBatch extends PurchaseSettlementFeeDto {
  materialName?: string;
  materialReceiptNo?: string;
}

const props = defineProps<{
  settlement: PurchaseSettlementDto;
}>();

const loading = useLoading();
const receiptItems = ref<MaterialBatchDto[]>([]);

const allFees = computed<FeeWithBatch[]>(() => {
  const fees: FeeWithBatch[] = [];
  for (const item of receiptItems.value) {
    if (item.fees && item.fees.length > 0) {
      for (const fee of item.fees) {
        fees.push({
          ...fee,
          materialName: item.material?.invoiceName,
          materialReceiptNo: item.materialReceiptNo,
        });
      }
    }
  }
  return fees;
});

const feeSummary = computed(() => {
  return allFees.value.reduce((sum, fee) => sum + (fee.amount ?? 0), 0);
});

const currency = computed(() => props.settlement?.purchaseOrder?.currency ?? '');

const loadReceiptItems = async () => {
  if (!props.settlement?.id) return;
  try {
    loading.startLoading();
    receiptItems.value = await purchaseSettlementApi.listBoundBatches(props.settlement.id);
  } finally {
    loading.finishLoading();
  }
};

watch(
  () => props.settlement?.version,
  () => {
    loadReceiptItems();
  },
  { immediate: true },
);
</script>
