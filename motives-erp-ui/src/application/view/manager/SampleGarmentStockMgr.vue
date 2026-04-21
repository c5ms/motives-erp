<template>
  <app-page>
    <app-grid-view :grid="stockGrid" pagination query-form-label-width="5em" show-query-form @query="queryStock">
      <template #form>
        <app-grid-param label="库存状态">
          <app-dict-select v-model="stockGridParams.query.status" :dictionary="SysDictionary.StockStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="stockGridParams.query.styleId" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="House" />
          <span>样衣库存</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryStock()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryStock(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" :data="stockGrid.rows" border row-key="id">
          <el-table-column label="ID" prop="id" align="center" width="60" />
          <el-table-column label="库存状态" v-slot="{ row }" width="100">
            <app-dict-render :dictionary="SysDictionary.StockStatus" :value="row.status" />
          </el-table-column>
          <el-table-column label="库存类型" v-slot="{ row }" width="100">
            <app-dict-render :dictionary="SysDictionary.StockType" :value="row.stockType" />
          </el-table-column>
          <el-table-column label="款号" prop="style.styleNo" width="120" show-overflow-tooltip />
          <el-table-column label="客户" v-slot="{ row }" width="100" show-overflow-tooltip>
            {{ row.customer?.shortName ?? '-' }}
          </el-table-column>
          <el-table-column label="打样单号" v-slot="{ row }" width="120" show-overflow-tooltip>
            {{ row.sampleOrder?.no ?? '-' }}
          </el-table-column>
          <el-table-column label="打样单状态" v-slot="{ row }" width="100">
            <app-dict-render :dictionary="SysDictionary.SampleOrderStatus" :value="row.sampleOrder?.status" />
          </el-table-column>
          <el-table-column label="打样单类型" v-slot="{ row }" width="100">
            <app-dict-render :dictionary="SysDictionary.SampleOrderType" :value="row.sampleOrder?.type" />
          </el-table-column>
          <el-table-column label="打样单结果" v-slot="{ row }" width="100">
            <app-dict-render :dictionary="SysDictionary.SampleOrderResult" :value="row.sampleOrder?.result" />
          </el-table-column>
          <el-table-column label="款式" v-slot="{ row }" width="150" show-overflow-tooltip>
            {{ row.sampleOrder?.style?.styleName ?? row.style?.styleName ?? '-' }}
          </el-table-column>
          <el-table-column label="总数量" prop="totalQty" width="90" align="right">
            <template #default="{ row }">{{ formatNumber(row.totalQty) }}</template>
          </el-table-column>
          <el-table-column label="可用数量" prop="availableQty" width="90" align="right">
            <template #default="{ row }">{{ formatNumber(row.availableQty) }}</template>
          </el-table-column>
          <el-table-column label="锁定数量" prop="lockedQty" width="90" align="right">
            <template #default="{ row }">{{ formatNumber(row.lockedQty) }}</template>
          </el-table-column>
          <el-table-column label="单价" width="90" align="right" v-slot="{ row }">
            {{ formatMoney(row.unitPrice) }}
          </el-table-column>
          <el-table-column label="总价值" width="90" align="right" v-slot="{ row }">
            {{ formatMoney(row.totalValue) }}
          </el-table-column>
          <el-table-column label="工厂" v-slot="{ row }" width="120" show-overflow-tooltip>
            {{ row.factory?.name ?? '-' }}
          </el-table-column>
          <el-table-column label="供应商" v-slot="{ row }" width="120" show-overflow-tooltip>
            {{ row.supplier?.shortName ?? '-' }}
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
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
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

const queryStock = async (reset = false) => {
  try {
    reset && stockGridParams.reset();
    stockGrid.startLoading();
    const result = await stockApi.querySampleGarment(stockGridParams.query, stockGrid.pagination);
    stockGrid.updatePage(result);
  } catch (error) {
    Notifier.messageError((error as Error).message || '查询失败');
  } finally {
    stockGrid.finishLoading();
  }
};

queryStock();
</script>
