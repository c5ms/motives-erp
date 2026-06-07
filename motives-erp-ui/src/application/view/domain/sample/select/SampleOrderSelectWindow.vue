<template>
  <el-dialog v-model="visible" append-to-body width="85%" @close="handleClose" title="选择打样单">
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
        <template #form>
          <app-grid-param label="打样单号">
            <el-input v-model="gridParams.query.no" clearable placeholder="包含" />
          </app-grid-param>
          <app-grid-param label="客户">
            <customer-select-v2 v-model="gridParams.query.customerId" clearable placeholder="全部" />
          </app-grid-param>
          <app-grid-param label="款式">
            <style-select-v2 v-model="gridParams.query.styleId" clearable placeholder="全部" />
          </app-grid-param>
          <app-grid-param label="状态">
            <app-dict-select v-model="gridParams.query.status" :dictionary="SysDictionary.SampleOrderStatus" clearable placeholder="全部" />
          </app-grid-param>
        </template>
        <template #buttons>
          <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
        </template>
        <template #data>
          <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-dblclick="handleSelect">
            <el-table-column label="打样单号" prop="no" width="130" :formatter="appGridFormatter.link(handleSelect)" />
            <el-table-column label="状态" prop="status" align="center" width="90" :formatter="appGridFormatter.dict(SysDictionary.SampleOrderStatus)" />
            <el-table-column label="客户" prop="customer.shortName" width="120" />
            <el-table-column label="款式" width="150" :formatter="fmtStyleDisplay" />
            <el-table-column label="件数" prop="totalQuantity" align="right" width="70" :formatter="appGridFormatter.number(0)" />
            <el-table-column label="交期" prop="deliveryDate" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          </el-table>
        </template>
      </app-grid-view>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import { watch } from 'vue';
import { RefreshLeft, Search } from '@element-plus/icons-vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import sampleOrderApi from '@/application/api/sampleOrderApi.ts';
import type { SampleOrderDto } from '@/application/model/dto/SampleOrderDto';
import type { SampleOrderQuery } from '@/application/model/query/SampleOrderQuery';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import { SystemConsts } from '@/application/common/SystemConsts';

const emits = defineEmits<{ change: [order: SampleOrderDto | null] }>();

const visible = defineModel<boolean>();

const grid = useDataGrid<SampleOrderDto>();
const gridParams = useDataGridParams<SampleOrderQuery>({});

const query = async (reset = false) => {
  try {
    reset && gridParams.reset();
    grid.startLoading();
    const result = await sampleOrderApi.query(gridParams.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleSelect = (row: SampleOrderDto) => {
  emits('change', row);
  visible.value = false;
};

const fmtStyleDisplay = (row: SampleOrderDto) => row.style?.styleName ?? row.style?.bulkStyleNo ?? '';

const handleClose = () => {
  visible.value = false;
};

watch(visible, v => v && query());
</script>
