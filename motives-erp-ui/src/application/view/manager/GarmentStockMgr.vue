<template>
  <app-page>
    <app-grid-view :grid="stockGrid" pagination query-form-label-width="5em" show-query-form @query="queryStock">
      <template #form>
        <app-grid-param label="库存状态">
          <app-dict-select v-model="stockGridParams.query.status" :dictionary="SysDictionary.StockStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="stockGridParams.query.supplierId" placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="工厂">
          <factory-select-v2 v-model="stockGridParams.query.factoryId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="是否锁定">
          <el-select v-model="stockGridParams.query.locked" clearable placeholder="全部">
            <el-option :value="true" label="是" />
            <el-option :value="false" label="否" />
          </el-select>
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="House" />
          <span>成衣库存</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryStock()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryStock(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" highlight-current-row :data="stockGrid.rows" border row-key="id">
          <el-table-column label="ID" prop="id" align="center" width="60" />
          <el-table-column label="库存状态" v-slot="{ row }" width="100">
            <app-dict-render :dictionary="SysDictionary.StockStatus" :value="row.status" />
          </el-table-column>
          <el-table-column label="大货款号" prop="style.bulkStyleNo" width="120" show-overflow-tooltip />
          <el-table-column label="客户" v-slot="{ row }" width="100" show-overflow-tooltip>
            {{ row.customer?.shortName ?? '-' }}
          </el-table-column>
          <el-table-column label="供应商" v-slot="{ row }" min-width="150">
            <supplier-cell v-if="row.supplier" :supplier="row.supplier" />
            <span v-else>-</span>
          </el-table-column>
          <el-table-column label="工厂" v-slot="{ row }" min-width="150">
            <factory-cell v-if="row.factory" :factory="row.factory" />
            <span v-else>-</span>
          </el-table-column>
          <el-table-column label="数量信息" width="200" v-slot="{ row }">
            <div class="space-y-1 text-sm">
              <div class="flex justify-between">
                <span class="text-gray-500">总数量:</span>
                <span>{{ formatNumber(row.totalQty) }}</span>
              </div>
              <div class="flex justify-between">
                <span class="text-gray-500">可用数量:</span>
                <span>{{ formatNumber(row.availableQty) }}</span>
              </div>
              <div class="flex justify-between">
                <span class="text-gray-500">锁定数量:</span>
                <span>{{ formatNumber(row.lockedQty) }}</span>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="单价" width="100" align="right" v-slot="{ row }">
            {{ formatMoney(row.unitPrice) }}
          </el-table-column>
          <el-table-column label="总价值" width="130" align="right" v-slot="{ row }">
            {{ formatMoney(row.totalValue) }}
          </el-table-column>
          <el-table-column label="状态" width="130" v-slot="{ row }">
            <div class="space-y-1">
              <app-tag v-if="row.locked" type="warning">已锁定</app-tag>
              <app-tag v-else type="info">未锁定</app-tag>
              <app-tag v-if="row.shared" type="success">共享</app-tag>
              <app-tag v-if="row.status === 'EMPTY'" type="info">空</app-tag>
            </div>
          </el-table-column>
          <el-table-column label="入库时间" prop="stockInTime" width="150">
            <template #default="{ row }">
              {{ row.stockInTime ? utils.formatter.date(row.stockInTime, SystemConsts.format_datetime) : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="出库时间" prop="stockOutTime" width="150">
            <template #default="{ row }">
              {{ row.stockOutTime ? utils.formatter.date(row.stockOutTime, SystemConsts.format_datetime) : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" align="center" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="openDetail(row)">查看详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <stock-detail v-model="showDetail" :stock-id="selectedStockId" />
  </app-page>
</template>

<script lang="ts" setup>
import { ref } from 'vue';
import { House, RefreshLeft, Search } from '@element-plus/icons-vue';
import Notifier from '@/framework/util/Notifier.ts';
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
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import SupplierCell from '@/application/view/support/cell/SupplierCell.vue';
import FactoryCell from '@/application/view/support/cell/FactoryCell.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import StockDetail from '@/application/view/domain/stock/StockDetail.vue';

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

const queryStock = async (reset: boolean = false) => {
  try {
    reset && stockGridParams.reset();
    stockGrid.startLoading();
    const result = await stockApi.queryGarment(stockGridParams.query, stockGrid.pagination);
    stockGrid.updatePage(result);
  } catch (error) {
    Notifier.messageError((error as Error).message || '查询失败');
  } finally {
    stockGrid.finishLoading();
  }
};

queryStock();
</script>
