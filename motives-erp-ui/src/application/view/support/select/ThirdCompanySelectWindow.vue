<template>
  <el-dialog v-model="visible" append-to-body width="80%" @close="handleClose" title="选择第三方公司">
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
        <template #form>
          <app-grid-param label="名称">
            <el-input v-model="gridParams.query.name" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-param>
          <app-grid-param label="简称">
            <el-input v-model="gridParams.query.shortName" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-param>
          <app-grid-param label="状态">
            <app-dict-select v-model="gridParams.query.status" :dictionary="SysDictionary.PartnerStatus" placeholder="全部" />
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
        </template>

        <template #data>
          <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-dblclick="handleSelect">
            <el-table-column label="#" prop="id" width="60" />
            <el-table-column label="名称" prop="name" width="200" :formatter="appGridFormatter.link(handleSelect)" />
            <el-table-column label="简称" prop="shortName" width="150" />
            <el-table-column :formatter="appGridFormatter.dict(bizDictionary.Country)" label="国家" prop="country" width="100" />
            <el-table-column label="电话" prop="phone" width="130" />
            <el-table-column label="结算币种" prop="settlementCurrency" width="100" :formatter="appGridFormatter.dict(bizDictionary.Currency)" />
            <el-table-column label="收款银行" prop="bank" width="150" />
            <el-table-column :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)" align="center" fixed="right" label="状态" prop="status" width="90" />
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
import thirdCompanyApi from '@/application/api/thirdCompanyApi.ts';
import type { ThirdCompanyDto } from '@/application/model/dto/ThirdCompanyDto';
import type { ThirdCompanyQuery } from '@/application/model/query/ThirdCompanyQuery';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import PartnerStatus from '@/application/model/enums/PartnerStatus.ts';

const emits = defineEmits<{
  change: [item: ThirdCompanyDto | null];
}>();

const visible = defineModel<boolean>();

const grid = useDataGrid<ThirdCompanyDto>();
const gridParams = useDataGridParams<ThirdCompanyQuery>({});

const query = async (reset: boolean = false) => {
  try {
    reset && gridParams.reset();
    gridParams.query.status = PartnerStatus.ENABLED.name;
    grid.startLoading();
    const result = await thirdCompanyApi.query(gridParams.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleSelect = (row: ThirdCompanyDto) => {
  emits('change', row);
  visible.value = false;
};

const handleClose = () => {
  visible.value = false;
};

watch(visible, newVal => {
  if (newVal) query();
});
</script>
