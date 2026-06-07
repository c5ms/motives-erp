<template>
  <el-dialog v-model="visible" append-to-body title="选择报价单" width="80%" @close="handleClose">
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="queryQuotation">
        <template #form>
          <app-grid-param label="编号">
            <el-input v-model="params.query.no" clearable placeholder="包含" />
          </app-grid-param>
          <app-grid-param label="客户">
            <customer-select-v2 v-model="params.query.customerId" clearable placeholder="全部" />
          </app-grid-param>
          <app-grid-param label="款号">
            <el-input v-model="params.query.styleId" clearable placeholder="包含" />
          </app-grid-param>
          <app-grid-param label="状态">
            <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.BulkQuotationStatus" clearable placeholder="全部" />
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryQuotation()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="queryQuotation(true)">重置</el-button>
        </template>

        <template #data>
          <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-dblclick="handleSelect">
            <el-table-column label="编号" prop="no" width="130" :formatter="appGridFormatter.link(handleSelect)" />
            <el-table-column label="状态" prop="status" width="90" :formatter="appGridFormatter.dict(SysDictionary.BulkQuotationStatus)" />
            <el-table-column label="客户" prop="customer.shortName" />
            <el-table-column label="报价轮次" prop="quotationRound" width="80" />
            <el-table-column label="款季" prop="season" width="80" />
            <el-table-column label="大货款号" prop="style.bulkStyleNo" width="110" />
            <el-table-column label="颜色" prop="color" width="80" />
            <el-table-column label="数量" prop="qty" align="right" width="80" :formatter="appGridFormatter.number()" />
            <el-table-column label="单件报价" prop="unitPrice" align="right" width="100" :formatter="appGridFormatter.money()" />
            <el-table-column label="GP%" prop="gp" align="right" width="80" :formatter="appGridFormatter.number()" />
            <el-table-column :formatter="appGridFormatter.dict(bizDictionary.Currency)" label="币种" prop="currency" width="80" />
            <el-table-column label="状态" prop="status" width="90" :formatter="appGridFormatter.dict(SysDictionary.BulkQuotationStatus)" />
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
import bulkQuotationApi from '@/application/api/bulkQuotationApi.ts';
import type { BulkQuotationDto } from '@/application/model/dto/BulkQuotationDto.ts';
import type { BulkQuotationQuery } from '@/application/model/query/BulkQuotationQuery.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';

const emits = defineEmits<{
  change: [quotation: BulkQuotationDto | null];
}>();

const visible = defineModel<boolean>();

const grid = useDataGrid<BulkQuotationDto>();
const params = useDataGridParams<BulkQuotationQuery>({});

const queryQuotation = async (reset = false) => {
  try {
    reset && params.reset();
    grid.startLoading();
    const result = await bulkQuotationApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleSelect = (row: BulkQuotationDto) => {
  emits('change', row);
  visible.value = false;
};

const handleClose = () => {
  visible.value = false;
};

watch(visible, newVal => {
  if (newVal) queryQuotation();
});
</script>
