<template>
  <app-panel :icon="Tickets" :is-loading="loading.isLoading" title="">
    <template #title>
      <span>出货单</span>
      （
      <span>{{ shipments.length }} 条</span>
      ）
    </template>

    <template #buttons>
      <el-button :disabled="!canEdit || isEditingAll" :icon="Plus" size="small" type="primary" @click="showSelector = true">添加出货单</el-button>
      <el-button-group v-if="canEdit">
        <el-button v-if="!isEditingAll" :icon="Edit" size="small" type="primary" @click="startEditAll">编辑</el-button>
        <el-button v-if="isEditingAll" :icon="Check" :loading="savingAll" size="small" type="success" @click="handleSaveAll">保存</el-button>
        <el-button v-if="isEditingAll" :icon="Back" size="small" type="primary" @click="cancelEditAll">取消</el-button>
      </el-button-group>
      <el-button :icon="Refresh" size="small" @click="loadShipments()">刷新</el-button>
    </template>

    <el-table v-if="shipments.length > 0" :data="shipments" :row-class-name="getRowClass" border empty-text="暂无出货单" row-key="id" show-overflow-tooltip>
      <el-table-column label="出货单号" min-width="130">
        <template #default="{ row }">
          <router-link :to="{ name: SystemPages.bulk_shipment_mgr, query: { id: row.id } }" class="text-blue-600 hover:underline">
            {{ row.no }}
          </router-link>
        </template>
      </el-table-column>
      <el-table-column label="成本单号" min-width="130">
        <template #default="{ row }">
          <router-link v-if="row.bulkCost?.id" :to="{ name: SystemPages.bulk_shipment_cost_mgr, query: { id: row.bulkCost.id } }" class="text-blue-600 hover:underline">
            {{ row.bulkCost?.no }}
          </router-link>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="走货发票号" prop="invoiceNo" min-width="120">
        <template #default="{ row }">
          {{ row.invoiceNo || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="款号" prop="style" min-width="100">
        <template #default="{ row }">
          {{ row.style?.styleNo || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="PO号" prop="bulkOrder" min-width="100">
        <template #default="{ row }">
          {{ row.bulkOrder?.po || '-' }}
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" label="船期" prop="shipDate" width="100" />
      <el-table-column label="成衣走货数量" prop="shipQuantity" width="110" align="center" />
      <el-table-column label="$清关单价" prop="clearanceUnitPrice" width="100" align="right">
        <template #default="{ row }">
          {{ utils.formatter.money(row.clearanceUnitPrice, { currency: 'USD' }) }}
        </template>
      </el-table-column>
      <el-table-column label="$出运单价" prop="shippingUnitPrice" width="100" align="right">
        <template #default="{ row }">
          {{ utils.formatter.money(row.shippingUnitPrice, { currency: 'USD' }) }}
        </template>
      </el-table-column>
      <el-table-column label="$结汇总额" prop="forexExchangeAmount" width="120" align="right">
        <template #default="{ row }">
          {{ utils.formatter.money(row.forexExchangeAmount, { currency: 'USD' }) }}
        </template>
      </el-table-column>
      <el-table-column label="关税税率%" prop="tariffRate" width="100" align="right">
        <template #default="{ row }">
          {{ row.tariffRate ? (row.tariffRate * 100) + '%' : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="$关税" prop="tariffAmount" width="120" align="right">
        <template #default="{ row }">
          {{ utils.formatter.money(row.tariffAmount, { currency: 'USD' }) }}
        </template>
      </el-table-column>
      <el-table-column label="$实际税金" width="140" align="right">
        <template #default="{ row }">
          <el-input-number v-if="isEditingAll && !isRowDeleted(row.id)" v-model="row.tariffSettlementAmount" :controls="false" :precision="2" size="small" />
          <span v-else class="font-semibold">{{ utils.formatter.money(row.tariffSettlementAmount, { currency: settlement?.currency }) }}</span>
        </template>
      </el-table-column>
      <el-table-column align="center" label="扣补款" width="120">
        <template #default="{ row }">
          <div v-if="!isRowDeleted(row.id)" class="flex items-center justify-between gap-1">
            <span class="font-semibold">{{ utils.formatter.money(row.tariffFeeAmount, { currency: settlement?.currency }) }}</span>
            <el-button v-if="canEdit" :icon="Edit" size="small" type="primary" @click="openFeeEditor(row)" />
            <el-button v-if="!canEdit && row.tariffFeeAmount > 0" :icon="View" size="small" type="info" @click="openFeeViewer(row)" />
          </div>
        </template>
      </el-table-column>
      <el-table-column align="center" fixed="right" label="操作" width="100">
        <template #default="{ row }">
          <template v-if="isEditingAll">
            <el-button v-if="!isRowDeleted(row.id)" :icon="Delete" link size="small" type="danger" @click="markRowDeleted(row.id)" />
            <el-button v-if="isRowDeleted(row.id)" :icon="RefreshLeft" link size="small" type="primary" @click="unmarkRowDeleted(row.id)" />
          </template>
          <template v-else>
            <el-button v-if="canEdit" :icon="Delete" link size="small" type="danger" @click="handleRemoveShipment(row)" />
          </template>
        </template>
      </el-table-column>
    </el-table>
    <div v-else class="text-gray-400 text-center py-8">暂无出货单，请点击"添加出货单"按钮</div>

    <div class="text-right p-2 bg-gray-50 border-x border-b border-gray-200">
      <span class="text-red-600 font-bold">实际税金合计：{{ utils.formatter.money(totalAmount, { currency: settlement?.currency }) }}</span>
      <span class="ml-4 text-orange-600 font-bold">扣补款合计：{{ utils.formatter.money(totalFeeAmount, { currency: settlement?.currency }) }}</span>
    </div>

    <el-dialog v-model="showSelector" title="选择出货单" width="1200px">
      <div class="mb-4 flex gap-4">
        <el-input v-model="filterShipmentNo" clearable placeholder="出货单号筛选" style="width: 200px" @keyup.enter="loadAvailable" />
        <el-button :icon="Refresh" :loading="loadingAvailable" type="primary" @click="loadAvailable">查询</el-button>
      </div>
      <el-table ref="availableTableRef" :data="filteredAvailableShipments" border empty-text="暂无可添加的出货单" row-key="id" show-overflow-tooltip @row-click="handleAvailableRowClick" @selection-change="handleSelectionChange">
        <el-table-column align="center" type="selection" width="50" />
        <el-table-column label="出货单号" prop="no" min-width="130" />
        <el-table-column label="成本单号" min-width="130">
          <template #default="{ row }">
            {{ row.bulkCost?.no || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="走货发票号" prop="invoiceNo" min-width="120">
          <template #default="{ row }">
            {{ row.invoiceNo || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="款号" prop="style" min-width="100">
          <template #default="{ row }">
            {{ row.style?.styleNo || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="PO号" prop="bulkOrder" min-width="100">
          <template #default="{ row }">
            {{ row.bulkOrder?.po || '-' }}
          </template>
        </el-table-column>
        <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" label="船期" prop="shipDate" width="100" />
        <el-table-column label="成衣走货数量" prop="shipQuantity" width="110" align="center" />
        <el-table-column align="right" label="报关金额" width="120">
          <template #default="{ row }">
            {{ utils.formatter.money(row.totalAmount, { currency: settlement?.currency }) }}
          </template>
        </el-table-column>
        <el-table-column label="$清关单价" prop="clearanceUnitPrice" width="100" align="right">
          <template #default="{ row }">
            {{ utils.formatter.money(row.clearanceUnitPrice, { currency: 'USD' }) }}
          </template>
        </el-table-column>
        <el-table-column label="$出运单价" prop="shippingUnitPrice" width="100" align="right">
          <template #default="{ row }">
            {{ utils.formatter.money(row.shippingUnitPrice, { currency: 'USD' }) }}
          </template>
        </el-table-column>
        <el-table-column label="$结汇总额" prop="forexExchangeAmount" width="120" align="right">
          <template #default="{ row }">
            {{ utils.formatter.money(row.forexExchangeAmount, { currency: 'USD' }) }}
          </template>
        </el-table-column>
        <el-table-column label="关税税率%" prop="tariffRate" width="100" align="right">
          <template #default="{ row }">
            {{ row.tariffRate ? (row.tariffRate * 100) + '%' : '-' }}
          </template>
        </el-table-column>
        <el-table-column align="right" label="$关税" width="120">
          <template #default="{ row }">
            {{ utils.formatter.money(row.tariffAmount, { currency: 'USD' }) }}
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <div class="text-gray-600 space-x-4">
            <span>已选择 {{ selectedShipmentIds.length }} 个</span>
          </div>
          <div class="flex gap-2">
            <el-button @click="showSelector = false">取消</el-button>
            <el-button :disabled="selectedShipmentIds.length === 0" :loading="addingShipments" type="primary" @click="confirmAddShipments">确定</el-button>
          </div>
        </div>
      </template>
    </el-dialog>

    <TariffShipmentFeeEditor v-model="feeEditorVisible" :shipment="currentShipment" :settlement-id="settlementId" @saved="handleFeeSaved" />
    <TariffShipmentFeeEditor v-model="feeViewerVisible" :shipment="currentViewShipment" :settlement-id="settlementId" readonly @saved="handleFeeSaved" />
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, ref, toRef, watch } from 'vue';
import { Back, Check, Delete, Edit, Plus, Refresh, RefreshLeft, Tickets, View } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter';
import { SystemConsts } from '@/application/common/SystemConsts';
import { SystemPages } from '@/application/common/SystemPages';
import utils from '@/framework/util/Utils';
import tariffSettlementApi from '@/application/api/tariffSettlementApi';
import type { TariffSettlementDto } from '@/application/model/dto/TariffSettlementDto';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto';
import Notifier from '@/framework/util/Notifier';
import { useLoading } from '@/framework/util/UseLoading';
import TariffShipmentFeeEditor from './TariffShipmentFeeEditor.vue';

const props = withDefaults(
  defineProps<{
    settlement?: TariffSettlementDto;
    canEdit?: boolean;
  }>(),
  {
    settlement: undefined,
    canEdit: false,
  },
);

const emits = defineEmits<{ (e: 'changed'): void }>();

const settlement = toRef(props, 'settlement');
const settlementId = computed(() => settlement.value?.id);

const loading = useLoading();
const shipments = ref<BulkShipmentDto[]>([]);
const originalShipments = ref<BulkShipmentDto[]>([]);

const isEditingAll = ref(false);
const savingAll = ref(false);
const deletedRowIds = ref<Set<number>>(new Set());

const showSelector = ref(false);
const availableShipments = ref<BulkShipmentDto[]>([]);
const availableTableRef = ref<any>(null);
const selectedShipmentIds = ref<number[]>([]);
const loadingAvailable = ref(false);
const addingShipments = ref(false);
const filterShipmentNo = ref('');

const feeEditorVisible = ref(false);
const currentShipment = ref<BulkShipmentDto | null>(null);
const feeViewerVisible = ref(false);
const currentViewShipment = ref<BulkShipmentDto | null>(null);

const roundMoney = (n: number): number => Math.round(Number(n) * 100) / 100;

const totalAmount = computed(() => {
  return shipments.value.reduce((sum, s) => sum + roundMoney(s.tariffSettlementAmount || 0), 0);
});

const totalFeeAmount = computed(() => {
  return shipments.value.reduce((sum, s) => sum + roundMoney(s.tariffFeeAmount || 0), 0);
});

const loadShipments = async () => {
  if (!settlementId.value) return;
  try {
    loading.startLoading();
    shipments.value = await tariffSettlementApi.listBoundShipments(settlementId.value);
  } finally {
    loading.finishLoading();
  }
};

const sortedAvailableShipments = computed(() => {
  return [...availableShipments.value].sort((a, b) => {
    const dateA = a.shipDate ? new Date(a.shipDate).getTime() : 0;
    const dateB = b.shipDate ? new Date(b.shipDate).getTime() : 0;
    return dateB - dateA;
  });
});

const filteredAvailableShipments = computed(() => {
  if (!filterShipmentNo.value) return sortedAvailableShipments.value;
  return sortedAvailableShipments.value.filter(s => s.no?.toString().includes(filterShipmentNo.value));
});

const isRowDeleted = (shipmentId?: number) => shipmentId != null && deletedRowIds.value.has(shipmentId);

const getRowClass = ({ row }: { row: BulkShipmentDto }) => {
  if (isRowDeleted(row.id)) return 'text-gray-300 line-through';
  return '';
};

const startEditAll = () => {
  originalShipments.value = JSON.parse(JSON.stringify(shipments.value));
  deletedRowIds.value.clear();
  isEditingAll.value = true;
};

const cancelEditAll = () => {
  shipments.value = JSON.parse(JSON.stringify(originalShipments.value));
  deletedRowIds.value.clear();
  isEditingAll.value = false;
};

const markRowDeleted = (shipmentId: number) => {
  deletedRowIds.value.add(shipmentId);
};

const unmarkRowDeleted = (shipmentId: number) => {
  deletedRowIds.value.delete(shipmentId);
};

const handleSaveAll = async () => {
  if (!settlementId.value) return;

  const amountUpdates = shipments.value
    .filter(s => !isRowDeleted(s.id))
    .map(s => ({ shipmentId: s.id!, amount: s.tariffSettlementAmount ?? 0 }));

  const shipmentIdsToDelete = Array.from(deletedRowIds.value);

  try {
    savingAll.value = true;

    if (amountUpdates.length > 0) {
      await tariffSettlementApi.batchUpdateShipmentAmounts(settlementId.value, amountUpdates);
    }

    if (shipmentIdsToDelete.length > 0) {
      await tariffSettlementApi.batchRemoveShipments(settlementId.value, shipmentIdsToDelete);
    }

    Notifier.messageSuccess('已保存');
    isEditingAll.value = false;
    deletedRowIds.value.clear();
    emits('changed');
  } finally {
    savingAll.value = false;
  }
};

const loadAvailable = async () => {
  if (!settlementId.value) return;
  try {
    loadingAvailable.value = true;
    availableShipments.value = await tariffSettlementApi.listAvailableShipments(settlementId.value);
  } finally {
    loadingAvailable.value = false;
  }
};

const handleSelectionChange = (rows: BulkShipmentDto[]) => {
  selectedShipmentIds.value = rows.map(r => r.id!);
};

const handleAvailableRowClick = (row: BulkShipmentDto) => {
  availableTableRef.value?.toggleRowSelection?.(row);
};

const confirmAddShipments = async () => {
  if (selectedShipmentIds.value.length === 0 || !settlementId.value) return;
  try {
    addingShipments.value = true;
    for (const shipmentId of selectedShipmentIds.value) {
      await tariffSettlementApi.addShipment(settlementId.value, shipmentId);
    }
    Notifier.messageSuccess('已添加出货单');
    showSelector.value = false;
    selectedShipmentIds.value = [];
    emits('changed');
  } finally {
    addingShipments.value = false;
  }
};

const handleRemoveShipment = async (row: BulkShipmentDto) => {
  if (!settlementId.value || row.id == null) return;
  await Notifier.messageConfirm('确认移除该出货单吗？移除后该出货单将从结算单中解绑。');
  try {
    await tariffSettlementApi.removeShipment(settlementId.value, row.id);
    Notifier.messageSuccess('已移除出货单');
    emits('changed');
  } catch {
    Notifier.messageError('移除失败');
  }
};

const openFeeEditor = (row: BulkShipmentDto) => {
  currentShipment.value = row;
  feeEditorVisible.value = true;
};

const openFeeViewer = (row: BulkShipmentDto) => {
  currentViewShipment.value = row;
  feeViewerVisible.value = true;
};

const handleFeeSaved = () => {
  loadShipments();
  emits('changed');
};

defineExpose({ loadShipments });

watch(
  () => props.settlement?.version,
  () => {
    loadShipments();
  },
  { immediate: true },
);

watch(showSelector, val => {
  if (val) loadAvailable();
});
</script>
