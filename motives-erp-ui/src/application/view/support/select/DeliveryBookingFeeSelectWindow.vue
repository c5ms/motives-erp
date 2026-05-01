<template>
  <span>
    <el-button :icon="Plus" type="primary" @click="handleOpen">添加费用</el-button>
    <app-window v-model="visible" title="选择费用" width="1100px" height="min(640px, 90vh)">
      <div class="fee-select-toolbar px-2 pt-5 mt-3 border-t border-gray-100">
        <el-form :model="filterForm" class="mb-2" label-width="88px">
          <div class="flex flex-wrap items-end gap-x-4 gap-y-2">
            <el-form-item label="费用类型" class="!mb-0">
              <el-select v-model="filterForm.feeType" clearable filterable placeholder="全部" style="width: 200px">
                <el-option v-for="item in SysDictionary.FeeType.entries" :key="item.code" :label="item.label" :value="item.code" />
              </el-select>
            </el-form-item>
            <el-form-item class="!mb-0">
              <el-button type="primary" @click="handleQuery">查询</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </div>
        </el-form>
      </div>
      <el-table ref="tableRef" :data="displayedFees" border class="fee-select-table" height="400" row-key="id" @row-click="handleRowClick" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column label="费用类型" prop="feeType" width="150">
          <template #default="{ row }">
            {{ SysDictionary.FeeType.findLabel(row.feeType) || row.feeType }}
          </template>
        </el-table-column>
        <el-table-column label="币种" prop="currency" align="center" width="80" />
        <el-table-column label="预计金额" prop="expectedAmount" align="right" width="120" :formatter="appGridFormatter.money()" />
        <el-table-column label="实际金额" prop="actualAmount" align="right" width="120" :formatter="appGridFormatter.money()" />
        <el-table-column label="备注" prop="remark" min-width="150" />
      </el-table>
      <template #footer>
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="handleSave">保存到费用明细</el-button>
      </template>
    </app-window>
  </span>
</template>

<script setup lang="ts">
import { ref, reactive, nextTick } from 'vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';

import { Plus } from '@element-plus/icons-vue';
import type { TableInstance } from 'element-plus';
import AppWindow from '@/framework/component/AppWindow.vue';
import deliveryBookingSettlementApi from '@/application/api/deliveryBookingSettlementApi';
import BizDictionary from '@/application/dictionary/BizDictionary';
import appGridFormatter from '@/framework/component/AppGridFormatter';
import Notifier from '@/framework/util/Notifier';
import type { DeliveryBookingFeeDto } from '@/application/model/dto/DeliveryBookingFeeDto';

const props = defineProps<{
  settlementId?: number;
  /** 与结算单一致；列表仅保留该币种（与后端 availableFees 一致，前端再兜底） */
  settlementCurrency?: string;
}>();

const emit = defineEmits<{
  selected: [feeIds: number[]];
}>();

const visible = ref(false);
const allFees = ref<DeliveryBookingFeeDto[]>([]);
const displayedFees = ref<DeliveryBookingFeeDto[]>([]);
const selectedFees = ref<DeliveryBookingFeeDto[]>([]);
const tableRef = ref<TableInstance>();

const filterForm = reactive({
  feeType: '' as string,
});

const sameCurrencyRows = (rows: DeliveryBookingFeeDto[]) => {
  const c = props.settlementCurrency;
  if (!c) return rows;
  return rows.filter(row => row.currency === c);
};

const applyFilter = (rows: DeliveryBookingFeeDto[]) =>
  rows.filter(row => {
    if (filterForm.feeType && row.feeType !== filterForm.feeType) return false;
    return true;
  });

const clearTableSelection = () => {
  selectedFees.value = [];
  nextTick(() => tableRef.value?.clearSelection());
};

const handleQuery = () => {
  clearTableSelection();
  displayedFees.value = applyFilter(allFees.value);
};

const handleReset = () => {
  filterForm.feeType = '';
  handleQuery();
};

const loadFees = async () => {
  if (!props.settlementId) return;
  try {
    const raw = await deliveryBookingSettlementApi.availableFees(props.settlementId);
    allFees.value = sameCurrencyRows(raw);
    handleQuery();
  } catch (e) {
    Notifier.notifyError(e instanceof Error ? e.message : String(e));
  }
};

const handleClose = () => {
  visible.value = false;
};

const handleOpen = () => {
  filterForm.feeType = '';
  allFees.value = [];
  displayedFees.value = [];
  clearTableSelection();
  visible.value = true;
  loadFees();
};

const handleSelectionChange = (selection: DeliveryBookingFeeDto[]) => {
  selectedFees.value = selection;
};

const handleRowClick = (row: DeliveryBookingFeeDto, _column: unknown, event: MouseEvent) => {
  const el = event.target as HTMLElement | null;
  if (el?.closest('.el-checkbox') || el?.closest('.el-table-column--selection')) return;
  tableRef.value?.toggleRowSelection(row);
};

const handleSave = () => {
  if (selectedFees.value.length === 0) {
    Notifier.messageWarning('请至少选择一条费用');
    return;
  }
  const feeIds = selectedFees.value.map(f => f.id!).filter(id => id != null);
  emit('selected', feeIds);
  handleClose();
};
</script>

<style scoped>
@reference "tailwindcss";
.fee-select-table :deep(.el-table__body tr) {
  @apply cursor-pointer;
}
</style>
