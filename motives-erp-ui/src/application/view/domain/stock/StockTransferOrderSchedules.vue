<template>
  <app-panel :icon="List" title="调拨明细">
    <template #buttons>
      <el-button :disabled="!canAdd()" :icon="Plus" :loading="loading.isLoading" type="primary" @click="handleAdd">添加调拨计划</el-button>
    </template>
    <el-table :data="items" border empty-text="暂无调拨明细" row-key="id" show-overflow-tooltip>
      <el-table-column label="ID" prop="id" align="center" width="70" />
      <el-table-column label="状态" prop="transferStatus" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialTransferScheduleStatus)" />
      <el-table-column label="客户" prop="customer.shortName" min-width="100" />
      <el-table-column label="大货订单" min-width="140" v-slot="{ row }">
        <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
      </el-table-column>
      <el-table-column label="供应商" prop="supplier.shortName" min-width="120" />
      <el-table-column label="开票品名" prop="material.invoiceName" min-width="150" />
      <el-table-column label="供应商品号" prop="material.supplierArticle" width="120" />
      <el-table-column label="客户品号" prop="material.customerArticle" width="120" />
      <el-table-column label="规格" prop="material.specification" width="100" />
      <el-table-column label="颜色" prop="material.color" width="80" />
      <el-table-column label="成分" prop="material.composition" min-width="100" />
      <el-table-column label="调出工厂" prop="originalFactory.shortName" width="120" />
      <el-table-column label="调入工厂" prop="receiveFactory.shortName" width="120" />
      <el-table-column label="产线物料需求" min-width="180" v-slot="{ row }">
        <span v-if="row.productionMaterialRequest">
          {{ row.productionMaterialRequest.bulkOrderNo ?? '-' }} / {{ row.productionMaterialRequest.factory?.shortName ?? '-' }}
        </span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="调拨数量" prop="transferQty" width="100" align="right" :formatter="appGridFormatter.number(2)" />
      <el-table-column label="单价" prop="unitPrice" width="80" align="right" />
      <el-table-column label="备注" prop="remark" min-width="120" />
      <el-table-column v-if="canRemove()" align="center" fixed="right" label="操作" width="90">
        <template #default="{ row }">
          <el-button :icon="Delete" type="danger" @click="handleRemove(row)">移除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showSelector" :close-on-click-modal="false" title="选择可调拨计划" width="1400px" align-center>
      <div class="mb-2">
        <el-button :icon="Refresh" :loading="availableGrid.isLoading" type="primary" @click="loadAvailable">刷新</el-button>
      </div>
      <el-table :data="availableGrid.rows" border empty-text="暂无可添加的调拨计划（未关联调拨单的、带 stockId 的计划）" highlight-current-row row-key="id" height="400" show-overflow-tooltip @selection-change="(selection: MaterialTransferScheduleDto[]) => availableGrid.select(selection)">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="ID" prop="id" width="70" align="center" />
        <el-table-column label="状态" prop="transferStatus" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialTransferScheduleStatus)" />
        <el-table-column label="客户" prop="customer.shortName" min-width="100" />
        <el-table-column label="大货订单" min-width="140" v-slot="{ row }">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
        </el-table-column>
        <el-table-column label="供应商" prop="supplier.shortName" min-width="120" />
        <el-table-column label="开票品名" prop="material.invoiceName" min-width="150" />
        <el-table-column label="供应商品号" prop="material.supplierArticle" width="120" />
        <el-table-column label="客户品号" prop="material.customerArticle" width="120" />
        <el-table-column label="规格" prop="material.specification" width="100" />
        <el-table-column label="颜色" prop="material.color" width="80" />
        <el-table-column label="成分" prop="material.composition" min-width="100" />
        <el-table-column label="调出工厂" prop="originalFactory.shortName" width="120" />
        <el-table-column label="调入工厂" prop="receiveFactory.shortName" width="120" />
        <el-table-column label="调拨数量" prop="transferQty" width="100" align="right" :formatter="appGridFormatter.number(2)" />
        <el-table-column label="单价" prop="unitPrice" width="80" align="right" />
        <el-table-column label="备注" prop="remark" min-width="120" />
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选 {{ availableGrid.selection.length }} 条</span>
          <div class="flex gap-2">
            <el-button @click="showSelector = false">取消</el-button>
            <el-button :disabled="availableGrid.selection.length === 0" type="primary" @click="handleConfirmSelect">确定</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Delete, List, Plus, Refresh } from '@element-plus/icons-vue';
import stockTransferOrderApi from '@/application/api/stockTransferOrderApi.ts';
import type { MaterialTransferScheduleDto } from '@/application/model/dto/MaterialTransferScheduleDto.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import Notifier from '@/framework/util/Notifier.ts';
import AppPanel from '@/framework/component/AppPanel.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';

const props = defineProps<{
  orderId: number;
  orderStatus?: string;
}>();

const emits = defineEmits<{ saved: [] }>();

const DRAFT = 'DRAFT';
const canAdd = () => props.orderStatus === DRAFT && !!props.orderId;
const canRemove = () => props.orderStatus === DRAFT && !!props.orderId;

const loading = useLoading();
const items = ref<MaterialTransferScheduleDto[]>([]);
const showSelector = ref(false);
const availableGrid = useDataGrid<MaterialTransferScheduleDto>();

const loadItems = async () => {
  if (!props.orderId) {
    items.value = [];
    return;
  }
  try {
    items.value = (await stockTransferOrderApi.listSchedules(props.orderId)) ?? [];
  } catch {
    items.value = [];
  }
};

const loadAvailable = async () => {
  if (!props.orderId) return;
  try {
    availableGrid.startLoading();
    const rows = await stockTransferOrderApi.queryAvailableSchedules(props.orderId);
    availableGrid.updateRows(rows ?? []);
  } catch {
    availableGrid.clear();
  } finally {
    availableGrid.finishLoading();
  }
};

const handleAdd = () => {
  showSelector.value = true;
};

const handleConfirmSelect = async () => {
  const selection = availableGrid.selection;
  if (selection.length === 0) return;
  try {
    loading.startLoading();
    await stockTransferOrderApi.addItemsFromSchedules(props.orderId, selection.map(r => r.id!).filter(Boolean));
    Notifier.messageSuccess('已添加');
    showSelector.value = false;
    await loadItems();
    emits('saved');
  } finally {
    loading.finishLoading();
  }
};

const handleRemove = async (row: MaterialTransferScheduleDto) => {
  if (!row.id || !canRemove()) return;
  await Notifier.messageConfirm('确认从本单移除该调拨计划？');
  try {
    loading.startLoading();
    await stockTransferOrderApi.removeItem(props.orderId, row.id);
    Notifier.messageSuccess('已移除');
    await loadItems();
    emits('saved');
  } finally {
    loading.finishLoading();
  }
};

watch(() => props.orderId, loadItems, { immediate: true });
watch(showSelector, v => {
  if (v) loadAvailable();
  else availableGrid.clear();
});
</script>
