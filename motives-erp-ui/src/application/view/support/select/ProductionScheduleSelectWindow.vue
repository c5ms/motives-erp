<template>
  <el-dialog v-model="visible" append-to-body width="80%" title="选择排产计划" @close="handleClose">
    <div class="p-2 size-full h-[80vh]">
      <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="querySchedule">
        <template #form>
          <app-grid-param label="搜索">
            <el-input v-model="keyword" clearable placeholder="订单号 / 客户 / 款号 / 排产工厂" @input="handleKeywordInput" />
          </app-grid-param>
        </template>
        <template #buttons>
          <el-button :icon="Search" type="primary" @click="querySchedule()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="querySchedule(true)">重置</el-button>
        </template>
        <template #data>
          <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @current-change="handleCurrentChange" @row-dblclick="handleSelectRow">
            <el-table-column label="大货订单号" prop="bulkOrder.no" width="130">
              <template #default="{ row }">{{ row.bulkOrder?.no ?? '–' }}</template>
            </el-table-column>
            <el-table-column label="客户" prop="customer.shortName" width="110" />
            <el-table-column label="款号" prop="style.styleNo" width="100" />
            <el-table-column label="客户订单号" width="140">
              <template #default="{ row }">{{ [row.bulkOrder?.po, row.bulkOrder?.poItem].filter(Boolean).join('-') || '–' }}</template>
            </el-table-column>
            <el-table-column label="排产工厂" width="120">
              <template #default="{ row }">{{ row.factory?.shortName ?? row.factory?.name ?? '–' }}</template>
            </el-table-column>
            <el-table-column label="排产数量" prop="scheduleQty" align="right" width="95" :formatter="appGridFormatter.number(0)" />
            <el-table-column label="已走货" prop="deliveredQty" align="right" width="85" :formatter="appGridFormatter.number(0)" />
          </el-table>
        </template>
      </app-grid-view>
    </div>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :disabled="!selected" @click="confirm">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { RefreshLeft, Search } from '@element-plus/icons-vue';
import { useDebounceFn } from '@vueuse/core';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import bulkShipmentApi from '@/application/api/bulkShipmentApi.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto.ts';

const emits = defineEmits<{ change: [item: ProductionScheduleDto | null] }>();
const visible = defineModel<boolean>({ required: true });

const grid = useDataGrid<ProductionScheduleDto>();
const keyword = ref('');
const rowsCache = ref<ProductionScheduleDto[]>([]);
const selected = ref<ProductionScheduleDto | null>(null);

async function loadSchedules() {
  grid.startLoading();
  try {
    const list = await bulkShipmentApi.listAvailableSchedules();
    rowsCache.value = list ?? [];
    applyFilter();
  } finally {
    grid.finishLoading();
  }
}

function applyFilter() {
  const k = keyword.value?.trim()?.toLowerCase();
  const filtered = k
    ? rowsCache.value.filter(
        s =>
          s.bulkOrder?.no?.toLowerCase().includes(k) ||
          s.customer?.shortName?.toLowerCase().includes(k) ||
          s.style?.styleNo?.toLowerCase().includes(k) ||
          [s.bulkOrder?.po, s.bulkOrder?.poItem].filter(Boolean).join('-').toLowerCase().includes(k) ||
          s.factory?.shortName?.toLowerCase().includes(k) ||
          s.factory?.name?.toLowerCase().includes(k),
      )
    : rowsCache.value;
  grid.updatePage({ items: filtered, total: filtered.length });
}

const querySchedule = async (reset = false) => {
  if (reset) keyword.value = '';
  if (rowsCache.value.length === 0) await loadSchedules();
  else applyFilter();
};

const debouncedQuery = useDebounceFn(() => applyFilter(), 250);

function handleKeywordInput() {
  debouncedQuery();
}

function handleCurrentChange(row: ProductionScheduleDto | null) {
  selected.value = row;
}

function handleSelectRow(row: ProductionScheduleDto) {
  selected.value = row;
  confirm();
}

function confirm() {
  emits('change', selected.value ?? null);
  visible.value = false;
}

function handleClose() {
  visible.value = false;
}

watch(visible, v => {
  if (v) {
    selected.value = null;
    keyword.value = '';
    loadSchedules();
  }
});
</script>
