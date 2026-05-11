<template>
  <el-dialog v-model="visible" append-to-body width="80%" title="选择仓库" @close="handleClose">
    <div class="p-2 size-full h-[680px]">
      <app-grid-view :grid="warehouseGrid" pagination query-form-label-width="5em" show-query-form @query="queryWarehouses">
        <template #form>
          <app-grid-param label="名称">
            <el-input v-model="warehouseGridParams.query.name" clearable placeholder="包含" />
          </app-grid-param>
          <app-grid-param label="简称">
            <el-input v-model="warehouseGridParams.query.shortName" clearable placeholder="包含" />
          </app-grid-param>
          <app-grid-param label="类型">
            <app-dict-select v-model="warehouseGridParams.query.type" :dictionary="SysDictionary.WarehouseType" clearable placeholder="全部" />
          </app-grid-param>
          <app-grid-param label="状态">
            <app-dict-select v-model="warehouseGridParams.query.status" :dictionary="SysDictionary.PartnerStatus" clearable placeholder="全部" />
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryWarehouses()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="queryWarehouses(true)">重置</el-button>
        </template>

        <template #data>
          <el-table :data="warehouseGrid.rows" border height="100%" highlight-current-row row-key="id" @row-dblclick="handleSelect">
            <el-table-column label="#" prop="id" width="60" align="center" />
            <el-table-column label="名称" prop="name" width="150" :formatter="appGridFormatter.link(handleSelect)" />
            <el-table-column label="简称" prop="shortName" width="100" />
            <el-table-column label="类型" prop="type" width="100" :formatter="appGridFormatter.dict(SysDictionary.WarehouseType)" />
            <el-table-column label="状态" prop="status" width="90" :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)" />
            <el-table-column label="地址" prop="address" min-width="200" show-overflow-tooltip />
            <el-table-column label="联系人" prop="contactName" width="100" />
            <el-table-column label="联系电话" prop="contactPhone" width="120" />
          </el-table>
        </template>
      </app-grid-view>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import { watch } from 'vue';
import { RefreshLeft, Search } from '@element-plus/icons-vue';
import type { WarehouseDto } from '@/application/model/dto/WarehouseDto.ts';
import type { WarehouseQuery } from '@/application/model/query/WarehouseQuery.ts';
import warehouseApi from '@/application/api/warehouseApi.ts';
import Notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';

const emits = defineEmits<{
  change: [warehouse: WarehouseDto | null];
}>();

const visible = defineModel<boolean>();

const warehouseGrid = useDataGrid<WarehouseDto>();
const warehouseGridParams = useDataGridParams<WarehouseQuery>({});

const queryWarehouses = async (reset = false) => {
  try {
    if (reset) warehouseGridParams.reset();
    warehouseGrid.startLoading();
    const result = await warehouseApi.query(warehouseGridParams.query, warehouseGrid.pagination);
    warehouseGrid.updatePage(result);
  } catch (e) {
    warehouseGrid.clear();
    Notifier.messageError((e as Error).message || '加载仓库失败');
  } finally {
    warehouseGrid.finishLoading();
  }
};

const handleSelect = (row: WarehouseDto) => {
  emits('change', row);
  visible.value = false;
};

const handleClose = () => {
  visible.value = false;
};

watch(visible, v => {
  if (v) queryWarehouses(true);
});
</script>