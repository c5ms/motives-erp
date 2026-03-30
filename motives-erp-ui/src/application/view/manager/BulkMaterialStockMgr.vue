<template>
  <app-page>
    <app-grid-view :grid="stockGrid"
      pagination
      query-form-label-width="5em"
      show-query-form
      @query="queryStock" >
      <template #form>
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
          <span>大货物料</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryStock()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryStock(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="stockGrid.rows" border height="100%" highlight-current-row row-key="id">
          <el-table-column label="ID" prop="id" align="center" width="60"/>
          <el-table-column label="物料" v-slot="{row}" min-width="440">
            <material-cell v-if="row.material" :material="row.material" :columns="4" show-main show-others border/>
          </el-table-column>
          <el-table-column label="供应商" v-slot="{row}" min-width="150">
            <supplier-cell v-if="row.supplier" :supplier="row.supplier" border/>
          </el-table-column>
          <el-table-column label="生产工厂" v-slot="{row}" min-width="150">
            <factory-cell v-if="row.factory" :factory="row.factory" border/>
          </el-table-column>
          <el-table-column label="大货订单" v-slot="{row}" min-width="200">
              <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder"  border/>
          </el-table-column>
          <el-table-column label="数量信息" v-slot="{row}" width="240">
            <div class="rich-cell-box">
              <div class="space-y-1 grid grid-cols-2">
                <div class="flex space-x-1">
                  <span class="text-gray-500">总数量:</span>
                  <span class="text-orange-600 font-semibold">
                    {{ formatNumber(row.totalQty) }}
                    {{ row.material?.purchaseUnit ? bizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) : '' }}
                  </span>
                </div>
                <div class="flex space-x-1">
                  <span class="text-gray-500">可用数量:</span>
                  <span class="text-orange-600 font-semibold">
                    {{ formatNumber(row.availableQty) }}
                    {{ row.material?.purchaseUnit ? bizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) : '' }}
                  </span>
                </div>
                <div class="flex space-x-1">
                  <span class="text-gray-500">总量:</span>
                  <span>{{ formatNumber((row.totalQty ?? 0) * (row.material?.conversionRate ?? 1)) }}{{ row.material?.baseUnit ? bizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}</span>
                </div>
                <div class="flex space-x-1">
                  <span class="text-gray-500">可用:</span>
                  <span>{{ formatNumber((row.availableQty ?? 0) * (row.material?.conversionRate ?? 1)) }}{{ row.material?.baseUnit ? bizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}</span>
                </div>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="价值信息" v-slot="{row}" width="150">
            <div class="rich-cell-box">
              <div class="space-y-1">
                <div class="flex justify-between">
                  <span class="text-gray-500">成本价:</span>
                  <span class="text-right">{{ formatMoney(row.unitPrice) }}</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-gray-500">总成本:</span>
                  <span class="text-right">{{ formatMoney(row.totalValue) }}</span>
                </div>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="出入库时间" v-slot="{row}" width="150">
            <div class="rich-cell-box">
              <div class="space-y-1">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">入库:</span>
                  <span>{{ row.stockInTime ? utils.formatter.date(row.stockInTime, SystemFormats.date) : '-' }}</span>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">出库:</span>
                  <span>{{ row.stockOutTime ? utils.formatter.date(row.stockOutTime, SystemFormats.date) : '-' }}</span>
                </div>
              </div>
            </div>
          </el-table-column>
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
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppTag from '@/framework/component/AppTag.vue';
import MaterialCell from '@/application/view/support/cell/MaterialCell.vue';
import SupplierCell from '@/application/view/support/cell/SupplierCell.vue';
import FactoryCell from '@/application/view/support/cell/FactoryCell.vue';
import BulkOrderCell from '@/application/view/support/cell/BulkOrderCell.vue';
import MaterialPurchaseOrderCell from '@/application/view/support/cell/MaterialPurchaseOrderCell.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import { SystemFormats } from '@/application/common/const.ts';
import MaterialSelectV2 from '@/application/view/support/select/MaterialSelectV2.vue';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';

const stockGrid = useDataGrid<StockDto>();
const stockGridParams = useDataGridParams<StockQuery>({});
const showDetail = ref(false);
const selectedStockId = ref<number | undefined>();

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

const queryStock = async (reset = false) => {
  try {
    if (reset) stockGridParams.reset();
    stockGrid.startLoading();
    const result = await stockApi.queryBulkMaterial(stockGridParams.query, stockGrid.pagination);
    stockGrid.updatePage(result);
  } catch (error) {
    Notifier.messageError((error as Error).message || '查询失败');
  } finally {
    stockGrid.finishLoading();
  }
};

queryStock();
</script>
