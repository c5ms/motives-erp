<template>
  <el-dialog v-model="visible" append-to-body width="80%" title="选择大货订单" @close="handleClose">
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
        <template #form>
          <app-grid-param label="订单编号">
            <el-input v-model="params.query.no" clearable placeholder="订单编号" />
          </app-grid-param>
          <app-grid-param label="客户订单号">
            <el-input v-model="params.query.po" clearable placeholder="客户订单号" />
          </app-grid-param>
          <app-grid-param label="客户">
            <customer-select-v2 v-model="params.query.customerId" clearable placeholder="全部" />
          </app-grid-param>
          <app-grid-param label="款式">
            <style-select-v2 v-model="params.query.styleId" clearable placeholder="全部" />
          </app-grid-param>
          <app-grid-param label="状态">
            <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.BulkOrderStatus" clearable placeholder="全部" />
          </app-grid-param>
        </template>
        <template #buttons>
          <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
        </template>
        <template #data>
          <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @current-change="handleCurrentChange" @row-dblclick="handleSelectRow">
            <el-table-column label="订单编号" prop="no" width="130">
              <template #default="{ row }">
                <bulk-order-link v-if="row.no" :no="row.no" />
              </template>
            </el-table-column>
            <el-table-column label="客户" prop="customer.shortName" width="120" />
            <el-table-column label="大货款号" prop="style.bulkStyleNo" width="100" />
            <el-table-column label="客户订单号" width="140">
              <template #default="{ row }">{{ [row.po, row.poItem].filter(Boolean).join('-') || '–' }}</template>
            </el-table-column>
            <el-table-column label="颜色" prop="color" width="80" />
            <el-table-column label="接单工厂" prop="takingFactory.shortName" width="100" />
            <el-table-column label="状态" prop="status" align="center" width="90" :formatter="appGridFormatter.dict(SysDictionary.BulkOrderStatus)" />
          </el-table>
        </template>
      </app-grid-view>
    </div>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :disabled="!selected" @click="confirm">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { RefreshLeft, Search } from '@element-plus/icons-vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import bulkOrderApi from '@/application/api/bulkOrderApi.ts';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { BulkOrderQuery } from '@/application/model/query/BulkOrderQuery.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';

const emits = defineEmits<{ change: [item: BulkOrderDto | null] }>();
const visible = defineModel<boolean>({ required: true });

const grid = useDataGrid<BulkOrderDto>();
const params = useDataGridParams<BulkOrderQuery>({});
const selected = ref<BulkOrderDto | null>(null);

const query = async (reset = false) => {
  try {
    if (reset) params.reset();
    grid.startLoading();
    const result = await bulkOrderApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleCurrentChange = (row: BulkOrderDto | null) => {
  selected.value = row;
};

const handleSelectRow = (row: BulkOrderDto) => {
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
