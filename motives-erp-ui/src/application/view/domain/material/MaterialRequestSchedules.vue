<template>
  <app-panel :icon="List" :isLoading="panelLoading" title="已做计划">
    <template #buttons>
      <el-button :icon="Refresh" :loading="panelLoading" type="primary" @click="handleRefresh" />
    </template>

    <el-table :data="mergedRows" border highlight-current-row row-key="key" show-overflow-tooltip>
      <el-table-column label="类型" width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="row.type === 'purchase' ? 'primary' : 'warning'" size="small">
            {{ row.type === 'purchase' ? '采购' : '调拨' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="ID" prop="id" align="center" width="60" />
      <el-table-column label="状态" width="100" align="center">
        <template #default="{ row }">
          <app-dict-render 
            :dictionary="row.type === 'purchase' ? SysDictionary.MaterialPurchaseScheduleStatus : SysDictionary.MaterialTransferScheduleStatus" 
            :value="row.status" />
        </template>
      </el-table-column>
      <el-table-column label="单据" width="160">
        <template #default="{ row }">
          <template v-if="row.type === 'purchase'">
            <purchase-contract-cell v-if="row.document" :contract="row.document" />
            <template v-else>
              <span class="text-gray-400">未做合同</span>
              <el-button :icon="Document" link size="small" type="primary" @click="handleCreateContract(row.originalData)">做合同</el-button>
            </template>
          </template>
          <template v-else>
            <stock-transfer-order-cell v-if="row.document" :order="row.document" />
            <template v-else>
              <span class="text-gray-400">未做调拨单</span>
              <el-button :icon="Document" link size="small" type="primary" @click="handleCreateTransferOrder(row.originalData)">做调拨单</el-button>
            </template>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="数量" width="120" align="right">
        <template #default="{ row }">
          {{ utils.formatter.number(row.quantity, { digits: 2 }) }}
          {{ BizDictionary.MaterialUnit.findLabel(row.unit) }}
        </template>
      </el-table-column>
      <el-table-column label="单价" width="100" align="right">
        <template #default="{ row }">
          <span v-if="row.unitPrice">{{ formatMoney(row.unitPrice, row.currency) }}/{{ BizDictionary.MaterialUnit.findLabel(row.unit) }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="金额" width="100" align="right">
        <template #default="{ row }">
          <span v-if="row.amount">{{ formatMoney(row.amount, row.currency) }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="位置" width="140">
        <template #default="{ row }">
          <span v-if="row.location">{{ row.location }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="产线信息" min-width="180">
        <template #default="{ row }">
          <template v-if="row.productionLine">
            <div class="text-sm">
              <span>{{ row.productionLine.factory?.shortName || '-' }}</span>
              <span class="mx-1">/</span>
              <span>{{ row.productionLine.bulkOrder?.no || '-' }}</span>
              <div class="text-gray-500">
                已收 {{ row.productionLine.receivedQty ?? 0 }} / 需求 {{ row.productionLine.purchaseDemandQty ?? 0 }}
              </div>
            </div>
          </template>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" prop="remark" show-overflow-tooltip width="120" />
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { Document, List, Refresh } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import materialPurchaseScheduleApi from '@/application/api/materialPurchaseScheduleApi.ts';
import type { MaterialPurchaseScheduleDto } from '@/application/model/dto/MaterialPurchaseScheduleDto';
import type { MaterialRequestDto } from '@/application/model/dto/MaterialRequestDto';
import type { MaterialTransferScheduleDto } from '@/application/model/dto/MaterialTransferScheduleDto';
import { computed, onMounted, ref, watch } from 'vue';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import PurchaseContractCell from '@/application/view/support/cell/MaterialPurchaseContractCell.vue';
import StockTransferOrderCell from '@/application/view/support/cell/StockTransferOrderCell.vue';
import materialTransferScheduleApi from '@/application/api/materialTransferScheduleApi.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import { useRouter } from 'vue-router';
import { putQuickActions } from '@/framework/util/QuickActions.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import { SystemPages } from '@/application/common/SystemPages';

interface UnifiedScheduleRow {
  key: string;
  type: 'purchase' | 'transfer';
  id: number;
  status: string;
  document: any;
  quantity: number;
  unit: string;
  unitPrice?: number;
  amount?: number;
  currency?: string;
  location?: string;
  productionLine?: any;
  remark?: string;
  originalData: MaterialPurchaseScheduleDto | MaterialTransferScheduleDto;
}

const props = defineProps<{
  request: MaterialRequestDto;
}>();

const emits = defineEmits<{
  changed: [];
}>();

const router = useRouter();

const schedules = ref<MaterialPurchaseScheduleDto[]>([]);
const isLoading = ref(false);
const transfers = ref<MaterialTransferScheduleDto[]>([]);
const isTransferLoading = ref(false);
const panelLoading = computed(() => isLoading.value || isTransferLoading.value);

const formatMoney = (amount: number, currency?: string) => {
  return utils.formatter.money(amount, { currency: currency || 'CNY' });
};

const mergedRows = computed<UnifiedScheduleRow[]>(() => {
  const purchaseRows: UnifiedScheduleRow[] = schedules.value.map(s => ({
    key: `purchase-${s.id}`,
    type: 'purchase',
    id: s.id!,
    status: s.status!,
    document: s.contract,
    quantity: s.purchaseQuantity || 0,
    unit: s.material?.purchaseUnit || '',
    unitPrice: s.unitPrice,
    amount: s.purchaseAmount,
    currency: s.currency,
    location: undefined,
    productionLine: undefined,
    remark: s.remark,
    originalData: s,
  }));

  const transferRows: UnifiedScheduleRow[] = transfers.value.map(t => ({
    key: `transfer-${t.id}`,
    type: 'transfer',
    id: t.id!,
    status: t.transferStatus!,
    document: t.stockTransferOrder,
    quantity: t.transferQty || 0,
    unit: t.material?.purchaseUnit || '',
    unitPrice: t.unitPrice,
    amount: t.unitPrice && t.transferQty ? t.unitPrice * t.transferQty : undefined,
    currency: t.currency,
    location: t.originalFactory && t.receiveFactory 
      ? `${t.originalFactory.shortName || t.originalFactory.name || '-'} → ${t.receiveFactory.shortName || t.receiveFactory.name || '-'}` 
      : undefined,
    productionLine: t.productionMaterialRequest,
    remark: t.remark,
    originalData: t,
  }));

  return [...purchaseRows, ...transferRows];
});

const querySchedules = async () => {
  try {
    isLoading.value = true;
    schedules.value = await materialPurchaseScheduleApi.listByPlanId(props.request.id!);
  } finally {
    isLoading.value = false;
  }
};

const queryTransfers = async () => {
  if (!props.request.id) {
    transfers.value = [];
    return;
  }
  try {
    isTransferLoading.value = true;
    transfers.value = await materialTransferScheduleApi.listByPlanId(props.request.id);
  } finally {
    isTransferLoading.value = false;
  }
};

const handleRefresh = async () => {
  await querySchedules();
  await queryTransfers();
};

const handleCreateContract = (purchaseSchedule: MaterialPurchaseScheduleDto) => {
  putQuickActions(SystemConsts.quick_action_create_purchase_contract, {
    supplierId: purchaseSchedule.supplierId ?? purchaseSchedule.supplier?.id,
    customerId: purchaseSchedule.customer?.id,
    currency: purchaseSchedule.currency,
    purpose: purchaseSchedule.purpose,
    materialCategory: purchaseSchedule.material?.category,
    isCustomerSpecified: purchaseSchedule.isCustomerSpecified,
    scheduleId: purchaseSchedule.id,
  });
  router.push({ name: SystemPages.purchase_contract_mgr });
};

const handleCreateTransferOrder = (transferSchedule: MaterialTransferScheduleDto) => {
  putQuickActions(SystemConsts.quick_action_create_transfer_order, {
    originalFactoryId: transferSchedule.originalFactoryId ?? transferSchedule.originalFactory?.id,
    receiveFactoryId: transferSchedule.receiveFactoryId ?? transferSchedule.receiveFactory?.id,
    scheduleId: transferSchedule.id,
  });
  router.push({ name: SystemPages.stock_transfer_order_mgr });
};

onMounted(async () => {
  await querySchedules();
  await queryTransfers();
});

watch(
  () => props.request.version,
  async () => {
    await querySchedules();
    await queryTransfers();
  },
);
</script>