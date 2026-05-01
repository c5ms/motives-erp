<template>
  <app-panel :icon="Document" :is-loading="loading.isLoading" title="扣补款汇总">
    <el-table v-if="fees.length > 0" :data="fees" border empty-text="暂无扣补款" show-overflow-tooltip size="small">
      <el-table-column label="出货单号" min-width="130" prop="shipmentNo" />
      <el-table-column align="center" label="费用类型" width="120">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.FeeType" :value="row.feeType" text />
        </template>
      </el-table-column>
      <el-table-column align="right" label="金额" prop="amount" width="120">
        <template #default="{ row }">
          <span class="font-semibold">{{ utils.formatter.money(row.amount) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" min-width="160" prop="remark">
        <template #default="{ row }">
          <span>{{ row.remark || '-' }}</span>
        </template>
      </el-table-column>
    </el-table>
    <div v-else class="text-gray-400 text-center py-4">暂无扣补款</div>

    <div v-if="fees.length > 0" class="flex justify-end items-center p-2 bg-gray-50 border border-t-0 border-gray-200">
      <span class="text-red-600 font-bold">合计：{{ utils.formatter.money(totalFeeAmount) }}</span>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, ref, toRef, watch } from 'vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';

import { Document } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import BizDictionary from '@/application/dictionary/BizDictionary';
import utils from '@/framework/util/Utils';
import productionSettlementApi from '@/application/api/productionSettlementApi';
import { useLoading } from '@/framework/util/UseLoading';
import type { ProductionSettlementDto } from '@/application/model/dto/ProductionSettlementDto';
import type { ProductionSettlementFeeDto } from '@/application/model/dto/ProductionSettlementFeeDto';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto';

const props = withDefaults(
  defineProps<{
    settlement?: ProductionSettlementDto;
  }>(),
  {
    settlement: undefined,
  },
);

const settlement = toRef(props, 'settlement');
const loading = useLoading();
const shipments = ref<BulkShipmentDto[]>([]);

const fees = computed<ProductionSettlementFeeDto[]>(() => {
  const result: ProductionSettlementFeeDto[] = [];
  for (const shipment of shipments.value) {
    if (shipment.fees && shipment.fees.length > 0) {
      for (const fee of shipment.fees) {
        result.push({
          ...fee,
          shipmentNo: shipment.no,
        });
      }
    }
  }
  return result;
});

const totalFeeAmount = computed(() => {
  return fees.value.reduce((sum, fee) => sum + (fee.amount ?? 0), 0);
});

const loadShipments = async () => {
  const settlementId = settlement.value?.id;
  if (!settlementId) return;
  try {
    loading.startLoading();
    shipments.value = await productionSettlementApi.listBoundShipments(settlementId);
  } finally {
    loading.finishLoading();
  }
};

watch(
  () => [settlement.value?.id, settlement.value?.version] as const,
  () => {
    loadShipments();
  },
  { immediate: true },
);
</script>
