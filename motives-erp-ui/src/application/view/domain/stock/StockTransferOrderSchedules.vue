<template>
  <app-panel :icon="List" title="调拨明细">
    <template #buttons>
      <el-button :disabled="!canAdd()" :icon="Plus" :loading="loading.isLoading" type="primary" @click="handleAdd">添加调拨计划</el-button>
    </template>
    <el-table :data="items" border empty-text="暂无调拨明细" row-key="id" show-overflow-tooltip>
      <el-table-column label="ID" prop="id" align="center" width="70"/>
      <el-table-column label="调出" min-width="120">
        <template #default="{ row }">
          <factory-cell v-if="row.originalFactory" :factory="row.originalFactory"/>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="调入" min-width="120">
        <template #default="{ row }">
          <factory-cell v-if="row.receiveFactory" :factory="row.receiveFactory"/>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="物料" min-width="260">
        <template #default="{ row }">
          <material-cell v-if="row.material" :columns="2" :material="row.material" show-main/>
        </template>
      </el-table-column>
      <el-table-column label="调拨数量" width="140" align="right">
        <template #default="{ row }">
          {{ utils.formatter.number(row.transferQty, { digits: 2 }) ?? '-' }}
          {{ row.material?.purchaseUnit ? BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) : '' }}
        </template>
      </el-table-column>
      <el-table-column v-if="canRemove()" align="center" fixed="right" label="操作" width="90">
        <template #default="{ row }">
          <el-button :icon="Delete" type="danger" @click="handleRemove(row)">移除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showSelector" :close-on-click-modal="false" title="选择可调拨计划" width="90%">
      <div class="mb-2">
        <el-button :icon="Refresh" :loading="availableGrid.isLoading" type="primary" @click="loadAvailable">刷新</el-button>
      </div>
      <el-table
        :data="availableGrid.rows"
        border
        empty-text="暂无可添加的调拨计划（未关联调拨单的、带 stockId 的计划）"
        highlight-current-row
        row-key="id"
        max-height="400"
        @selection-change="(selection: MaterialTransferDto[]) => availableGrid.select(selection)"
      >
        <el-table-column type="selection" width="55" align="center"/>
        <el-table-column label="ID" prop="id" width="70" align="center"/>
        <el-table-column label="调出工厂" min-width="120">
          <template #default="{ row }">
            <factory-cell v-if="row.originalFactory" :factory="row.originalFactory"/>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="调入工厂" min-width="120">
          <template #default="{ row }">
            <factory-cell v-if="row.receiveFactory" :factory="row.receiveFactory"/>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="物料" min-width="220">
          <template #default="{ row }">
            <material-cell v-if="row.material" :columns="1" :material="row.material" show-main/>
          </template>
        </el-table-column>
        <el-table-column label="调拨数量" width="100" align="right">
          <template #default="{ row }">
            {{ utils.formatter.number(row.transferQty, { digits: 2 }) }}
            {{ row.material?.purchaseUnit ? BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) : '' }}
          </template>
        </el-table-column>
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
import type { MaterialTransferDto } from '@/application/model/dto/MaterialTransferDto.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import Notifier from '@/framework/util/Notifier.ts';
import utils from '@/framework/util/Utils.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import MaterialCell from '@/application/view/support/cell/MaterialCell.vue';
import FactoryCell from '@/application/view/support/cell/FactoryCell.vue';
import AppPanel from '@/framework/component/AppPanel.vue';

const props = defineProps<{
  orderId: number;
  orderStatus?: string;
}>();

const emits = defineEmits<{ saved: [] }>();

const DRAFT = 'DRAFT';
const canAdd = () => props.orderStatus === DRAFT && !!props.orderId;
const canRemove = () => props.orderStatus === DRAFT && !!props.orderId;

const loading = useLoading();
const items = ref<MaterialTransferDto[]>([]);
const showSelector = ref(false);
const availableGrid = useDataGrid<MaterialTransferDto>();

const loadItems = async () => {
  if (!props.orderId) {
    items.value = [];
    return;
  }
  try {
    items.value = await stockTransferOrderApi.listSchedules(props.orderId) ?? [];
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
    await stockTransferOrderApi.addItemsFromSchedules(props.orderId, selection.map((r) => r.id!).filter(Boolean));
    Notifier.messageSuccess('已添加');
    showSelector.value = false;
    await loadItems();
    emits('saved');
  } finally {
    loading.finishLoading();
  }
};

const handleRemove = async (row: MaterialTransferDto) => {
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
watch(showSelector, (v) => {
  if (v) loadAvailable();
  else availableGrid.clear();
});
</script>
