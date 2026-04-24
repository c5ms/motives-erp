<template>
  <app-panel :icon="List">
    <template #title>
      <span>采购明细</span>
    </template>
    <template #buttons>
      <el-button :disabled="!props.contract?.$action?.edit" :icon="Calendar" :loading="loading.isLoading" type="primary" @click="handleAddSchedule()">添加采购计划</el-button>
    </template>
    <el-table :data="items" border empty-text="暂无合同项目" row-key="id" show-overflow-tooltip native-scrollbar>
      <el-table-column align="right" label="计划编号" prop="id" width="80" />
      <el-table-column v-slot="{ row }" label="业务" min-width="260">
        <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder" show-biz-type border />
        <material-purchase-order-cell v-if="row.purchaseOrder" :order="row.purchaseOrder as any" border />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="物料" min-width="300">
        <material-cell :columns="2" :material="row.material" show-main border />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="数量·金额" min-width="120">
        <div class="flex flex-col .5 rich-cell-box">
          <div class="flex items-center space-x-1">
            <span class="text-gray-500">数量</span>
            <span class="text-gray-800">{{ utils.formatter.number(row.purchaseQuantity, { digits: 2 }) || '-' }} {{ BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit) }}</span>
          </div>
          <div class="flex items-center space-x-1">
            <span class="text-gray-500">金额</span>
            <span class="font-bold text-orange-600">{{ utils.formatter.money(row.purchaseAmount ?? 0, { currency: props.contract?.currency }) }}</span>
          </div>
        </div>
      </el-table-column>
      <el-table-column v-slot="{ row }" align="center" fixed="right" label="操作" width="100">
        <el-button :disabled="!props.contract?.$action?.edit" :icon="Delete" :loading="loading.isLoading" type="danger" @click="handleDeleteItem(row)">删除</el-button>
      </el-table-column>
    </el-table>
    <purchase-contract-item-stat-line :currency="props.contract?.currency" :items="items" />
  </app-panel>
  <el-dialog v-model="showScheduleSelector" :close-on-click-modal="false" title="选择采购计划" width="1600px" align-center>
    <div class="mb-4">
      <el-button :icon="Refresh" :loading="scheduleGrid.isLoading" type="primary" @click="loadSchedulesForSelector">刷新</el-button>
    </div>
    <div class="h-200">
      <el-table ref="scheduleTable" height="100%" :data="scheduleGrid.rows" border empty-text="暂无可选择的物料计划" row-key="id" show-overflow-tooltip @selection-change="(selection: MaterialPurchaseScheduleDto[]) => scheduleGrid.select(selection)" @row-click="handleScheduleRowClick">
        <el-table-column align="center" type="selection" width="55" />
        <el-table-column label="ID" prop="id" align="center" width="60" />
        <el-table-column v-slot="{ row }" label="大货订单/采购单" min-width="140">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
          <material-purchase-order-link v-if="row.purchaseOrder?.no" :no="row.purchaseOrder.no" />
        </el-table-column>
        <el-table-column label="PO号" width="120" :formatter="formatPo" />
        <el-table-column label="订单交期" prop="bulkOrder.deliveryDate" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
        <el-table-column label="订单颜色" prop="bulkOrder.color" width="80" />
        <el-table-column label="订单数量" prop="bulkOrder.totalOrderQuantity" width="90" align="right" :formatter="appGridFormatter.number(0)" />
        <el-table-column label="供应商" prop="supplier.shortName" min-width="120" />
        <el-table-column label="开票品名" prop="material.invoiceName" min-width="150" show-overflow-tooltip />
        <el-table-column label="供应商品号" prop="material.supplierArticle" width="120" show-overflow-tooltip />
        <el-table-column label="客户品号" prop="material.customerArticle" width="120" show-overflow-tooltip />
        <el-table-column label="规格" prop="material.specification" width="100" show-overflow-tooltip />
        <el-table-column label="颜色" prop="material.color" width="80" show-overflow-tooltip />
        <el-table-column label="成分" prop="material.composition" min-width="100" show-overflow-tooltip />
        <el-table-column label="采购数量" prop="purchaseQuantity" width="100" align="right" :formatter="appGridFormatter.number(2)" />
        <el-table-column label="单价" prop="unitPrice" width="100" align="right" />
        <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialPurchaseScheduleStatus)" />
        <el-table-column label="计划金额" :formatter="appGridFormatter.moneyFromRow((row: MaterialPurchaseScheduleDto) => row.currency)" align="right" prop="purchaseAmount" width="110" />
      </el-table>
    </div>
    <template #footer>
      <div class="flex justify-between items-center">
        <span class="text-gray-600">已选择 {{ scheduleGrid.selection.length }} 个物料计划</span>
        <div class="flex gap-2">
          <el-button @click="showScheduleSelector = false">取消</el-button>
          <el-button :disabled="scheduleGrid.selection.length === 0" type="primary" @click="handleConfirmScheduleSelect">确定 ({{ scheduleGrid.selection.length }})</el-button>
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, useTemplateRef, watch } from 'vue';
import { Calendar, Delete, List, Refresh } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import MaterialPurchaseOrderLink from '@/application/view/support/link/MaterialPurchaseOrderLink.vue';
import materialPurchaseContractApi from '@/application/api/materialPurchaseContractApi.ts';
import Notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import type { MaterialPurchaseScheduleDto } from '@/application/model/dto/MaterialPurchaseScheduleDto';
import { get } from '@vueuse/core';
import utils from '@/framework/util/Utils.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import PurchaseContractItemStatLine from './MaterialPurchaseContractSchedulesStatLine.vue';
import type { MaterialPurchaseContractDto } from '@/application/model/dto/MaterialPurchaseContractDto.ts';
import BulkOrderCell from '@/application/view/support/cell/BulkOrderCell.vue';
import MaterialPurchaseOrderCell from '@/application/view/support/cell/MaterialPurchaseOrderCell.vue';
import MaterialCell from '@/application/view/support/cell/MaterialCell.vue';

const props = defineProps<{
  contract?: MaterialPurchaseContractDto;
}>();

const emits = defineEmits(['saved']);

const loading = useLoading();
const items = ref<MaterialPurchaseScheduleDto[]>([]);
const showScheduleSelector = ref(false);
const scheduleGrid = useDataGrid<MaterialPurchaseScheduleDto>();
const scheduleTable = useTemplateRef<{ toggleRowSelection: (row: MaterialPurchaseScheduleDto) => void }>('scheduleTable');

const formatPo = (row: MaterialPurchaseScheduleDto) => {
  if (!row.bulkOrder?.po) return '';
  return row.bulkOrder.poItem ? `${row.bulkOrder.po}-${row.bulkOrder.poItem}` : row.bulkOrder.po;
};

const handleAddSchedule = () => {
  if (!props.contract?.id) {
    Notifier.messageWarning('请先保存合同');
    return;
  }
  showScheduleSelector.value = true;
};

const loadItems = async () => {
  if (!props.contract?.id) {
    items.value = [];
    return;
  }
  try {
    const rows = await materialPurchaseContractApi.listSchedules(props.contract.id);
    items.value = rows || [];
  } catch (e) {
    console.error('加载采购明细失败:', e);
    items.value = [];
  }
};

const loadSchedulesForSelector = async () => {
  if (!props.contract?.id) {
    Notifier.messageWarning('请先保存合同');
    return;
  }
  try {
    scheduleGrid.startLoading();
    const rows = await materialPurchaseContractApi.queryAvailableSchedules(props.contract.id);
    scheduleGrid.updateRows(rows || []);
  } catch (error) {
    console.error('加载物料计划失败:', error);
    Notifier.messageError('加载物料计划失败');
  } finally {
    scheduleGrid.finishLoading();
  }
};

const handleScheduleRowClick = (row: MaterialPurchaseScheduleDto) => {
  get(scheduleTable)?.toggleRowSelection(row);
};

const handleConfirmScheduleSelect = async () => {
  const selectedSchedules = scheduleGrid.selection;
  if (selectedSchedules.length === 0) {
    Notifier.messageWarning('请选择要添加的物料计划');
    return;
  }

  if (!props.contract?.id) {
    Notifier.messageWarning('请先保存合同');
    return;
  }

  try {
    loading.startLoading();
    const scheduleIds = selectedSchedules.map(schedule => schedule.id!).filter(id => id != null);
    await materialPurchaseContractApi.addItemsFromSchedules(props.contract.id, scheduleIds);
    Notifier.messageSuccess('添加成功');
    showScheduleSelector.value = false;
    await loadItems();
    emits('saved');
  } finally {
    loading.finishLoading();
  }
};

const handleDeleteItem = async (row: MaterialPurchaseScheduleDto) => {
  if (!row.id || !props.contract?.id) {
    return;
  }
  await Notifier.messageConfirm('确认删除该合同项吗？');
  try {
    loading.startLoading();
    await materialPurchaseContractApi.removeItem(props.contract.id, row.id);
    Notifier.messageSuccess('删除成功');
    await loadItems();
    emits('saved');
  } finally {
    loading.finishLoading();
  }
};

watch(
  () => showScheduleSelector.value,
  show => {
    if (show) {
      loadSchedulesForSelector();
    } else {
      scheduleGrid.clear();
    }
  },
);

watch(() => props.contract?.version, loadItems, { immediate: true });
</script>
