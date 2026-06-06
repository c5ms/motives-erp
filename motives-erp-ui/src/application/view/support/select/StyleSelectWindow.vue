<template>
  <el-dialog v-model="visible" append-to-body width="80%" @close="handleClose" title="选择款式">
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="styleGrid" pagination query-form-label-width="5em" show-query-form @query="queryStyle">
        <template #form>
          <app-grid-param label="客户">
            <customer-select-v2 v-model="styleGridParams.query.customerId" clearable placeholder="全部" />
          </app-grid-param>
          <app-grid-param label="款号">
            <el-input v-model="styleGridParams.query.bulkStyleNo" clearable placeholder="包含" />
          </app-grid-param>
          <app-grid-param label="款式名称">
            <el-input v-model="styleGridParams.query.styleName" clearable placeholder="包含" />
          </app-grid-param>
          <app-grid-param label="款式季节">
            <el-input v-model="styleGridParams.query.styleSeason" clearable placeholder="包含" />
          </app-grid-param>
          <app-grid-param label="款式年份">
            <el-input-number v-model="styleGridParams.query.styleYear" clearable controls-position="right" :min="2000" :max="2100" />
          </app-grid-param>
          <app-grid-param label="状态">
            <app-dict-select v-model="styleGridParams.query.status" :dictionary="SysDictionary.StyleStatus" clearable placeholder="全部" />
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryStyle()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="queryStyle(true)">重置</el-button>
        </template>

        <template #data>
          <el-table :data="styleGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-dblclick="handleSelectStyle">
            <el-table-column label="#" prop="id" width="60" />
            <el-table-column label="客户" width="120" prop="customer.shortName" />
            <el-table-column label="大货款号" prop="bulkStyleNo" width="120" :formatter="appGridFormatter.link(handleSelectStyle)" />
            <el-table-column label="款式名称" prop="styleName" width="180" />
            <el-table-column label="款式季节" prop="styleSeason" width="100" />
            <el-table-column label="款式年份" prop="styleYear" align="center" width="90" />
            <el-table-column label="款式描述" prop="styleDescription" min-width="150" show-overflow-tooltip />
            <el-table-column label="状态" prop="status" align="center" width="90" :formatter="appGridFormatter.dict(SysDictionary.StyleStatus)" />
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
import styleApi from '@/application/api/styleApi.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto';
import type { StyleQuery } from '@/application/model/query/StyleQuery';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';

const emits = defineEmits<{
  change: [style: StyleDto | null];
}>();

const visible = defineModel<boolean>();

const styleGrid = useDataGrid<StyleDto>();
const styleGridParams = useDataGridParams<StyleQuery>({});

const queryStyle = async (reset: boolean = false) => {
  try {
    reset && styleGridParams.reset();
    styleGrid.startLoading();
    const result = await styleApi.query(styleGridParams.query, styleGrid.pagination);
    styleGrid.updatePage(result);
  } finally {
    styleGrid.finishLoading();
  }
};

const handleSelectStyle = (row: StyleDto) => {
  emits('change', row);
  visible.value = false;
};

const handleClose = () => {
  visible.value = false;
};

watch(visible, newVal => {
  if (newVal) {
    queryStyle();
  }
});
</script>
