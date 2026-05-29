<template>
  <app-panel :icon="List" :is-loading="loading.isLoading" title="">
    <template #title>
      <span>收料条目</span>
      （
      <span>{{ items.length }} 条</span>
      ）
    </template>
    <template #buttons>
      <el-button :icon="Refresh" @click="loadItems()">刷新</el-button>
    </template>

    <el-table v-if="items.length > 0" :data="items" border empty-text="暂无收料条目，请点击添加收料单按钮" row-key="id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column label="收料单号" prop="materialReceiptNo" width="150" />
      <el-table-column label="批次日期" prop="materialReceiptBatchDate" width="100" />
      <el-table-column label="物料" min-width="200">
        <template #default="{ row }">
          <div class="text-xs leading-relaxed">
            <div class="font-semibold">{{ row.material?.invoiceName || '-' }}</div>
            <div class="text-gray-500 flex flex-wrap gap-x-2">
              <span v-if="row.material?.supplierArticle">供应商品号: {{ row.material.supplierArticle }}</span>
              <span v-if="row.material?.customerArticle">客户品号: {{ row.material.customerArticle }}</span>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="收料数量" prop="expectedQty" width="80" />
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="入库数量" prop="receiveQty" width="80" />
      <el-table-column align="right" label="结算数量" prop="settledQty" width="90">
        <template #default="{ row }">
          <el-input v-if="isEditing(row.id)" v-model.number="row.settledQty" size="small" type="number" @change="handleItemChange(row)" />
          <span v-else class="font-semibold">{{ utils.formatter.number(row.settledQty, { digits: 2 }) }}</span>
        </template>
      </el-table-column>
      <el-table-column align="right" label="结算单价" prop="settledUnitPrice" width="90">
        <template #default="{ row }">
          <span class="font-semibold">{{ utils.formatter.money(row.settledUnitPrice, { currency: currency }) }}</span>
        </template>
      </el-table-column>
      <el-table-column align="right" label="结算金额" prop="settledAmount" width="90">
        <template #default="{ row }">
          <span class="font-semibold">{{ utils.formatter.money(row.settledAmount, { currency: currency }) }}</span>
        </template>
      </el-table-column>
      <el-table-column align="center" label="扣补款" width="120">
        <template #default="{ row }">
          <div class="flex items-center justify-between gap-1">
            <span class="font-semibold">{{ utils.formatter.money(row.totalFeeAmount, { currency: currency }) }}</span>
            <el-button v-if="canEdit" :icon="Edit" size="small" type="primary" @click="openFeeEditor(row)" />
            <el-button v-if="!canEdit && row.totalFeeAmount > 0" :icon="View" size="small" type="info" @click="openFeeViewer(row)" />
          </div>
        </template>
      </el-table-column>
      <el-table-column align="right" label="费用分摊" width="100">
        <template #default="{ row }">
          <span class="font-semibold">{{ utils.formatter.money(row.allocatedFeeAmount, { currency: currency }) }}</span>
        </template>
      </el-table-column>
      <el-table-column align="right" label="开票单价" prop="invoiceUnitPrice" width="120">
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
      <el-table-column align="center" fixed="right" label="操作" width="70">
        <template #default="{ row }">
          <el-button v-if="!isEditing(row.id) && canEdit" :icon="Edit" size="small" type="primary" @click="startEdit(row.id)" />
          <template v-else-if="isEditing(row.id)">
            <el-button :icon="Check" :loading="savingId === row.id" size="small" type="success" @click="handleSaveItem(row)" />
            <el-button :icon="RefreshLeft" size="small" @click="cancelEdit(row.id)" />
          </template>
        </template>
      </el-table-column>
    </el-table>
    <div v-else class="text-gray-400 text-center py-8">暂无收料条目，请点击"添加收料单"按钮</div>

    <div class="text-right p-2 bg-gray-50 border-x border-b border-gray-200">
      <span class="text-red-600 font-bold">结算金额合计：{{ utils.formatter.money(settledAmountSummary, { currency: currency }) }}</span>
    </div>

    <div class="text-xs text-gray-500 p-2 bg-yellow-50 border-x border-b border-gray-200 space-y-1">
      <div>
        <span class="font-semibold text-orange-600">开票单价</span>
        = (结算金额 + 扣补款 + 费用分摊) / 结算数量，用于供应商开票
      </div>
      <div class="text-amber-700 font-semibold">⚠ 重要：扣补款和费用分摊会影响开票单价，请确保录入正确</div>
    </div>

    <MaterialBatchFeeEditor v-model="feeEditorVisible" :currency="currency" :item="currentEditingItem" :settlement-id="settlementId" @saved="handleFeeSaved" />
    <MaterialBatchFeeEditor v-model="feeViewerVisible" :currency="currency" :item="currentViewItem" :settlement-id="settlementId" readonly @saved="handleFeeSaved" />
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import { Check, Edit, List, Refresh, RefreshLeft, View } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter';
import utils from '@/framework/util/Utils';
import purchaseSettlementApi from '@/application/api/purchaseSettlementApi';
import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto';
import type { PurchaseSettlementItemSettleCommand } from '@/application/model/command/PurchaseSettlementItemSettleCommand';
import type { PurchaseSettlementDto } from '@/application/model/dto/PurchaseSettlementDto';
import Notifier from '@/framework/util/Notifier';
import { useLoading } from '@/framework/util/UseLoading';
import MaterialBatchFeeEditor from './MaterialBatchFeeEditor.vue';

const props = defineProps<{
  settlement: PurchaseSettlementDto;
  canEdit: boolean;
}>();

const emits = defineEmits<{ (e: 'changed'): void }>();

const loading = useLoading();
const items = ref<MaterialBatchDto[]>([]);
const editingItemIds = ref<Set<number>>(new Set());
const savingId = ref<number | null>(null);
const feeEditorVisible = ref(false);
const currentEditingItem = ref<MaterialBatchDto | undefined>(undefined);
const feeViewerVisible = ref(false);
const currentViewItem = ref<MaterialBatchDto | undefined>(undefined);

const settlementId = computed(() => props.settlement?.id ?? 0);
const contractId = computed(() => props.settlement?.purchaseOrderId ?? 0);
const currency = computed(() => props.settlement?.purchaseOrder?.currency ?? '');

const roundMoney = (n: number): number => Math.round(Number(n) * 100) / 100;

const settledAmountSummary = computed(() => {
  return items.value.reduce((sum, row) => sum + roundMoney(row.settledAmount ?? 0), 0);
});

const loadItems = async () => {
  if (!settlementId.value) return;
  try {
    loading.startLoading();
    items.value = await purchaseSettlementApi.listBoundBatches(settlementId.value);
  } finally {
    loading.finishLoading();
  }
};

const isEditing = (itemId?: number) => itemId != null && editingItemIds.value.has(itemId);

const startEdit = (itemId: number) => {
  editingItemIds.value.add(itemId);
};

const cancelEdit = (itemId: number) => {
  editingItemIds.value.delete(itemId);
};

const handleRowDblClick = (row: MaterialBatchDto) => {
  if (!isEditing(row.id) && props.canEdit) {
    startEdit(row.id!);
  }
};

const handleItemChange = (row: MaterialBatchDto) => {
  const qty = row.settledQty ?? 0;
  const price = row.settledUnitPrice ?? 0;
  row.settledAmount = Math.round(qty * price * 100) / 100;
};

const handleSaveItem = async (row: MaterialBatchDto) => {
  if (!settlementId.value || row.id == null) return;
  try {
    savingId.value = row.id;
    const command: PurchaseSettlementItemSettleCommand = {
      settlementId: settlementId.value,
      items: [
        {
          materialBatchId: row.id,
          settledQty: row.settledQty ?? 0,
          settledUnitPrice: row.settledUnitPrice ?? 0,
          settlementRemark: row.settlementRemark,
        },
      ],
    };
    await purchaseSettlementApi.settleItems(settlementId.value, command);
    editingItemIds.value.delete(row.id);
    Notifier.messageSuccess('结算条目已保存');
    emits('changed');
  } finally {
    savingId.value = null;
  }
};

const openFeeEditor = (row: MaterialBatchDto) => {
  currentEditingItem.value = row;
  feeEditorVisible.value = true;
};

const openFeeViewer = (row: MaterialBatchDto) => {
  currentViewItem.value = row;
  feeViewerVisible.value = true;
};

const handleFeeSaved = () => {
  loadItems();
  emits('changed');
};

const formatInvoicePrice = (v?: number) => {
  if (v == null || v === 0) return '-';
  return v;
};

defineExpose({ loadItems });

watch(
  () => props.settlement?.version,
  () => {
    loadItems();
  },
  { immediate: true },
);
</script>
