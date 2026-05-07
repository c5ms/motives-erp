<template>
  <app-panel :icon="List">
    <template #title>
      <span>排产明细</span>
    </template>
    <template #buttons>
      <el-button :disabled="!permissions.add()" :icon="Calendar" :loading="loading.isLoading" type="primary" @click="handleAddSchedule()">添加排产计划</el-button>
      <template v-if="!isEditingItems">
        <el-button :disabled="!permissions.add()" :icon="Edit" @click="isEditingItems = true">编辑</el-button>
      </template>
      <template v-else>
        <el-button :icon="Check" :loading="loading.isLoading" type="primary" @click="handleSaveItems">保存</el-button>
        <el-button @click="handleCancelEditItems">取消</el-button>
      </template>
    </template>
    <el-table :data="items" border empty-text="暂无合同项目" row-key="id" show-overflow-tooltip native-scrollbar>
      <el-table-column align="right" label="排产编号" prop="id" width="80" />
      <el-table-column v-slot="{ row }" label="大货订单" min-width="260">
        <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder" border />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="款式" min-width="100">
        <style-cell :style="row.style" border />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="加工工厂" min-width="170">
        <factory-cell v-if="row.factory" :factory="row.factory" border show-region />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="客户" min-width="150">
        <customer-cell v-if="row.customer" :customer="row.customer" border />
      </el-table-column>
      <el-table-column v-slot="{ row }" align="right" label="数量·交期" width="150">
        <div class="rich-cell-box flex flex-col space-y-1">
          <div class="flex justify-between gap-1">
            <span class="text-gray-500 shrink-0">数量</span>
            <template v-if="isEditingItems">
              <el-input v-model.number="row.scheduleQty" type="number" />
            </template>
            <span v-else class="text-gray-800">{{ utils.formatter.number(row.scheduleQty, { digits: 0 }) || '-' }} 件</span>
          </div>
          <div class="flex justify-between gap-1">
            <span class="text-gray-500 shrink-0">交期</span>
            <template v-if="isEditingItems">
              <el-date-picker v-model="row.deliveryDate" format="YYYY-MM-DD" type="date" value-format="YYYY-MM-DD" />
            </template>
            <span v-else>{{ row.deliveryDate ? utils.formatter.date(row.deliveryDate, SystemConsts.format_date) : '-' }}</span>
          </div>
        </div>
      </el-table-column>
      <el-table-column v-slot="{ row }" align="right" label="单价·币种" width="150">
        <div class="rich-cell-box flex flex-col space-y-1">
          <div class="flex justify-between gap-1">
            <span class="text-gray-500 shrink-0">单价</span>
            <template v-if="isEditingItems">
              <el-input v-model.number="row.unitPrice" placeholder="待定" type="number" />
            </template>
            <span v-else class="text-gray-800">{{ row.unitPrice != null && row.unitPrice !== '' ? utils.formatter.money(Number(row.unitPrice), { currency: row.currency ?? props.paymentCurrency }) : '待定' }}</span>
          </div>
          <div class="flex justify-between gap-1">
            <span class="text-gray-500 shrink-0">币种</span>
            <template v-if="isEditingItems">
              <app-dict-select v-model="row.currency" :dictionary="bizDictionary.Currency" clearable placeholder="币种" />
            </template>
            <span v-else>{{ row.currency ? (bizDictionary.Currency.findLabel(row.currency) ?? '-') : '-' }}</span>
          </div>
        </div>
      </el-table-column>
      <el-table-column v-slot="{ row }" label="加工费·附加费" min-width="180">
        <div class="rich-cell-box flex flex-col space-y-0.5">
          <div class="flex items-center gap-1">
            <span class="text-gray-500 shrink-0">加工费</span>
            <span class="font-bold text-orange-600">{{ utils.formatter.money(row.productionAmount ?? 0, { currency: row.currency ?? props.paymentCurrency }) }}</span>
          </div>
          <div class="flex items-center gap-1">
            <span class="text-gray-500 shrink-0">附加费</span>
            <span class="font-bold text-orange-600">{{ utils.formatter.money(row.extraAmount ?? 0, { currency: row.currency ?? props.paymentCurrency }) }}</span>
            <el-button link :icon="List" type="primary" @click="handleShowFeesWindow(row)" />
          </div>
        </div>
      </el-table-column>
      <el-table-column v-slot="{ row }" align="center" fixed="right" label="操作" width="100">
        <el-button :disabled="!permissions.delete(row)" :icon="Delete" :loading="loading.isLoading" type="danger" @click="handleDeleteItem(row)">删除</el-button>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showFeesWindow.visible" :title="`附加费用管理 - ${showFeesWindow.item?.bulkOrder?.no || ''}`">
      <production-contract-fees v-if="showFeesWindow.item" class="h-64" :schedule="showFeesWindow.item" @saved="handleFeesWindowSaved" />
    </el-dialog>

    <el-dialog v-model="showScheduleSelector" :close-on-click-modal="false" :close-on-press-escape="false" title="选择排产计划" width="1320px">
      <div class="mb-4">
        <el-button :icon="Refresh" :loading="scheduleGrid.isLoading" type="primary" @click="loadSchedulesForSelector">刷新</el-button>
      </div>
      <el-table ref="scheduleTable" :data="scheduleGrid.rows" border empty-text="暂无可选择的排产" row-key="id" show-overflow-tooltip @selection-change="(selection: ProductionScheduleDto[]) => scheduleGrid.select(selection)" @row-click="handleScheduleRowClick">
        <el-table-column align="center" type="selection" width="55" />
        <el-table-column label="排产编号" prop="id" width="80" />
        <el-table-column v-slot="{ row }" label="订单编号" prop="bulkOrder.no" width="130">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
        </el-table-column>
        <el-table-column v-slot="{ row }" label="客户订单号" width="140">
          <span>{{ row.bulkOrder?.po || '-' }}{{ row.bulkOrder?.poItem ? '-' + row.bulkOrder.poItem : '' }}</span>
        </el-table-column>
        <el-table-column v-slot="{ row }" label="加工工厂" min-width="100">
          <span class="font-semibold text-blue-500">{{ row.factory?.shortName || '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{ row }" label="客户" min-width="100">
          <span>{{ row.customer?.shortName || '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{ row }" align="center" label="数量" width="80">
          <span>{{ utils.formatter.number(row.scheduleQty, { digits: 0 }) || '-' }}</span>
        </el-table-column>
        <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" align="center" label="排产交期" prop="deliveryDate" width="100" />
        <el-table-column :formatter="appGridFormatter.dict(BizDictionary.Currency)" align="center" label="币种" prop="currency" width="80" />
        <el-table-column v-slot="{ row }" align="right" label="排产金额" prop="totalAmount" width="100">
          <span class="font-bold text-orange-600">{{ row.totalAmount != null ? utils.formatter.money(row.totalAmount, { currency: row.currency }) : '-' }}</span>
        </el-table-column>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ scheduleGrid.selection.length }} 个排产计划</span>
          <div class="flex gap-2">
            <el-button @click="showScheduleSelector = false">取消</el-button>
            <el-button :disabled="scheduleGrid.selection.length === 0" type="primary" @click="handleConfirmScheduleSelect">确定 ({{ scheduleGrid.selection.length }})</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, useTemplateRef, watch } from 'vue';
import { Calendar, Check, Delete, Edit, List, Refresh } from '@element-plus/icons-vue';
import type { ProductionContractDto } from '@/application/model/dto/ProductionContractDto';
import AppPanel from '@/framework/component/AppPanel.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto';
import productionContractApi from '@/application/api/productionContractApi.ts';
import Notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import { get } from '@vueuse/core';
import { SystemConsts } from '@/application/common/SystemConsts';
import ProductionContractStatus from '@/application/model/enums/ProductionContractStatus.ts';
import utils from '@/framework/util/Utils.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import ProductionContractFees from '@/application/view/domain/production/ProductionContractFees.vue';
import BulkOrderCell from '@/application/view/support/cell/BulkOrderCell.vue';
import StyleCell from '@/application/view/support/cell/StyleCell.vue';
import FactoryCell from '@/application/view/support/cell/FactoryCell.vue';
import CustomerCell from '@/application/view/support/cell/CustomerCell.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';

const props = defineProps<{
  contractId?: number;
  contractStatus?: string;
  paymentCurrency?: string;
  contract?: ProductionContractDto;
}>();

const permissions = {
  add() {
    return props.contractStatus === ProductionContractStatus.DRAFT.name || props.contractStatus === ProductionContractStatus.REVOKED.name;
  },
  delete(item: ProductionScheduleDto) {
    return (props.contractStatus === ProductionContractStatus.DRAFT.name || props.contractStatus === ProductionContractStatus.REVOKED.name) && !!item.id;
  },
};

const emits = defineEmits(['saved']);

const loading = useLoading();
const items = ref<ProductionScheduleDto[]>([]);
const isEditingItems = ref(false);

const loadItems = async () => {
  if (!props.contractId) {
    items.value = [];
    return;
  }
  try {
    const rows = await productionContractApi.listSchedules(props.contractId);
    items.value = rows || [];
  } catch (e) {
    console.error('加载排产明细失败:', e);
    items.value = [];
  }
};

watch(() => props.contractId, loadItems, { immediate: true });
const showScheduleSelector = ref(false);
const scheduleGrid = useDataGrid<ProductionScheduleDto>();
const scheduleTable = useTemplateRef<{ toggleRowSelection: (row: ProductionScheduleDto) => void }>('scheduleTable');
const showFeesWindow = ref<{ visible: boolean; item: ProductionScheduleDto | null }>({ visible: false, item: null });

const handleAddSchedule = () => {
  if (!permissions.add()) {
    Notifier.messageWarning('合同已生效，不允许添加排产');
    return;
  }
  if (!props.contractId) {
    Notifier.messageWarning('请先保存合同');
    return;
  }
  showScheduleSelector.value = true;
};

const loadSchedulesForSelector = async () => {
  if (!props.contractId) {
    Notifier.messageWarning('请先保存合同');
    return;
  }
  try {
    scheduleGrid.startLoading();
    const rows = await productionContractApi.queryAvailableSchedules(props.contractId);
    scheduleGrid.updateRows(rows || []);
  } catch (error) {
    console.error('加载排产失败:', error);
    Notifier.messageError('加载排产失败');
  } finally {
    scheduleGrid.finishLoading();
  }
};

const handleScheduleRowClick = (row: ProductionScheduleDto) => {
  get(scheduleTable)?.toggleRowSelection(row);
};

const handleConfirmScheduleSelect = async () => {
  const selectedSchedules = scheduleGrid.selection;
  if (selectedSchedules.length === 0) {
    Notifier.messageWarning('请选择要添加的排产计划');
    return;
  }

  if (!props.contractId) {
    Notifier.messageWarning('请先保存合同');
    return;
  }

  try {
    loading.startLoading();
    const scheduleIds = selectedSchedules.map(schedule => schedule.id!).filter(id => id != null);
    await productionContractApi.addItemsFromSchedules(props.contractId, scheduleIds);
    Notifier.messageSuccess('添加成功');
    showScheduleSelector.value = false;
    await loadItems();
    emits('saved');
  } finally {
    loading.finishLoading();
  }
};

const handleDeleteItem = async (row: ProductionScheduleDto) => {
  if (!permissions.delete(row)) {
    Notifier.messageWarning('合同已生效，不允许删除合同项');
    return;
  }
  if (!row.id || !props.contractId) {
    return;
  }
  await Notifier.messageConfirm('确认删除该合同项吗？');
  try {
    loading.startLoading();
    await productionContractApi.removeItem(props.contractId, row.id);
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

const handleShowFeesWindow = (row: ProductionScheduleDto) => {
  showFeesWindow.value = { visible: true, item: row };
};

const handleFeesWindowSaved = async () => {
  await loadItems();
  const currentId = showFeesWindow.value.item?.id;
  if (currentId) {
    const updated = items.value.find(s => s.id === currentId);
    showFeesWindow.value = { visible: true, item: updated ?? showFeesWindow.value.item };
  }
  emits('saved');
};

const handleSaveItems = async () => {
  if (!props.contractId) return;
  const payload = items.value
    .filter(row => row.id != null)
    .map(row => ({
      id: row.id,
      scheduleQty: row.scheduleQty != null ? Number(row.scheduleQty) : null,
      unitPrice: row.unitPrice != null ? Number(row.unitPrice) : null,
      currency: row.currency || null,
      deliveryDate: row.deliveryDate || null,
    }));
  try {
    loading.startLoading();
    await productionContractApi.updateItems(props.contractId, payload);
    Notifier.messageSuccess('保存成功');
    await loadItems();
    isEditingItems.value = false;
    emits('saved');
  } finally {
    loading.finishLoading();
  }
};

const handleCancelEditItems = () => {
  isEditingItems.value = false;
  loadItems();
};
</script>
