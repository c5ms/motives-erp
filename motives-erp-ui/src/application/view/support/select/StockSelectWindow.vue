<template>
  <el-dialog v-model="visible" append-to-body width="90%" title="选择库存" @close="handleClose">
    <div class="p-2 size-full h-[680px]">
      <app-grid-view
        :grid="stockGrid"
        pagination
        query-form-label-width="6em"
        show-query-form
        @query="queryStocks"
      >
        <template #form>
          <app-grid-param label="库存类型">
            <app-dict-select v-model="stockGridParams.query.stockType" :dictionary="SysDictionary.MaterialStockType" clearable placeholder="全部"/>
          </app-grid-param>
          <app-grid-param label="物料品号">
            <el-input v-model.trim="stockGridParams.query.materialCodeKeyword" clearable placeholder="按物料品号/编码筛选" @keyup.enter="queryStocks()"/>
          </app-grid-param>
          <app-grid-param label="供应商">
            <supplier-select-v2 v-model="stockGridParams.query.supplierId" clearable placeholder="全部"/>
          </app-grid-param>
          <app-grid-param label="工厂">
            <factory-select-v2 v-model="stockGridParams.query.factoryId" clearable placeholder="全部"/>
          </app-grid-param>
          <app-grid-param label="客户">
            <customer-select-v2 v-model="stockGridParams.query.customerId" clearable placeholder="全部"/>
          </app-grid-param>
          <app-grid-param label="订单编号">
            <el-input v-model.trim="stockGridParams.query.bulkOrderNo" clearable placeholder="请输入大货订单号"/>
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryStocks()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="queryStocks(true)">重置</el-button>
        </template>

        <template #data>
          <el-table :data="stockGrid.rows" border height="100%" highlight-current-row row-key="id" @row-click="handleSelect">
            <el-table-column label="ID" prop="id" width="70" align="center"/>
            <el-table-column label="库存类型" width="110" align="center">
              <template #default="{ row }">
                <app-tag v-if="row.stockType" :type="getStockTypeColor(row.stockType)">{{ stockTypeLabel(row.stockType) }}</app-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column label="供应商品号" prop="material.supplierArticle" min-width="120" show-overflow-tooltip/>
            <el-table-column label="品名" prop="material.invoiceName" min-width="160" show-overflow-tooltip/>
            <el-table-column label="供应商" prop="supplier.shortName" width="120"/>
            <el-table-column label="工厂" prop="factory.shortName" width="120"/>
            <el-table-column label="客户" width="100">
              <template #default="{ row }">
                <span>{{ row.customer?.shortName || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="大货订单" width="120">
              <template #default="{ row }">
                <span>{{ row.bulkOrder?.no || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="总数量" width="120" align="right">
              <template #default="{ row }">
                <span class="text-orange-600 font-semibold">{{ formatNumber(row.totalQty) }}{{ purchaseUnitSuffix(row) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="可用数量" width="120" align="right">
              <template #default="{ row }">
                <span class="text-orange-600 font-semibold">{{ formatNumber(row.availableQty) }}{{ purchaseUnitSuffix(row) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="成本价" width="100" align="right">
              <template #default="{ row }">
                <span>{{ formatMoney(row.unitPrice) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="总成本" width="100" align="right">
              <template #default="{ row }">
                <span>{{ formatMoney(row.totalValue) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="入库时间" width="110">
              <template #default="{ row }">
                <span>{{ row.stockInTime ? utils.formatter.date(row.stockInTime, SystemConsts.format_date) : '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="80" align="center">
              <template #default="{ row }">
                <app-tag v-if="row.locked" type="danger">锁定</app-tag>
                <app-tag v-else-if="row.shared" type="info">共享</app-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
          </el-table>
        </template>
      </app-grid-view>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import { watch } from 'vue';
import { RefreshLeft, Search } from '@element-plus/icons-vue';
import type { StockDto } from '@/application/model/dto/StockDto.ts';
import type { StockQuery } from '@/application/model/query/StockQuery.ts';
import stockApi from '@/application/api/stockApi.ts';
import Notifier from '@/framework/util/Notifier.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppTag from '@/framework/component/AppTag.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';

const emits = defineEmits<{
  change: [stock: StockDto | null];
}>();

const visible = defineModel<boolean>();

const stockGrid = useDataGrid<StockDto>();
const stockGridParams = useDataGridParams<StockQuery>({});

const formatMoney = (amount?: number | null) => {
  if (amount == null) return '-';
  return utils.formatter.money(amount, { currency: 'CNY', digits: 2 });
};

const formatNumber = (value?: number | null) => {
  if (value == null) return '-';
  return utils.formatter.number(value, { digits: 2 });
};

const purchaseUnitSuffix = (row: StockDto) => {
  const code = row.material?.purchaseUnit;
  if (!code) return '';
  const label = bizDictionary.MaterialUnit.findLabel(code);
  return label ? ` ${label}` : '';
};

const stockTypeLabel = (code: string) => {
  const entry = SysDictionary.MaterialStockType.findEntry(code);
  if (entry) return entry.label;
  return SysDictionary.StockType.findLabel(code) ?? code;
};

const getStockTypeColor = (code: string): "primary" | "success" | "warning" | "danger" | "info" => {
  const entry = SysDictionary.MaterialStockType.findEntry(code);
  return entry?.type || 'info';
};

const queryStocks = async (reset = false) => {
  try {
    if (reset) stockGridParams.reset();
    stockGrid.startLoading();
    const { stockType, ...rest } = stockGridParams.query;
    const params: StockQuery = {
      ...rest,
      ...(stockType ? { stockTypes: [stockType] } : {}),
    };
    const result = await stockApi.queryForSelect(params, stockGrid.pagination);
    stockGrid.updatePage(result);
  } catch (e) {
    stockGrid.clear();
    Notifier.messageError((e as Error).message || '加载库存失败');
  } finally {
    stockGrid.finishLoading();
  }
};

const handleSelect = (row: StockDto) => {
  emits('change', row);
  visible.value = false;
};

const handleClose = () => {
  visible.value = false;
};

watch(visible, (v) => {
  if (v) queryStocks(true);
});
</script>
