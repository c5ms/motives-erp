<template>
  <span class="inline-flex items-center gap-2">
    <el-input v-model="display" clearable placeholder="请选择出运订舱" readonly @clear="clear" @click="visible = true">
      <template #suffix>
        <el-button :icon="Search" link @click.stop="visible = true" />
      </template>
    </el-input>
    <app-window v-model="visible" title="选择出运订舱" width="1000px">
      <app-grid-view :grid="grid" pagination @query="query">
        <template #form>
          <app-grid-param label="订舱委托号">
            <el-input v-model="params.no" clearable placeholder="请输入订舱委托号" />
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        </template>

        <template #data>
          <el-table :data="grid.rows" border height="400" @row-click="handleRowClick">
            <el-table-column label="订舱委托号" prop="no" width="130" />
            <el-table-column label="状态" prop="status" align="center" width="90" :formatter="appGridFormatter.dict(SysDictionary.LogisticsAcceptanceStatus)" />
            <el-table-column label="发票号" width="150">
              <template #default="{ row }">
                {{ row.invoiceNos?.join(', ') ?? '-' }}
              </template>
            </el-table-column>
            <el-table-column label="客户" prop="customer.shortName" width="150" />
            <el-table-column label="报关模式" prop="customsType" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.CustomsType)" />
            <el-table-column label="费用分摊方式" prop="feeAllocationMethod" align="center" width="120" :formatter="appGridFormatter.dict(SysDictionary.FeeAllocationMethod)" />
          </el-table>
        </template>
      </app-grid-view>
    </app-window>
  </span>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import { Search } from '@element-plus/icons-vue';
import AppWindow from '@/framework/component/AppWindow.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import useDataGrid from '@/framework/util/useDataGrid';
import logisticsAcceptanceApi from '@/application/api/logisticsAcceptanceApi';
import appGridFormatter from '@/framework/component/AppGridFormatter';
import SysDictionary from '@/application/dictionary/SysDictionary';
import type { LogisticsAcceptanceQuery } from '@/application/model/query/LogisticsAcceptanceQuery';
import AppGridParam from '@/framework/component/AppGridParam.vue';

const props = defineProps<{
  id?: number;
}>();

const emit = defineEmits<{
  'update:id': [value: number | undefined];
  change: [booking: any];
}>();

const visible = ref(false);
const grid = useDataGrid<any>();
const params = ref<LogisticsAcceptanceQuery>({});
const display = ref('');
const loading = ref(false);

const query = async () => {
  grid.startLoading();
  try {
    const result = await logisticsAcceptanceApi.query(params.value, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleRowClick = (row: any) => {
  emit('update:id', row.id);
  emit('change', row);
  display.value = row?.no ? String(row.no) : '';
  visible.value = false;
};

const clear = () => {
  emit('update:id', undefined);
  emit('change', null);
  display.value = '';
};

const loadById = async (id?: number) => {
  if (!id) {
    display.value = '';
    return;
  }
  if (loading.value) return;
  loading.value = true;
  try {
    const booking = await logisticsAcceptanceApi.getById(id);
    display.value = booking?.no ? String(booking.no) : '';
  } finally {
    loading.value = false;
  }
};

watch(
  () => props.id,
  newId => loadById(newId),
  { immediate: true },
);

watch(visible, val => {
  if (val) {
    query();
  }
});
</script>
