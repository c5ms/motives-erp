<template>
  <app-window v-model="show" height="85%" title="物料需求来源" width="900px" @close="handleClose">
    <div v-if="isLoading" class="text-center py-12">加载中...</div>
    <div v-else class="space-y-4 p-4">
      <app-panel title="采购收货来源" :icon="ShoppingCart">
        <div v-if="receiptItems.length > 0" class="mb-2 text-sm text-gray-500">
          小计: {{ formatNumber(receiptTotal) }}
        </div>
        <el-table :data="receiptItems" border empty-text="暂无采购收货记录" show-overflow-tooltip size="small">
          <el-table-column label="收货单编号" min-width="120" v-slot="{ row }">
            <material-purchase-receipt-link v-if="row.receiptId" :id="row.receiptId" :no="row.receiptNo" />
          </el-table-column>
          <el-table-column label="收货数量" prop="receiveQty" align="right" min-width="100" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="状态" prop="receiptStatus" min-width="80" v-slot="{ row }">
            <app-dict-render :dictionary="SysDictionary.MaterialPurchaseReceiptStatus" :value="row.receiptStatus" />
          </el-table-column>
          <el-table-column label="收货工厂" prop="receiveFactory.shortName" min-width="100" />
          <el-table-column label="批次日期" prop="receiptBatchDate" min-width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
        </el-table>
      </app-panel>

      <app-panel title="调拨来源" :icon="Sort">
        <div v-if="transferSchedules.length > 0" class="mb-2 text-sm text-gray-500">
          小计: {{ formatNumber(transferTotal) }}
        </div>
        <el-table :data="transferSchedules" border empty-text="暂无调拨记录" show-overflow-tooltip size="small">
          <el-table-column label="调拨单编号" min-width="120" v-slot="{ row }">
            <stock-transfer-order-link v-if="row.stockTransferOrder?.id" :id="row.stockTransferOrder.id" :no="row.stockTransferOrder.no" />
          </el-table-column>
          <el-table-column label="有效数量" prop="effectiveQty" align="right" min-width="100" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="状态" prop="transferStatus" min-width="100" v-slot="{ row }">
            <app-dict-render :dictionary="SysDictionary.MaterialTransferScheduleStatus" :value="row.transferStatus" />
          </el-table-column>
          <el-table-column label="调出工厂" prop="originalFactory.shortName" min-width="100" />
          <el-table-column label="调入工厂" prop="receiveFactory.shortName" min-width="100" />
        </el-table>
      </app-panel>
    </div>
  </app-window>
</template>

<script setup lang="ts">
import { ref, watch, computed } from 'vue';
import { ShoppingCart, Sort } from '@element-plus/icons-vue';
import AppWindow from '@/framework/component/AppWindow.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import { SystemConsts } from '@/application/common/SystemConsts.ts';
import productionMaterialRequestApi from '@/application/api/productionMaterialRequestApi.ts';
import type { MaterialPurchaseReceiptItemDto } from '@/application/model/dto/MaterialPurchaseReceiptItemDto.ts';
import type { MaterialTransferScheduleDto } from '@/application/model/dto/MaterialTransferScheduleDto.ts';
import MaterialPurchaseReceiptLink from '@/application/view/support/link/MaterialPurchaseReceiptLink.vue';
import StockTransferOrderLink from '@/application/view/support/link/StockTransferOrderLink.vue';

const props = defineProps<{
  modelValue: boolean;
  pmrId?: number;
}>();

const emits = defineEmits<{
  (e: 'update:modelValue', value: boolean): void;
}>();

const show = ref(props.modelValue);
watch(() => props.modelValue, v => (show.value = v));
watch(show, v => emits('update:modelValue', v));

const isLoading = ref(false);
const receiptItems = ref<MaterialPurchaseReceiptItemDto[]>([]);
const transferSchedules = ref<MaterialTransferScheduleDto[]>([]);

const receiptTotal = computed(() => {
  return receiptItems.value
    .filter(item => item.receiptStatus === 'EFFECTIVE')
    .reduce((sum, item) => sum + (item.receiveQty ?? 0), 0);
});

const transferTotal = computed(() => {
  return transferSchedules.value
    .filter(s => s.transferStatus === 'ORDER_EFFECTIVE')
    .reduce((sum, s) => sum + (s.effectiveQty ?? 0), 0);
});

const formatNumber = (value?: number | null) => {
  if (value == null) return '-';
  return utils.formatter.number(value, { digits: 2 });
};

const loadSources = async () => {
  if (!props.pmrId) return;
  try {
    isLoading.value = true;
    const [receipts, transfers] = await Promise.all([
      productionMaterialRequestApi.listReceiptItems(props.pmrId),
      productionMaterialRequestApi.listTransferSchedules(props.pmrId),
    ]);
    receiptItems.value = receipts ?? [];
    transferSchedules.value = transfers ?? [];
  } finally {
    isLoading.value = false;
  }
};

const handleClose = () => {
  show.value = false;
};

watch(
  [() => props.modelValue, () => props.pmrId],
  ([modelVal, id]) => {
    if (modelVal && id) {
      loadSources();
    }
  },
  { immediate: true },
);
</script>