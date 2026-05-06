<template>
  <el-dialog v-model="visible" append-to-body width="80%" @close="handleClose" title="选择采购单">
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="contractGrid" pagination query-form-label-width="5em" show-query-form @query="queryContract">
        <template #form>
          <app-grid-param label="合同编号">
            <el-input v-model="contractGridParams.query.no" clearable placeholder="包含" />
          </app-grid-param>
          <app-grid-param label="状态">
            <app-dict-select v-model="contractGridParams.query.status" :dictionary="SysDictionary.PurchaseOrderStatus" placeholder="全部" />
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryContract()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="queryContract(true)">重置</el-button>
        </template>

        <template #data>
          <el-table :data="contractGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-dblclick="handleSelectContract">
            <el-table-column label="#" prop="id" width="60" />
            <el-table-column label="合同编号" prop="no" width="140" :formatter="appGridFormatter.link(handleSelectContract)" />
            <el-table-column label="供应商" prop="supplier.shortName" width="150" />
            <el-table-column label="客户" prop="customer.shortName" width="150" />
            <el-table-column label="物料类型" prop="materialCategory" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)" />
            <el-table-column label="状态" prop="status" width="100" :formatter="appGridFormatter.dict(SysDictionary.PurchaseOrderStatus)" />
            <el-table-column label="合同金额" prop="totalAmountWithTax" width="120" :formatter="appGridFormatter.money()" />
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
import purchaseOrderApi from '@/application/api/purchaseOrderApi.ts';
import type { PurchaseOrderDto } from '@/application/model/dto/PurchaseOrderDto';
import type { PurchaseOrderQuery } from '@/application/model/query/PurchaseOrderQuery';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import PurchaseOrderStatus from '@/application/model/enums/PurchaseOrderStatus.ts';

const emits = defineEmits<{
  change: [contract: PurchaseOrderDto | null];
}>();

const visible = defineModel<boolean>();

const props = withDefaults(
  defineProps<{
    effectiveOnly?: boolean;
  }>(),
  {
    effectiveOnly: true,
  },
);

const contractGrid = useDataGrid<PurchaseOrderDto>();
const contractGridParams = useDataGridParams<PurchaseOrderQuery>({});

const queryContract = async (reset = false) => {
  try {
    reset && contractGridParams.reset();
    if (props.effectiveOnly) {
      contractGridParams.query.status = PurchaseOrderStatus.EFFECTIVE.name;
    }
    contractGrid.startLoading();
    const result = await purchaseOrderApi.query(contractGridParams.query, contractGrid.pagination);
    contractGrid.updatePage(result);
  } finally {
    contractGrid.finishLoading();
  }
};

const handleSelectContract = (row: PurchaseOrderDto) => {
  emits('change', row);
  visible.value = false;
};

const handleClose = () => {
  visible.value = false;
};

watch(visible, newVal => {
  if (newVal) {
    queryContract();
  }
});
</script>
