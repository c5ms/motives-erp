<template>
  <el-dialog v-model="visible" append-to-body width="85%" title="选择样衣库存（可多选）" @close="handleClose">
    <div class="p-2 size-full h-[600px]">
      <app-grid-view :grid="stockGrid" pagination query-form-label-width="5em" show-query-form @query="queryStocks">
        <template #form>
          <app-grid-param label="款号">
            <el-input v-model.trim="stockGridParams.query.styleNoKeyword" clearable placeholder="按款号筛选" @keyup.enter="queryStocks()" />
          </app-grid-param>
          <app-grid-param label="客户">
            <customer-select-v2 v-model="stockGridParams.query.customerId" clearable placeholder="全部" />
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryStocks()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="queryStocks(true)">重置</el-button>
        </template>

        <template #data>
          <el-table ref="tableRef" :data="stockGrid.rows" border height="100%" row-key="id" highlight-current-row @row-click="handleRowClick" @selection-change="(selection: StockDto[]) => (selectedRows = selection)">
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column label="ID" prop="id" width="70" align="center" />
            <el-table-column label="款号" prop="style.styleNo" width="120" show-overflow-tooltip />
            <el-table-column label="颜色" prop="color" width="100" show-overflow-tooltip />
            <el-table-column label="尺码" prop="size" width="100" show-overflow-tooltip />
            <el-table-column label="客户" width="150" show-overflow-tooltip>
              <template #default="{ row }">
                {{ row.customer?.shortName ?? '-' }}
              </template>
            </el-table-column>
            <el-table-column label="样衣来源" width="100">
              <template #default="{ row }">
                <app-dict-render :dictionary="SysDictionary.SampleGarmentSource" :value="row.sampleGarmentSource" />
              </template>
            </el-table-column>
            <el-table-column label="成分描述" prop="composition" width="150" show-overflow-tooltip />
            <el-table-column label="入库单号" prop="inboundNo" width="120" show-overflow-tooltip />
            <el-table-column label="总数量" width="100" align="right">
              <template #default="{ row }">
                {{ row.totalQty ?? '-' }}
              </template>
            </el-table-column>
            <el-table-column label="可用数量" width="100" align="right">
              <template #default="{ row }">
                {{ row.availableQty ?? '-' }}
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
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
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

const queryStocks = async (reset = false) => {
  try {
    if (reset) stockGridParams.reset();
    stockGrid.startLoading();
    const result = await stockApi.querySampleGarment(stockGridParams.query, stockGrid.pagination);
    // 规则：排除已选库存ID
    if (props.excludeStockIds && props.excludeStockIds.length > 0) {
      const filteredRows = result.items.filter((stock: StockDto) => stock.id && !props.excludeStockIds!.includes(stock.id));
      stockGrid.updatePage({ ...result, items: filteredRows });
    } else {
      stockGrid.updatePage(result);
    }
  } catch (e) {
    stockGrid.clear();
    Notifier.messageError((e as Error).message || '加载样衣库存失败');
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