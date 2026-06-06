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
      <el-table-column label="订单编号" width="130">
        <template #default="{ row }">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
        </template>
      </el-table-column>
      <el-table-column label="客户订单号" width="140">
        <template #default="{ row }">
          {{ row.bulkOrder?.po || '-' }}{{ row.bulkOrder?.poItem ? '-' + row.bulkOrder.poItem : '' }}
        </template>
      </el-table-column>
      <el-table-column label="订单交期" width="100">
        <template #default="{ row }">
          {{ row.bulkOrder?.deliveryDate ? utils.formatter.date(row.bulkOrder.deliveryDate, SystemConsts.format_date) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="订单颜色" prop="bulkOrder.color" width="80" />
      <el-table-column label="订单数量" width="100" align="right">
        <template #default="{ row }">
          {{ utils.formatter.number(row.bulkOrder?.totalOrderQuantity || 0, { digits: 0 }) }}
        </template>
      </el-table-column>
      <el-table-column label="大货款号" prop="style.bulkStyleNo" width="120" />
      <el-table-column label="季节" prop="style.styleSeason" width="80" />
      <el-table-column label="年份" prop="style.styleYear" width="60" align="center" />
      <el-table-column label="工厂简称" width="120">
        <template #default="{ row }">
          {{ row.factory?.shortName || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="生产地域" width="80" align="center">
        <template #default="{ row }">
          <app-dict-render v-if="row.factory?.region" :dictionary="SysDictionary.Region" :value="row.factory.region" />
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="客户简称" prop="customer.shortName" width="120" />
      <el-table-column label="客户编码" prop="customer.code" width="100" />
      <el-table-column label="排产数量" width="120" align="right">
        <template #default="{ row }">
          <el-input v-if="isEditingItems" v-model.number="row.scheduleQty" type="number" size="small" />
          <span v-else>{{ utils.formatter.number(row.scheduleQty, { digits: 0 }) || '-' }} 件</span>
        </template>
      </el-table-column>
      <el-table-column label="排产交期" width="150">
        <template #default="{ row }">
          <el-date-picker v-if="isEditingItems" v-model="row.deliveryDate" format="YYYY-MM-DD" type="date" value-format="YYYY-MM-DD" size="small" />
          <span v-else>{{ row.deliveryDate ? utils.formatter.date(row.deliveryDate, SystemConsts.format_date) : '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="加工单价" width="120" align="right">
        <template #default="{ row }">
          <el-input v-if="isEditingItems" v-model.number="row.unitPrice" placeholder="待定" type="number" size="small" />
          <span v-else class="text-orange-600">{{ row.unitPrice != null && row.unitPrice !== '' ? utils.formatter.money(Number(row.unitPrice), { currency: row.currency ?? props.paymentCurrency }) : '待定' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="结算币种" width="100" align="center">
        <template #default="{ row }">
          <app-dict-select v-if="isEditingItems" v-model="row.currency" :dictionary="bizDictionary.Currency" clearable placeholder="币种" size="small" />
          <span v-else>{{ row.currency ? (bizDictionary.Currency.findLabel(row.currency) ?? '-') : '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="加工费金额" width="120" align="right">
        <template #default="{ row }">
          <span class="font-bold text-orange-600">{{ utils.formatter.money(row.productionAmount ?? 0, { currency: row.currency ?? props.paymentCurrency }) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="附加费金额" width="140" align="right">
        <template #default="{ row }">
          <div class="flex items-center justify-end gap-1">
            <span class="font-bold text-orange-600">{{ utils.formatter.money(row.extraAmount ?? 0, { currency: row.currency ?? props.paymentCurrency }) }}</span>
            <el-button link :icon="List" type="primary" @click="handleShowFeesWindow(row)" />
          </div>
        </template>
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
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';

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
