<template>
  <el-dialog v-model="visible" append-to-body width="85%" title="选择库存（可多选）" @close="handleClose">
    <div class="p-2 size-full h-[680px]">
      <app-grid-view
        :grid="stockGrid"
        pagination
        query-form-label-width="6em"
        show-query-form
        @query="queryStocks"
      >
        <template #form>
          <app-grid-param label="物料品号">
            <el-input
              v-model.trim="stockGridParams.query.materialCodeKeyword"
              clearable
              placeholder="按物料品号/编码筛选"
              @keyup.enter="queryStocks()"
            />
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryStocks()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="queryStocks(true)">重置</el-button>
        </template>

        <template #data>
          <el-table
            ref="tableRef"
            :data="stockGrid.rows"
            border
            height="100%"
            row-key="id"
            highlight-current-row
            @row-click="handleRowClick"
            @selection-change="(selection: StockDto[]) => (selectedRows = selection)"
          >
            <el-table-column type="selection" width="55" align="center"/>
            <el-table-column label="ID" prop="id" width="70" align="center"/>
            <el-table-column label="物料" min-width="260">
              <template #default="{ row }">
                <material-cell v-if="row.material" :material="row.material" :columns="2" show-main border/>
              </template>
            </el-table-column>
            <el-table-column label="供应商" min-width="140">
              <template #default="{ row }">
                <supplier-cell v-if="row.supplier" :supplier="row.supplier" border/>
              </template>
            </el-table-column>
            <el-table-column label="工厂" min-width="140">
              <template #default="{ row }">
                <factory-cell v-if="row.factory" :factory="row.factory" border/>
              </template>
            </el-table-column>
            <el-table-column label="可用数量" width="120" align="right">
              <template #default="{ row }">
                {{ formatNumber(row.availableQty) }}
                {{ row.material?.purchaseUnit ? bizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) : '' }}
              </template>
            </el-table-column>
            <el-table-column label="单价" width="110" align="right">
              <template #default="{ row }">
                {{ formatMoney(row.unitPrice) }}
              </template>
            </el-table-column>
          </el-table>
        </template>
      </app-grid-view>
    </div>
    <template #footer>
      <span class="text-gray-600">已选 {{ selectedRows.length }} 条</span>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :disabled="selectedRows.length === 0" @click="handleConfirm">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { RefreshLeft, Search } from '@element-plus/icons-vue';
import type { StockDto } from '@/application/model/dto/StockDto.ts';
import type { StockQuery } from '@/application/model/query/StockQuery.ts';
import stockApi from '@/application/api/stockApi.ts';
import Notifier from '@/framework/util/Notifier.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import MaterialCell from '@/application/view/support/cell/MaterialCell.vue';
import SupplierCell from '@/application/view/support/cell/SupplierCell.vue';
import FactoryCell from '@/application/view/support/cell/FactoryCell.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';

const props = defineProps<{
  excludeStockIds?: number[];
}>();

const emits = defineEmits<{
  change: [stocks: StockDto[]];
}>();

const visible = defineModel<boolean>();

const tableRef = ref<InstanceType<typeof import('element-plus').ElTable> | null>(null);
const stockGrid = useDataGrid<StockDto>();
const stockGridParams = useDataGridParams<StockQuery>({});
const selectedRows = ref<StockDto[]>([]);

const handleRowClick = (row: StockDto) => {
  tableRef.value?.toggleRowSelection(row);
};

const formatMoney = (amount?: number | null) => {
  if (amount == null) return '-';
  return utils.formatter.money(amount, { currency: 'CNY', digits: 2 });
};

const formatNumber = (value?: number | null) => {
  if (value == null) return '-';
  return utils.formatter.number(value, { digits: 2 });
};

const queryStocks = async (reset = false) => {
  try {
    if (reset) stockGridParams.reset();
    stockGrid.startLoading();
    const result = await stockApi.queryForSelect(stockGridParams.query, stockGrid.pagination);
    stockGrid.updatePage(result);
  } catch (e) {
    stockGrid.clear();
    Notifier.messageError((e as Error).message || '加载库存失败');
  } finally {
    stockGrid.finishLoading();
  }
};

const handleConfirm = () => {
  emits('change', selectedRows.value);
  visible.value = false;
};

const handleClose = () => {
  visible.value = false;
};

watch(visible, (v) => {
  if (v) {
    selectedRows.value = [];
    queryStocks(true);
  }
});
</script>
