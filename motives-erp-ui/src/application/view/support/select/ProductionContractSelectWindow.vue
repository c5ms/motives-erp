<template>
  <el-dialog v-model="visible" append-to-body width="80%" @close="handleClose" title="选择加工合同">
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="contractGrid" pagination query-form-label-width="5em" show-query-form @query="queryContract">
        <template #form>
          <app-grid-param label="合同编号">
            <el-input v-model="contractGridParams.query.no" clearable placeholder="包含" />
          </app-grid-param>
          <app-grid-param label="状态">
            <app-dict-select v-model="contractGridParams.query.status" :dictionary="SysDictionary.ProductionContractStatus" placeholder="全部" />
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
            <el-table-column label="生产工厂" prop="productionFactory.shortName" width="150" />
            <el-table-column label="客户" prop="customer.shortName" width="150" />
            <el-table-column label="状态" prop="status" width="100" :formatter="appGridFormatter.dict(SysDictionary.ProductionContractStatus)" />
            <el-table-column label="含税总额" prop="totalAmountWithTax" width="120" :formatter="appGridFormatter.money()" />
            <el-table-column label="签订日期" prop="signingDate" width="100" />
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
import productionContractApi from '@/application/api/productionContractApi';
import type { ProductionContractDto } from '@/application/model/dto/ProductionContractDto';
import type { ProductionContractQuery } from '@/application/model/query/ProductionContractQuery';
import SysDictionary from '@/application/dictionary/SysDictionary';
import ProductionContractStatus from '@/application/model/enums/ProductionContractStatus';

const emits = defineEmits<{
  change: [contract: ProductionContractDto | null];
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

const contractGrid = useDataGrid<ProductionContractDto>();
const contractGridParams = useDataGridParams<ProductionContractQuery>({});

const queryContract = async (reset = false) => {
  try {
    reset && contractGridParams.reset();
    if (props.effectiveOnly) {
      contractGridParams.query.status = ProductionContractStatus.EFFECTIVE.name;
    }
    contractGrid.startLoading();
    const result = await productionContractApi.query(contractGridParams.query, contractGrid.pagination);
    contractGrid.updatePage(result);
  } finally {
    contractGrid.finishLoading();
  }
};

const handleSelectContract = (row: ProductionContractDto) => {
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
