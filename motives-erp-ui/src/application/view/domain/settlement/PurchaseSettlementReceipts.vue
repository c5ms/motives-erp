<template>
  <app-panel :icon="Tickets" title="">
    <template #title>
      <span>收料单</span>
      （
      <span>{{ receipts.length }} 条</span>
      ）
    </template>

    <template #buttons>
      <el-button :disabled="!canEdit" :icon="Plus" size="small" type="primary" @click="showSelector = true">添加收料单</el-button>
      <el-button :icon="Refresh" :loading="loadingReceipts" size="small" @click="loadReceipts">刷新</el-button>
    </template>

    <el-table v-if="receipts.length" :data="receipts" border empty-text="暂无收料单" row-key="id" show-overflow-tooltip size="small">
      <el-table-column label="收料单号" width="140">
        <template #default="{ row }">
          <router-link :to="{ name: SystemPages.material_receipt_mgr, query: { id: row.id } }" class="text-blue-600 hover:underline">
            {{ row.no }}
          </router-link>
        </template>
      </el-table-column>
      <el-table-column label="采购单号" prop="purchaseOrder.no" width="140" />
      <el-table-column label="供应商" prop="supplier.shortName" width="120" />
      <el-table-column label="客户" prop="customer.shortName" width="120" />
      <el-table-column label="币种" prop="purchaseOrder.currency" width="72" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
      <el-table-column label="物料类型" prop="materialCategory" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)" />
      <el-table-column label="运输责任" prop="shipmentResponsibility" align="center" width="100" :formatter="appGridFormatter.dict(BizDictionary.ShipmentResponsibility)" />
      <el-table-column label="报关责任" prop="customsResponsibility" align="center" width="110" :formatter="appGridFormatter.dict(BizDictionary.CustomsResponsibility)" />
      <el-table-column label="批次" prop="batchDate" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
      <el-table-column label="单据状态" prop="status" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialReceiptStatus)" />
      <el-table-column label="入库状态" prop="receiveStatus" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialReceiveStatus)" />
      <el-table-column label="结算状态" prop="settlementProgress" align="center" :formatter="appGridFormatter.dict(SysDictionary.SettlementProgress)" />
      <el-table-column label="条目数" width="80" align="center">
        <template #default="{ row }">
          {{ row.items?.length ?? 0 }}
        </template>
      </el-table-column>
      <el-table-column v-if="canEdit" align="center" fixed="right" label="操作" width="80">
        <template #default="{ row }">
          <el-button :disabled="row.isSettled" :icon="Delete" link type="danger" @click="handleRemove(row.id)" />
        </template>
      </el-table-column>
    </el-table>
    <div v-else class="text-gray-400 text-center py-8">暂无收料单，请点击&quot;添加收料单&quot;按钮</div>

    <el-dialog v-model="showSelector" title="选择收料单" width="900px">
      <div class="mb-4">
        <el-button :icon="Refresh" :loading="loadingAvailable" @click="loadAvailable()">刷新</el-button>
      </div>
      <el-table ref="availableTableRef" :data="availableReceipts" border empty-text="暂无可添加的收料单" row-key="id" show-overflow-tooltip @row-click="handleAvailableRowClick" @selection-change="handleSelectionChange">
        <el-table-column align="center" type="selection" width="50" />
        <el-table-column label="收料单号" prop="no" width="140" />
        <el-table-column label="采购单号" prop="purchaseOrder.no" width="140" />
        <el-table-column label="供应商" prop="supplier.shortName" width="120" />
        <el-table-column label="客户" prop="customer.shortName" width="120" />
        <el-table-column label="币种" prop="purchaseOrder.currency" width="72" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
        <el-table-column label="物料类型" prop="materialCategory" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)" />
        <el-table-column label="运输责任" prop="shipmentResponsibility" align="center" width="100" :formatter="appGridFormatter.dict(BizDictionary.ShipmentResponsibility)" />
        <el-table-column label="报关责任" prop="customsResponsibility" align="center" width="110" :formatter="appGridFormatter.dict(BizDictionary.CustomsResponsibility)" />
        <el-table-column label="批次" prop="batchDate" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
        <el-table-column label="单据状态" prop="status" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialReceiptStatus)" />
        <el-table-column label="入库状态" prop="receiveStatus" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialReceiveStatus)" />
        <el-table-column label="结算状态" prop="settlementProgress" align="center" :formatter="appGridFormatter.dict(SysDictionary.SettlementProgress)" />
        <el-table-column label="条目数" width="80" align="center">
          <template #default="{ row }">
            {{ row.items?.length ?? 0 }}
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ selectedReceiptIds.length }} 个</span>
          <div class="flex gap-2">
            <el-button @click="showSelector = false">取消</el-button>
            <el-button :disabled="selectedReceiptIds.length === 0" :loading="addingReceipts" type="primary" @click="handleConfirmAdd">确定</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import { Delete, Plus, Refresh, Tickets } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter';
import SysDictionary from '@/application/dictionary/SysDictionary';
import BizDictionary from '@/application/dictionary/BizDictionary';
import { SystemConsts } from '@/application/common/SystemConsts';
import { SystemPages } from '@/application/common/SystemPages';
import purchaseSettlementApi from '@/application/api/purchaseSettlementApi';
import Notifier from '@/framework/util/Notifier';
import type { MaterialReceiptDto } from '@/application/model/dto/MaterialReceiptDto';
import type { PurchaseSettlementDto } from '@/application/model/dto/PurchaseSettlementDto';

const props = defineProps<{
  settlement: PurchaseSettlementDto;
  canEdit: boolean;
}>();

const emits = defineEmits<{ (e: 'changed'): void }>();

const settlementId = computed(() => props.settlement?.id ?? 0);
const contractId = computed(() => props.settlement?.purchaseOrderId ?? 0);
const receipts = ref<MaterialReceiptDto[]>([]);

const showSelector = ref(false);
const availableReceipts = ref<MaterialReceiptDto[]>([]);
const availableTableRef = ref<any>(null);
const selectedReceiptIds = ref<number[]>([]);
const loadingAvailable = ref(false);
const addingReceipts = ref(false);
const loadingReceipts = ref(false);

const loadReceipts = async () => {
  if (!settlementId.value) return;
  try {
    loadingReceipts.value = true;
    receipts.value = await purchaseSettlementApi.getReceipts(settlementId.value);
  } finally {
    loadingReceipts.value = false;
  }
};

const loadAvailable = async () => {
  if (!contractId.value) return;
  try {
    loadingAvailable.value = true;
    availableReceipts.value = await purchaseSettlementApi.listAvailableReceipts(contractId.value);
  } finally {
    loadingAvailable.value = false;
  }
};

const handleSelectionChange = (selection: MaterialReceiptDto[]) => {
  selectedReceiptIds.value = selection.map(r => r.id!);
};

const handleAvailableRowClick = (row: MaterialReceiptDto) => {
  availableTableRef.value?.toggleRowSelection?.(row);
};

const handleConfirmAdd = async () => {
  if (selectedReceiptIds.value.length === 0 || !settlementId.value) return;
  try {
    addingReceipts.value = true;
    await purchaseSettlementApi.addReceipts(settlementId.value, selectedReceiptIds.value);
    Notifier.messageSuccess('已添加收料单');
    showSelector.value = false;
    selectedReceiptIds.value = [];
    emits('changed');
  } finally {
    addingReceipts.value = false;
  }
};

const handleRemove = async (receiptId: number) => {
  await Notifier.messageConfirm('确认移除该收料单吗？移除后该收料单的条目将从结算单中解绑。');
  await purchaseSettlementApi.removeReceipt(settlementId.value, receiptId);
  Notifier.messageSuccess('已移除收料单');
  emits('changed');
};

watch(showSelector, val => {
  if (val) loadAvailable();
});

watch(
  () => props.settlement?.version,
  () => {
    loadReceipts();
  },
  { immediate: true },
);
</script>
