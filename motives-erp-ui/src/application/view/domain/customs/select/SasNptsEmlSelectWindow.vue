<template>
  <el-dialog v-model="visible" append-to-body width="80%" @close="handleClose" title="选择手册">
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="emlGrid" pagination query-form-label-width="5em" show-query-form @query="queryEml">
        <template #form>
          <app-grid-param label="手册编号">
            <el-input v-model="emlGridParams.query.emlNo" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-param>
          <app-grid-param label="经营单位">
            <el-input v-model="emlGridParams.query.bizopEtpsNm" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-param>
          <app-grid-param label="预录入编号">
            <el-input v-model="emlGridParams.query.seqNo" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryEml()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="queryEml(true)">重置</el-button>
        </template>

        <template #data>
          <el-table :data="emlGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-dblclick="handleSelectEml">
            <el-table-column label="#" prop="id" width="60" />
            <el-table-column label="手册编号" prop="emlNo" width="150" :formatter="appGridFormatter.link(handleSelectEml)" />
            <el-table-column label="手册类型" prop="emlType" width="100" />
            <el-table-column label="经营单位" prop="bizopEtpsNm" min-width="200" show-overflow-tooltip />
            <el-table-column label="申报日期" prop="dclTime" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
            <el-table-column label="有效期" prop="validDate" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
            <el-table-column label="主管海关" prop="masterCus" width="100" />
            <el-table-column label="监管方式" prop="supvMode" width="100" />
            <el-table-column label="进出口岸" prop="impexpPort" width="120" />
            <el-table-column label="录入单位" prop="inputEtpsNm" min-width="150" show-overflow-tooltip />
            <el-table-column label="备注" prop="rmk" min-width="150" show-overflow-tooltip />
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
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import sasNptsEmlApi from '@/application/api/sasNptsEmlApi.ts';
import type { SasNptsEmlHeadDto } from '@/application/model/dto/SasNptsEmlHeadDto';
import type { SasNptsEmlQuery } from '@/application/model/query/SasNptsEmlQuery';
import { SystemConsts } from '@/application/common/SystemConsts';

const emits = defineEmits<{
  change: [eml: SasNptsEmlHeadDto | null];
}>();

const visible = defineModel<boolean>();

const emlGrid = useDataGrid<SasNptsEmlHeadDto>();
const emlGridParams = useDataGridParams<SasNptsEmlQuery>({});

const queryEml = async (reset: boolean = false) => {
  try {
    reset && emlGridParams.reset();
    emlGrid.startLoading();
    const result = await sasNptsEmlApi.query(emlGridParams.query, emlGrid.pagination);
    emlGrid.updatePage(result);
  } finally {
    emlGrid.finishLoading();
  }
};

const handleSelectEml = (row: SasNptsEmlHeadDto) => {
  emits('change', row);
  visible.value = false;
};

const handleClose = () => {
  visible.value = false;
};

watch(visible, newVal => {
  if (newVal) {
    queryEml();
  }
});
</script>
