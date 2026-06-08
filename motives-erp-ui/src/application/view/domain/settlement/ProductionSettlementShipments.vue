<template>
  <app-panel :icon="Tickets" :is-loading="loading.isLoading" title="">
    <template #title>
      <span>走货计划</span>
      （
      <span>{{ shipments.length }} 条</span>
      ）
    </template>

    <template #buttons>
      <el-button :disabled="!canEdit" :icon="Plus" size="small" type="primary" @click="showSelector = true">添加走货计划</el-button>
      <el-button :icon="Refresh" size="small" @click="loadShipments()">刷新</el-button>
    </template>

    <el-table v-if="shipments.length > 0" :data="shipments" border empty-text="暂无走货计划" row-key="id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column align="center" label="走货ID" prop="id" width="80" />
      <el-table-column label="走货状态" prop="isShipped" align="center" width="85" :formatter="appGridFormatter.yesOrNo('已走货', '待走货')" />
      <el-table-column align="center" label="核料状态" width="90">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.MaterialReturnProgress" :value="row.materialReturnProgress" />
        </template>
      </el-table-column>
      <el-table-column label="最后一批" prop="isFinal" align="center" width="85" :formatter="appGridFormatter.yesOrNo('最后一批', '分批出货')" />
      <el-table-column label="订单号" min-width="120">
        <template #default="{ row }">
          {{ row.bulkOrder?.no || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="客户PO" min-width="120">
        <template #default="{ row }">
          {{ row.bulkOrder?.po || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="子单号" min-width="100">
        <template #default="{ row }">
          {{ row.bulkOrder?.poItem || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="款号" width="100">
        <template #default="{ row }">
          {{ row.style?.bulkStyleNo || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="款名" min-width="100">
        <template #default="{ row }">
          {{ row.style?.styleName || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="季节" width="80">
        <template #default="{ row }">
          {{ row.style?.styleSeason || '-' }}
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" label="出货日期" prop="shipDate" width="100" />
      <el-table-column align="right" label="出货数量" prop="shipQuantity" width="80" />
      <el-table-column align="right" label="结算单价" width="100">
        <template #default="{ row }">
          <el-input-number v-if="isEditing(row.id)" v-model="row.settledUnitPrice" :controls="false" :precision="2" size="small" @change="handleItemChange(row)" />
          <span v-else class="font-semibold">{{ utils.formatter.money(row.settledUnitPrice) }}</span>
        </template>
      </el-table-column>
      <el-table-column align="right" label="结算金额" width="100">
        <template #default="{ row }">
          <span class="font-semibold">{{ utils.formatter.money(row.settledAmount) }}</span>
        </template>
      </el-table-column>
      <el-table-column align="center" label="扣补款" width="120">
        <template #default="{ row }">
          <div class="flex items-center justify-between gap-1">
            <span class="font-semibold">{{ utils.formatter.money(row.totalFeeAmount) }}</span>
            <el-button v-if="canEdit" :icon="Edit" size="small" type="primary" @click="openFeeEditor(row)" />
            <el-button v-if="!canEdit && row.totalFeeAmount > 0" :icon="View" size="small" type="info" @click="openFeeViewer(row)" />
          </div>
        </template>
      </el-table-column>
      <el-table-column align="right" label="费用分摊" width="100">
        <template #default="{ row }">
          <span class="font-semibold">{{ utils.formatter.money(row.allocatedFeeAmount) }}</span>
        </template>
      </el-table-column>
      <el-table-column align="right" label="发票单价" width="100">
        <template #default="{ row }">
          <span class="font-semibold text-orange-600">{{ formatInvoicePrice(row.invoiceUnitPrice) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="差异原因" min-width="120" prop="settlementRemark">
        <template #default="{ row }">
          <el-input v-if="isEditing(row.id)" v-model="row.settlementRemark" maxlength="200" placeholder="选填" size="small" />
          <span v-else>{{ row.settlementRemark || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column align="center" fixed="right" label="操作" width="90">
        <template #default="{ row }">
          <el-button v-if="!isEditing(row.id) && canEdit" :icon="Edit" size="small" type="primary" @click="startEdit(row.id)" />
          <el-button v-if="!isEditing(row.id) && canEdit" :icon="Delete" link size="small" type="danger" @click="handleRemoveShipment(row)" />
          <template v-else-if="isEditing(row.id)">
            <el-button :icon="Check" :loading="savingId === row.id" size="small" type="success" @click="handleSaveShipment(row)" />
            <el-button :icon="RefreshLeft" size="small" @click="cancelEdit(row.id)" />
          </template>
        </template>
      </el-table-column>
    </el-table>
    <div v-else class="text-gray-400 text-center py-8">暂无走货计划，请点击"添加走货计划"按钮</div>

    <div class="text-right p-2 bg-gray-50 border-x border-b border-gray-200">
      <span class="text-red-600 font-bold">结算金额合计：{{ utils.formatter.money(totalSettledAmount) }}</span>
    </div>

    <div class="text-xs text-gray-500 p-2 bg-yellow-50 border-x border-b border-gray-200 space-y-1">
      <div>
        <span class="font-semibold text-orange-600">发票单价</span>
        = (结算金额 + 扣补款 + 费用分摊) / 结算数量，用于加工厂开票
      </div>
      <div class="text-amber-700 font-semibold">⚠ 重要：扣补款和费用分摊会影响发票单价，请确保录入正确</div>
    </div>

    <el-dialog v-model="showSelector" title="选择走货计划" width="1200px">
      <div class="mb-4">
        <el-button :icon="Refresh" :loading="loadingAvailable" @click="loadAvailable()">刷新</el-button>
      </div>
      <el-table ref="availableTableRef" :data="sortedAvailableShipments" border empty-text="暂无可添加的走货计划" row-key="id" show-overflow-tooltip @row-click="handleAvailableRowClick" @selection-change="handleSelectionChange">
        <el-table-column align="center" type="selection" width="50" />
        <el-table-column align="center" label="走货ID" prop="id" width="70" />
        <el-table-column align="center" label="核料状态" width="80">
          <template #default="{ row }">
            <app-dict-render :dictionary="SysDictionary.MaterialReturnProgress" :value="row.materialReturnProgress" />
          </template>
        </el-table-column>
        <el-table-column label="订单号" min-width="110">
          <template #default="{ row }">
            {{ row.bulkOrder?.no || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="客户PO" min-width="110">
          <template #default="{ row }">
            {{ row.bulkOrder?.po || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="子单号" min-width="90">
          <template #default="{ row }">
            {{ row.bulkOrder?.poItem || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="款号" width="90">
          <template #default="{ row }">
            {{ row.style?.bulkStyleNo || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="款名" min-width="90">
          <template #default="{ row }">
            {{ row.style?.styleName || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="季节" width="70">
          <template #default="{ row }">
            {{ row.style?.styleSeason || '-' }}
          </template>
        </el-table-column>
        <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" label="出货日期" prop="shipDate" width="100" />
        <el-table-column align="right" label="出货数量" prop="shipQuantity" width="80" />
        <el-table-column align="right" label="排产单价" width="100">
          <template #default="{ row }">
            {{ utils.formatter.money(row.productionSchedule?.unitPrice) }}
          </template>
        </el-table-column>
        <el-table-column align="right" label="预估金额" width="100">
          <template #default="{ row }">
            {{ utils.formatter.money(calcEstimatedAmount(row) ?? undefined) }}
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <div class="text-gray-600 space-x-4">
            <span>已选择 {{ selectedShipmentIds.length }} 个</span>
            <span>
              数量合计:
              <b>{{ selectedQuantityTotal }}</b>
            </span>
            <span>
              预估金额合计:
              <b class="text-red-500">{{ utils.formatter.money(selectedAmountTotal) }}</b>
            </span>
          </div>
          <div class="flex gap-2">
            <el-button @click="showSelector = false">取消</el-button>
            <el-button :disabled="selectedShipmentIds.length === 0" :loading="addingShipments" type="primary" @click="confirmAddShipments">确定</el-button>
          </div>
        </div>
      </template>
    </el-dialog>

    <BulkShipmentFeeEditor v-model="feeEditorVisible" :shipment="currentShipment" :settlement-id="settlementId" @saved="handleFeeSaved" />
    <BulkShipmentFeeEditor v-model="feeViewerVisible" :shipment="currentViewShipment" :settlement-id="settlementId" readonly @saved="handleFeeSaved" />
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, ref, toRef, watch } from 'vue';
import { Check, Delete, Edit, Plus, Refresh, RefreshLeft, Tickets, View } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter';
import { SystemConsts } from '@/application/common/SystemConsts';
import SysDictionary from '@/application/dictionary/SysDictionary';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import utils from '@/framework/util/Utils';
import productionSettlementApi from '@/application/api/productionSettlementApi';
import type { ProductionSettlementDto } from '@/application/model/dto/ProductionSettlementDto';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto.ts';
import Notifier from '@/framework/util/Notifier';
import { useLoading } from '@/framework/util/UseLoading';
import BulkShipmentFeeEditor from './BulkShipmentFeeEditor.vue';

const props = withDefaults(
  defineProps<{
    settlement?: ProductionSettlementDto;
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
const editingShipmentIds = ref<Set<number>>(new Set());
const savingId = ref<number | null>(null);

const showSelector = ref(false);
const availableShipments = ref<BulkShipmentDto[]>([]);
const availableTableRef = ref<any>(null);
const selectedShipmentIds = ref<number[]>([]);
const loadingAvailable = ref(false);
const addingShipments = ref(false);

const feeEditorVisible = ref(false);
const currentShipment = ref<BulkShipmentDto | null>(null);
const feeViewerVisible = ref(false);
const currentViewShipment = ref<BulkShipmentDto | null>(null);

const roundMoney = (n: number): number => Math.round(Number(n) * 100) / 100;

const totalSettledAmount = computed(() => {
  return shipments.value.reduce((sum, s) => sum + roundMoney(s.settledAmount || 0), 0);
});

const loadShipments = async () => {
  if (!settlementId.value) return;
  try {
    loading.startLoading();
    shipments.value = await productionSettlementApi.listBoundShipments(settlementId.value);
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

const calcEstimatedAmount = (row: BulkShipmentDto) => {
  const qty = row.shipQuantity || 0;
  const price = row.productionSchedule?.unitPrice;
  if (!price) return null;
  return qty * price;
};

const selectedQuantityTotal = computed(() => {
  return availableShipments.value.filter(s => selectedShipmentIds.value.includes(s.id!)).reduce((sum, s) => sum + (s.shipQuantity || 0), 0);
});

const selectedAmountTotal = computed(() => {
  return availableShipments.value.filter(s => selectedShipmentIds.value.includes(s.id!)).reduce((sum, s) => sum + roundMoney(calcEstimatedAmount(s) || 0), 0);
});

const isEditing = (shipmentId?: number) => shipmentId != null && editingShipmentIds.value.has(shipmentId);

const startEdit = (shipmentId: number) => {
  editingShipmentIds.value.add(shipmentId);
};

const cancelEdit = (shipmentId: number) => {
  editingShipmentIds.value.delete(shipmentId);
};

const handleRowDblClick = (row: BulkShipmentDto) => {
  if (!isEditing(row.id) && props.canEdit) {
    startEdit(row.id!);
  }
};

const handleItemChange = (row: BulkShipmentDto) => {
  const qty = row.settledQty ?? row.shipQuantity ?? 0;
  const price = row.settledUnitPrice ?? 0;
  row.settledAmount = Math.round(qty * price * 100) / 100;
};

const handleSaveShipment = async (row: BulkShipmentDto) => {
  if (!settlementId.value || row.id == null) return;
  try {
    savingId.value = row.id;
    await productionSettlementApi.updateSettlementInfo(settlementId.value, row.id, row.settledUnitPrice || 0, row.settlementRemark);
    editingShipmentIds.value.delete(row.id);
    Notifier.messageSuccess('走货计划结算信息已保存');
    emits('changed');
  } finally {
    savingId.value = null;
  }
};

const loadAvailable = async () => {
  if (!settlementId.value) return;
  try {
    loadingAvailable.value = true;
    availableShipments.value = await productionSettlementApi.listAvailableShipments(settlementId.value);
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
      await productionSettlementApi.addShipment(settlementId.value, shipmentId);
    }
    Notifier.messageSuccess('已添加走货计划');
    showSelector.value = false;
    selectedShipmentIds.value = [];
    emits('changed');
  } finally {
    addingShipments.value = false;
  }
};

const handleRemoveShipment = async (row: BulkShipmentDto) => {
  if (!settlementId.value || row.id == null) return;
  await Notifier.messageConfirm('确认移除该走货计划吗？移除后该走货计划将从结算单中解绑。');
  try {
    await productionSettlementApi.removeShipment(settlementId.value, row.id);
    Notifier.messageSuccess('已移除走货计划');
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

const formatInvoicePrice = (v?: number) => {
  if (v == null || v === 0) return '-';
  return v;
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
