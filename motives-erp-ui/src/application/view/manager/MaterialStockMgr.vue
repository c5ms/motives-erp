<template>
  <app-page>
    <app-grid-view :grid="stockGrid"
      pagination
      query-form-label-width="5em"
      show-query-form
      @query="queryStock" >
      <template #form>
        <app-grid-param label="库存类型">
          <app-dict-select v-model="stockGridParams.query.stockType"
            :dictionary="SysDictionary.MaterialStockType"
            clearable
            placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="物料">
          <material-select-v2 v-model="stockGridParams.query.materialId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="stockGridParams.query.supplierId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="工厂">
          <factory-select-v2 v-model="stockGridParams.query.factoryId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="stockGridParams.query.styleId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="订单编号">
          <el-input v-model.trim="stockGridParams.query.bulkOrderNo" clearable placeholder="请输入大货订单号"/>
        </app-grid-param>
        <app-grid-param label="库存状态">
          <app-dict-select v-model="stockGridParams.query.status" :dictionary="SysDictionary.StockStatus" clearable placeholder="全部"/>
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="House"/>
          <span>物料库存</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryStock()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryStock(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="stockGrid.rows" border height="100%" highlight-current-row row-key="id">
          <el-table-column label="库存类型" width="110">
            <template #default="{ row }">
              <span>{{ row.stockType ? stockTypeLabel(row.stockType) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="供应商品号" prop="material.supplierArticle" min-width="120"/>
          <el-table-column label="开票品名" prop="material.invoiceName" min-width="160" show-overflow-tooltip/>
          <el-table-column label="供应商" prop="supplier.shortName" width="120"/>
          <el-table-column label="生产工厂" prop="factory.shortName" width="120"/>
          <el-table-column label="总数量" width="120" align="right">
            <template #default="{ row }">
              <span class="text-orange-600 font-semibold">
                {{ formatNumber(row.totalQty) }}{{ purchaseUnitSuffix(row) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="可用数量" width="120" align="right">
            <template #default="{ row }">
              <span class="text-orange-600 font-semibold">
                {{ formatNumber(row.availableQty) }}{{ purchaseUnitSuffix(row) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="总量(基)" width="120" align="right">
            <template #default="{ row }">
              <span>{{ formatNumber((row.totalQty ?? 0) * (row.material?.conversionRate ?? 1)) }}{{ baseUnitSuffix(row) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="可用(基)" width="120" align="right">
            <template #default="{ row }">
              <span>{{ formatNumber((row.availableQty ?? 0) * (row.material?.conversionRate ?? 1)) }}{{ baseUnitSuffix(row) }}</span>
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
          <el-table-column label="入库时间" prop="stockInTime" width="110"
            :formatter="(row: StockDto) => row.stockInTime ? utils.formatter.date(row.stockInTime, SystemConsts.format_date) : '-'"/>
          <el-table-column label="出库时间" prop="stockOutTime" width="110"
            :formatter="(row: StockDto) => row.stockOutTime ? utils.formatter.date(row.stockOutTime, SystemConsts.format_date) : '-'"/>
          <el-table-column label="库存状态" prop="status" width="100" align="center"
            :formatter="appGridFormatter.dict(SysDictionary.StockStatus)"/>
          <el-table-column label="操作" width="100" align="center" fixed="right">
            <template #default="{row}">
              <el-button type="primary" link @click="openDetail(row)">查看详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <stock-detail v-model="showDetail" :stock-id="selectedStockId"/>
  </app-page>
</template>

<script lang="ts" setup>
import { ref } from 'vue';
import { House, RefreshLeft, Search } from '@element-plus/icons-vue';
import Notifier from '@/framework/util/Notifier.ts';
import StockDetail from '@/application/view/domain/stock/StockDetail.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import stockApi from '@/application/api/stockApi.ts';
import type { StockDto } from '@/application/model/dto/StockDto.ts';
import type { StockQuery } from '@/application/model/query/StockQuery.ts';
import AppIcon from '@/framework/component/AppIcon.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import MaterialSelectV2 from '@/application/view/support/select/MaterialSelectV2.vue';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';

const stockGrid = useDataGrid<StockDto>();
const stockGridParams = useDataGridParams<StockQuery>({});
const showDetail = ref(false);
const selectedStockId = ref<number | undefined>();

const stockTypeLabel = (code: string) => {
  const entry = SysDictionary.MaterialStockType.findEntry(code);
  if (entry) return entry.label;
  return SysDictionary.StockType.findLabel(code) ?? code;
};

const openDetail = (row: StockDto) => {
  selectedStockId.value = row.id;
  showDetail.value = true;
};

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

const baseUnitSuffix = (row: StockDto) => {
  const code = row.material?.baseUnit;
  if (!code) return '';
  return bizDictionary.MaterialUnit.findLabel(code) ?? '';
};

const queryStock = async (reset = false) => {
  try {
    if (reset) stockGridParams.reset();
    stockGrid.startLoading();
    const { stockType, ...rest } = stockGridParams.query;
    const params: StockQuery = {
      ...rest,
      ...(stockType ? { stockTypes: [stockType] } : {}),
    };
    const result = await stockApi.queryMaterialStock(params, stockGrid.pagination);
    stockGrid.updatePage(result);
  } catch (error) {
    Notifier.messageError((error as Error).message || '查询失败');
  } finally {
    stockGrid.finishLoading();
  }
};

queryStock();
</script>
