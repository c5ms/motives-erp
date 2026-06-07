<template>
  <el-dialog v-model="visible" append-to-body title="选择出货单" width="80%" @close="handleClose">
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
        <template #form>
          <app-grid-param label="出货单号">
            <el-input v-model="params.query.no" clearable />
          </app-grid-param>
          <app-grid-param label="进舱编号">
            <el-input v-model="params.query.loadingNo" clearable />
          </app-grid-param>
          <app-grid-param label="卖方">
            <company-select v-model="params.query.companyId" clearable />
          </app-grid-param>
        </template>
        <template #buttons>
          <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
        </template>
        <template #data>
          <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @current-change="handleCurrentChange" @row-dblclick="handleSelectRow">
            <el-table-column label="出货单号" prop="no" width="130" />
            <el-table-column label="发票号" prop="invoiceNo" width="130" />
            <el-table-column label="进舱编号" prop="loadingNo" width="130" />
            <el-table-column label="卖方" prop="companyVo.name" width="150" />
            <el-table-column label="货物类型" prop="goodType" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" />
            <el-table-column label="状态" prop="status" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.BulkShipmentOrderStatus)" />
            <el-table-column label="出货日期" prop="shipmentDate" width="110" align="center" :formatter="appGridFormatter.date('YYYY-MM-DD')" />
          </el-table>
        </template>
      </app-grid-view>
    </div>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button :disabled="!selected" type="primary" @click="confirm">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { RefreshLeft, Search } from '@element-plus/icons-vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import bulkShipmentOrderApi from '@/application/api/bulkShipmentOrderApi.ts';
import type { BulkShipmentOrderDto } from '@/application/model/dto/BulkShipmentOrderDto';
import type { BulkShipmentOrderQuery } from '@/application/model/query/BulkShipmentOrderQuery';

const props = withDefaults(
  defineProps<{
    effectiveOnly?: boolean;
  }>(),
  {
    effectiveOnly: true,
  },
);

const emits = defineEmits<{ change: [item: BulkShipmentOrderDto | null] }>();
const visible = defineModel<boolean>({ required: true });

const grid = useDataGrid<BulkShipmentOrderDto>();
const params = useDataGridParams<BulkShipmentOrderQuery>({});
const selected = ref<BulkShipmentOrderDto | null>(null);

const query = async (reset = false) => {
  try {
    if (reset) params.reset();
    grid.startLoading();
    const queryParams: BulkShipmentOrderQuery = {
      ...params.query,
    };
    if (props.effectiveOnly) {
      queryParams.statuses = ['BOOKING', 'BOOKED'];
    }
    const result = await bulkShipmentOrderApi.query(queryParams, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleCurrentChange = (row: BulkShipmentOrderDto | null) => {
  selected.value = row;
};

const handleSelectRow = (row: BulkShipmentOrderDto) => {
  selected.value = row;
  confirm();
};

const confirm = () => {
  emits('change', selected.value ?? null);
  visible.value = false;
};

const handleClose = () => {
  visible.value = false;
};

watch(visible, v => {
  if (v) {
    selected.value = null;
    query(true);
  }
});
</script>
