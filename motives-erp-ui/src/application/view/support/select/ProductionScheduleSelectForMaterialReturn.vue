<template>
  <el-dialog v-model="visible" append-to-body width="90%" title="选择排产发起核料" @close="handleClose">
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="querySchedule">
        <template #form>
          <app-grid-param label="订单号">
            <el-input v-model="query.bulkOrderNo" clearable placeholder="输入订单号搜索" @input="handleKeywordInput" />
          </app-grid-param>
          <app-grid-param label="客户">
            <customer-select-v2 v-model="query.customerId" clearable placeholder="全部" />
          </app-grid-param>
          <app-grid-param label="款号">
            <style-select-v2 v-model="query.styleId" clearable placeholder="全部" />
          </app-grid-param>
          <app-grid-param label="工厂">
            <factory-select-v2 v-model="query.factoryId" clearable placeholder="全部" />
          </app-grid-param>
        </template>
        <template #buttons>
          <el-button type="primary" @click="querySchedule()">查询</el-button>
          <el-button type="primary" @click="querySchedule(true)">重置</el-button>
        </template>
        <template #data>
          <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @current-change="handleCurrentChange" @row-dblclick="handleSelectRow">
            <el-table-column label="订单号" prop="bulkOrder.no" width="130">
              <template #default="{ row }">{{ row.bulkOrder?.no ?? '–' }}</template>
            </el-table-column>
            <el-table-column label="客户" prop="customer.shortName" width="120" />
            <el-table-column label="款号" prop="style.styleNo" width="100" />
            <el-table-column label="工厂" prop="factory.shortName" width="120" />
            <el-table-column label="排产状态" width="100" align="center">
              <template #default="{ row }">
                <app-dict-render :dictionary="SysDictionary.ProductionScheduleStatus" :value="row.status" />
              </template>
            </el-table-column>
            <el-table-column label="核料进度" width="100" align="center">
              <template #default="{ row }">
                <app-dict-render :dictionary="SysDictionary.MaterialCheckProgress" :value="row.materialCheckProgress" />
              </template>
            </el-table-column>
            <el-table-column label="出运状态" width="80" align="center">
              <template #default="{ row }">
                <app-tag v-if="row.isShipped" size="small" type="success">已出运</app-tag>
                <app-tag v-else size="small" type="info">未出运</app-tag>
              </template>
            </el-table-column>
            <el-table-column label="排产数量" width="100" align="right">
              <template #default="{ row }">
                {{ utils.formatter.number(row.scheduleQty || 0) }}
              </template>
            </el-table-column>
            <el-table-column label="已走货" width="100" align="right">
              <template #default="{ row }">
                <span class="text-green-600">{{ utils.formatter.number(row.deliveredQty || 0) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="待走货" width="100" align="right">
              <template #default="{ row }">
                <span class="text-orange-600">
                  {{ utils.formatter.number((row.scheduleQty || 0) - (row.deliveredQty || 0)) }}
                </span>
              </template>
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
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import productionMaterialReturnApi from '@/application/api/productionMaterialReturnApi.ts';
import productionScheduleApi from '@/application/api/productionScheduleApi.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppTag from '@/framework/component/AppTag.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import utils from '@/framework/util/Utils.ts';

const emits = defineEmits<{ change: [item: ProductionScheduleDto | null] }>();
const visible = defineModel<boolean>({ required: true });

const grid = useDataGrid<ProductionScheduleDto>();
const query = ref<{
  bulkOrderNo?: string;
  customerId?: number;
  styleId?: number;
  factoryId?: number;
}>({});
const rowsCache = ref<ProductionScheduleDto[]>([]);
const selected = ref<ProductionScheduleDto | null>(null);

async function loadSchedules() {
  grid.startLoading();
  try {
    const list = await productionMaterialReturnApi.listAvailableSchedulesForMaterialReturn();
    rowsCache.value = list ?? [];
    applyFilter();
  } finally {
    grid.finishLoading();
  }
}

function applyFilter() {
  const filtered = rowsCache.value.filter(s => {
    if (query.value.bulkOrderNo && !s.bulkOrder?.no?.toLowerCase().includes(query.value.bulkOrderNo.toLowerCase())) return false;
    if (query.value.customerId && s.customer?.id !== query.value.customerId) return false;
    if (query.value.styleId && s.style?.id !== query.value.styleId) return false;
    if (query.value.factoryId && s.factory?.id !== query.value.factoryId) return false;
    return true;
  });
  grid.updatePage({ items: filtered, total: filtered.length });
}

const querySchedule = async (reset = false) => {
  if (reset) {
    query.value = {};
  }
  if (rowsCache.value.length === 0) {
    await loadSchedules();
  } else {
    applyFilter();
  }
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
    query.value = {};
    loadSchedules();
  }
});
</script>