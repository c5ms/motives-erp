<template>
  <el-dialog v-model="visible" append-to-body width="90%" title="选择走货发起核料" @close="handleClose">
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="queryShipment">
        <template #form>
          <app-grid-param label="订单号">
            <el-input v-model="query.bulkOrderNo" clearable placeholder="输入订单号搜索" @input="handleKeywordInput" />
          </app-grid-param>
          <app-grid-param label="客户">
            <customer-select-v2 v-model="query.customerId" clearable placeholder="全部" />
          </app-grid-param>
          <app-grid-param label="工厂">
            <factory-select-v2 v-model="query.factoryId" clearable placeholder="全部" />
          </app-grid-param>
        </template>
        <template #buttons>
          <el-button type="primary" @click="queryShipment()">查询</el-button>
          <el-button type="primary" @click="queryShipment(true)">重置</el-button>
        </template>
        <template #data>
          <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @current-change="handleCurrentChange" @row-dblclick="handleSelectRow">
            <el-table-column label="走货日期" prop="shipDate" width="110" />
            <el-table-column label="客户" prop="customerShortName" width="120" />
            <el-table-column label="款式" prop="styleStyleNo" width="100" />
            <el-table-column label="工厂" prop="factoryShortName" width="120" />
            <el-table-column label="订单号" width="130" v-slot="{ row }">
              <span>{{ row.bulkOrderNo || '–' }}</span>
            </el-table-column>
            <el-table-column label="走货数量" width="100" align="right" v-slot="{ row }">
              <span>{{ utils.formatter.number(row.shipQuantity || 0) }}</span>
            </el-table-column>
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
import { useDebounceFn } from '@vueuse/core';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import bulkShipmentApi from '@/application/api/bulkShipmentApi.ts';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import utils from '@/framework/util/Utils.ts';

const emits = defineEmits<{ change: [item: any | null] }>();
const visible = defineModel<boolean>({ required: true });

const grid = useDataGrid<any>();
const query = ref<{
  bulkOrderNo?: string;
  customerId?: number;
  factoryId?: number;
}>({});
const rowsCache = ref<any[]>([]);
const selected = ref<any | null>(null);

async function loadShipments() {
  grid.startLoading();
  try {
    const list = await bulkShipmentApi.listAvailableForMaterialReturn();
    rowsCache.value = list ?? [];
    applyFilter();
  } finally {
    grid.finishLoading();
  }
}

function applyFilter() {
  const filtered = rowsCache.value.filter((s: any) => {
    if (query.value.bulkOrderNo && !s.bulkOrderNo?.toLowerCase().includes(query.value.bulkOrderNo.toLowerCase())) return false;
    if (query.value.customerId && s.customerId !== query.value.customerId) return false;
    if (query.value.factoryId && s.factoryId !== query.value.factoryId) return false;
    return true;
  });
  grid.updatePage({ items: filtered, total: filtered.length });
}

const queryShipment = async (reset = false) => {
  if (reset) {
    query.value = {};
  }
  if (rowsCache.value.length === 0) {
    await loadShipments();
  } else {
    applyFilter();
  }
};

const debouncedQuery = useDebounceFn(() => applyFilter(), 250);

function handleKeywordInput() {
  debouncedQuery();
}

function handleCurrentChange(row: any | null) {
  selected.value = row;
}

function handleSelectRow(row: any) {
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
    query.value = {};
    loadShipments();
  }
});
</script>
