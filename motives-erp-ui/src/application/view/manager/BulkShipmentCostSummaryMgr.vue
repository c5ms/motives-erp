<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="params.query.customerId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="款号">
          <style-select-v2 v-model="params.query.styleId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="提交时间">
          <el-date-picker v-model="params.query.submitDateStart" clearable placeholder="开始日期" type="date" value-format="YYYY-MM-DD" />
        </app-grid-param>
        <app-grid-param label="至">
          <el-date-picker v-model="params.query.submitDateEnd" clearable placeholder="结束日期" type="date" value-format="YYYY-MM-DD" />
        </app-grid-param>
        <app-grid-param label="发票号">
          <el-input v-model="params.query.invoiceNo" clearable placeholder="模糊搜索" />
        </app-grid-param>
        <app-grid-param label="订单PO">
          <el-input v-model="params.query.orderPo" clearable placeholder="模糊搜索" />
        </app-grid-param>
      </template>

      <template #title>
        <span class="text-lg font-bold">走货成本统计报表</span>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <div class="mb-4 p-4 bg-gray-50 rounded">
          <div class="grid grid-cols-7 gap-4 text-center">
            <div>
              <div class="text-gray-500 text-sm">总数量</div>
              <div class="text-xl font-bold text-gray-800">{{ utils.formatter.number(totalShipQuantity, { digits: 0 }) }}</div>
            </div>
            <div>
              <div class="text-gray-500 text-sm">$面料成本</div>
              <div class="text-xl font-bold text-gray-800">{{ utils.formatter.money(totalFabricCostUsd, { currency: 'USD' }) }}</div>
            </div>
            <div>
              <div class="text-gray-500 text-sm">$辅料成本</div>
              <div class="text-xl font-bold text-gray-800">{{ utils.formatter.money(totalAccessoryCostUsd, { currency: 'USD' }) }}</div>
            </div>
            <div>
              <div class="text-gray-500 text-sm">$加工费</div>
              <div class="text-xl font-bold text-gray-800">{{ utils.formatter.money(totalProcessingCostUsd, { currency: 'USD' }) }}</div>
            </div>
            <div>
              <div class="text-gray-500 text-sm">$成本合计</div>
              <div class="text-xl font-bold text-gray-800">{{ utils.formatter.money(totalCostUsd, { currency: 'USD' }) }}</div>
            </div>
            <div>
              <div class="text-gray-500 text-sm">$收汇合计</div>
              <div class="text-xl font-bold text-green-600">{{ utils.formatter.money(totalForeignExchange, { currency: 'USD' }) }}</div>
            </div>
            <div>
              <div class="text-gray-500 text-sm">$总利润</div>
              <div class="text-xl font-bold" :class="totalProfit >= 0 ? 'text-green-600' : 'text-red-600'">{{ utils.formatter.money(totalProfit, { currency: 'USD' }) }}</div>
            </div>
          </div>
        </div>

        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="基础资料" align="center">
            <el-table-column label="" align="center" header-cell-class-name="empty-header">
              <el-table-column label="成本单编号" prop="costNo" width="120" fixed="left" />
              <el-table-column label="走货往来账户" prop="companyName" width="100" />
              <el-table-column label="客户" prop="customerShortName" width="100" />
              <el-table-column label="出口发票号" prop="invoiceNo" width="140" />
              <el-table-column label="款号" prop="styleNo" width="100" />
              <el-table-column label="订单PO号" prop="orderPo" width="120" />
              <el-table-column label="船期" prop="shipDate" width="100" align="center" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
              <el-table-column label="海关手册号" prop="emlHead" width="120" />
              <el-table-column label="加工厂" prop="factoryName" width="100" />
              <el-table-column label="数量" prop="shipQuantity" width="80" align="right" :formatter="appGridFormatter.number(0)" />
              <el-table-column label="汇率" prop="exchangeRate" width="80" align="center" :formatter="appGridFormatter.number(4)" />
            </el-table-column>
          </el-table-column>

          <el-table-column label="国内走货成本(不含税)" align="center">
            <el-table-column label="" align="center" header-cell-class-name="empty-header">
              <el-table-column label="$面料" prop="fabricCostUsd" width="100" align="right">
                <template #default="{ row }">{{ utils.formatter.money(row.fabricCostUsd, { currency: 'USD' }) }}</template>
              </el-table-column>
              <el-table-column label="$辅料" prop="accessoryCostUsd" width="100" align="right">
                <template #default="{ row }">{{ utils.formatter.money(row.accessoryCostUsd, { currency: 'USD' }) }}</template>
              </el-table-column>
              <el-table-column label="¥面料" prop="fabricCostOriginalWithoutTax" width="100" align="right" :formatter="appGridFormatter.money()" />
              <el-table-column label="¥辅料" prop="accessoryCostOriginalWithoutTax" width="100" align="right" :formatter="appGridFormatter.money()" />
              <el-table-column label="¥加工费" prop="processingCostOriginalWithoutTax" width="100" align="right" :formatter="appGridFormatter.money()" />
              <el-table-column label="¥含税加工费" prop="processingCostWithTaxRmb" width="110" align="right" :formatter="appGridFormatter.money()" />
              <el-table-column label="$美金成本合计" prop="totalUsdCost" width="110" align="right">
                <template #default="{ row }">{{ utils.formatter.money(row.totalUsdCost, { currency: 'USD' }) }}</template>
              </el-table-column>
              <el-table-column label="¥人民币成本合计" prop="totalRmbCost" width="120" align="right" :formatter="appGridFormatter.money()" />
              <el-table-column label="¥始发港杂费" prop="originPortFeeRmb" width="110" align="right">
                <template #default="{ row }">{{ utils.formatter.money(row.originPortFeeRmb ?? 0) }}</template>
              </el-table-column>
              <el-table-column label="¥国内运费" prop="domesticFreightRmb" width="100" align="right">
                <template #default="{ row }">{{ utils.formatter.money(row.domesticFreightRmb ?? 0) }}</template>
              </el-table-column>
            </el-table-column>
          </el-table-column>

          <el-table-column label="美元蒙迪夫成本计算(不含税)" align="center">
            <el-table-column v-for="company in companyNames" :key="company" :label="company" align="center">
              <el-table-column label="$面料" width="90" align="right">
                <template #default="{ row }">{{ utils.formatter.money(getCompanyCost(row, company, 'FABRIC')?.amountUsd ?? 0, { currency: 'USD' }) }}</template>
              </el-table-column>
              <el-table-column label="$辅料" width="90" align="right">
                <template #default="{ row }">{{ utils.formatter.money(getCompanyCost(row, company, 'ACCESSORY')?.amountUsd ?? 0, { currency: 'USD' }) }}</template>
              </el-table-column>
              <el-table-column label="$加工费" width="90" align="right">
                <template #default="{ row }">{{ utils.formatter.money(getCompanyCost(row, company, 'PROCESSING')?.amountUsd ?? 0, { currency: 'USD' }) }}</template>
              </el-table-column>
            </el-table-column>
            <el-table-column label="" align="center" header-cell-class-name="empty-header">
              <el-table-column label="$佣金成本1" prop="commissionCost1Usd" width="100" align="right">
                <template #default="{ row }">{{ utils.formatter.money(row.commissionCost1Usd ?? 0, { currency: 'USD' }) }}</template>
              </el-table-column>
              <el-table-column label="$佣金成本2" prop="commissionCost2Usd" width="100" align="right">
                <template #default="{ row }">{{ utils.formatter.money(row.commissionCost2Usd ?? 0, { currency: 'USD' }) }}</template>
              </el-table-column>
              <el-table-column label="$税金" prop="taxCostUsd" width="100" align="right">
                <template #default="{ row }">{{ utils.formatter.money(row.taxCostUsd ?? 0, { currency: 'USD' }) }}</template>
              </el-table-column>
              <el-table-column label="$国外运费" prop="foreignFreightUsd" width="100" align="right">
                <template #default="{ row }">{{ utils.formatter.money(row.foreignFreightUsd ?? 0, { currency: 'USD' }) }}</template>
              </el-table-column>
              <el-table-column label="$面辅料出口运费" prop="fabricAccessoryExportFreightUsd" width="110" align="right">
                <template #default="{ row }">{{ utils.formatter.money(row.fabricAccessoryExportFreightUsd ?? 0, { currency: 'USD' }) }}</template>
              </el-table-column>
              <el-table-column label="$始发港杂费" prop="originPortFeeUsd" width="110" align="right">
                <template #default="{ row }">{{ utils.formatter.money(row.originPortFeeUsd ?? 0, { currency: 'USD' }) }}</template>
              </el-table-column>
              <el-table-column label="$目的港杂费" prop="destPortFeeUsd" width="110" align="right">
                <template #default="{ row }">{{ utils.formatter.money(row.destPortFeeUsd ?? 0, { currency: 'USD' }) }}</template>
              </el-table-column>
              <el-table-column label="$其他费用" prop="otherCostUsd" width="100" align="right">
                <template #default="{ row }">{{ utils.formatter.money(row.otherCostUsd ?? 0, { currency: 'USD' }) }}</template>
              </el-table-column>
            </el-table-column>
            <el-table-column label="" align="center" header-cell-class-name="empty-header">
              <el-table-column label="$成本合计" prop="totalUsdCost" width="110" align="right">
                <template #default="{ row }">{{ utils.formatter.money(row.totalUsdCost, { currency: 'USD' }) }}</template>
              </el-table-column>
              <el-table-column label="$收汇合计" prop="foreignExchangeAmountUsd" width="110" align="right">
                <template #default="{ row }">{{ utils.formatter.money(row.foreignExchangeAmountUsd, { currency: 'USD' }) }}</template>
              </el-table-column>
              <el-table-column label="$利润" prop="profitUsd" width="100" align="right">
                <template #default="{ row }">
                  <span :class="row.profitUsd >= 0 ? 'text-green-600' : 'text-red-600'">{{ utils.formatter.money(row.profitUsd, { currency: 'USD' }) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="利润率(%)" prop="profitRate" width="100" align="right">
                <template #default="{ row }">
                  <span :class="row.profitRate >= 0 ? 'text-green-600' : 'text-red-600'">{{ utils.formatter.number(row.profitRate, { digits: 2 }) }}</span>
                </template>
              </el-table-column>
            </el-table-column>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue';
import { RefreshLeft, Search } from '@element-plus/icons-vue';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import useDataGrid from '@/framework/util/useDataGrid';
import useDataGridParams from '@/framework/util/useDataGridParams';
import Notifier from '@/framework/util/Notifier';
import appGridFormatter from '@/framework/component/AppGridFormatter';
import utils from '@/framework/util/Utils';
import { SystemConsts } from '@/application/common/SystemConsts';
import bulkShipmentCostApi from '@/application/api/bulkShipmentCostApi';
import type { BulkShipmentCostSummaryItemDto } from '@/application/model/dto/BulkShipmentCostSummaryItemDto';
import type { BulkShipmentCostSummaryQuery } from '@/application/model/query/BulkShipmentCostSummaryQuery';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';

const grid = useDataGrid<BulkShipmentCostSummaryItemDto>();
const params = useDataGridParams<BulkShipmentCostSummaryQuery>({});
const companyNames = ref<string[]>([]);

const getCompanyCost = (row: BulkShipmentCostSummaryItemDto, companyName: string, costType: string) => {
  return row.companyCosts?.find(c => c.companyName === companyName && c.costType === costType);
};

const query = async (reset = false) => {
  try {
    if (reset) params.reset();
    grid.startLoading();
    const result = await bulkShipmentCostApi.querySummary(params.query, grid.pagination);
    const page = result.page;
    grid.queryResult.items = page?.content ?? [];
    grid.queryResult.total = page?.totalElements ?? 0;
    companyNames.value = result.companyNames ?? [];
  } catch (error) {
    Notifier.messageError((error as Error).message || '查询失败');
  } finally {
    grid.finishLoading();
  }
};

const totalShipQuantity = computed(() => {
  return grid.rows.reduce((sum, row) => sum + (row.shipQuantity ?? 0), 0);
});

const totalFabricCostUsd = computed(() => {
  return grid.rows.reduce((sum, row) => sum + (row.fabricCostUsd ?? 0), 0);
});

const totalAccessoryCostUsd = computed(() => {
  return grid.rows.reduce((sum, row) => sum + (row.accessoryCostUsd ?? 0), 0);
});

const totalProcessingCostUsd = computed(() => {
  return grid.rows.reduce((sum, row) => sum + (row.processingCostUsd ?? 0), 0);
});

const totalCostUsd = computed(() => {
  return grid.rows.reduce((sum, row) => sum + (row.totalUsdCost ?? 0), 0);
});

const totalForeignExchange = computed(() => {
  return grid.rows.reduce((sum, row) => sum + (row.foreignExchangeAmountUsd ?? 0), 0);
});

const totalProfit = computed(() => {
  return grid.rows.reduce((sum, row) => sum + (row.profitUsd ?? 0), 0);
});

onMounted(query);
</script>

<style scoped>
.el-table :deep(th.empty-header) {
  border-bottom: none;
}
.el-table :deep(th.empty-header .cell) {
  display: none;
}
</style>
