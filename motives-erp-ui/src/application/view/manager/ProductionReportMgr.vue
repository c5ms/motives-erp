<template>
  <app-page>
    <app-grid-view :grid="reportGrid" pagination query-form-label-width="5em" show-query-form @query="queryReport">
      <template #form>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="reportGridParams.query.customerId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="reportGridParams.query.styleId" clearable placeholder="请选择款式" />
        </app-grid-param>
        <app-grid-param label="工厂">
          <factory-select-v2 v-model="reportGridParams.query.factoryId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="大货单号">
          <el-input v-model.trim="reportGridParams.query.bulkOrderNo" clearable placeholder="请输入大货单号" />
        </app-grid-param>
        <app-grid-param label="日期" label-width="2em">
          <app-date-range v-model:end="reportGridParams.query.reportDateTo" v-model:start="reportGridParams.query.reportDateFrom" picker-type="daterange" />
        </app-grid-param>
      </template>

      <template #title>
        <app-icon :icon="List" />
        <span>大货生产日报</span>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryReport()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryReport(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="reportGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="ID" prop="id" width="80" />
          <el-table-column label="款名" prop="style.styleName" width="150" />
          <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" align="center" label="日期" prop="reportDate" width="110" />
          <el-table-column label="工厂" prop="factory.shortName" />
          <el-table-column label="订单编号" prop="bulkOrder.no" v-slot="{ row }" width="130">
            <bulk-order-link :no="row.bulkOrder.no" />
          </el-table-column>
          <el-table-column label="客户订单号" v-slot="{ row }" width="150">{{ row.bulkOrder?.po || '-' }}{{ row.bulkOrder?.poItem ? '-' + row.bulkOrder.poItem : '' }}</el-table-column>
          <el-table-column label="客户" prop="customer.shortName" width="100" />
          <el-table-column label="大货款号" prop="style.bulkStyleNo" width="100" />
          <el-table-column label="颜色" prop="color" show-overflow-tooltip width="100" />
          <el-table-column label="生产班组" prop="productionTeam" show-overflow-tooltip width="100" />
          <el-table-column label="下单数量" prop="bulkOrder.totalOrderQuantity" v-slot="{ row }" align="right" width="100">
            <span class="font-semibold text-gray-700">{{ utils.formatter.number(row.bulkOrder?.totalOrderQuantity || 0) }}</span>
          </el-table-column>
          <el-table-column label="订单要求出厂日" prop="bulkOrder.requiredFactoryDate" align="center" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="在册人数" prop="registeredCount" v-slot="{ row }" align="right" width="90">
            {{ utils.formatter.number(row.registeredCount || 0) }}
          </el-table-column>
          <el-table-column label="出勤人数" prop="attendanceCount" v-slot="{ row }" align="right" width="90">
            {{ utils.formatter.number(row.attendanceCount || 0) }}
          </el-table-column>
          <el-table-column v-slot="{ row }" align="right" label="裁剪数量" prop="additionalQuantity" width="100">
            {{ utils.formatter.number(row.additionalQuantity || 0) }}
          </el-table-column>
          <el-table-column v-slot="{ row }" align="right" label="上线数量" prop="onlineQuantity" width="100">
            {{ utils.formatter.number(row.onlineQuantity || 0) }}
          </el-table-column>
          <el-table-column v-slot="{ row }" align="right" label="下线数量" prop="offlineQuantity" width="100">
            <span class="font-semibold text-green-600">{{ utils.formatter.number(row.offlineQuantity || 0) }}</span>
          </el-table-column>
          <el-table-column v-slot="{ row }" align="right" label="整熨数量" prop="ironingQuantity" width="100">
            {{ utils.formatter.number(row.ironingQuantity || 0) }}
          </el-table-column>
          <el-table-column v-slot="{ row }" align="right" label="包装数量" prop="packagingQuantity" width="100">
            {{ utils.formatter.number(row.packagingQuantity || 0) }}
          </el-table-column>
          <el-table-column label="备注" min-width="150" prop="remark" show-overflow-tooltip>
            <template #default="{ row }">
              <span class="text-gray-600">{{ row.remark || '-' }}</span>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import { List, RefreshLeft, Search } from '@element-plus/icons-vue';
import productionReportApi from '@/application/api/productionReportApi.ts';
import type { ProductionReportDto } from '@/application/model/dto/ProductionReportDto';
import type { ProductionReportQuery } from '@/application/model/query/ProductionReportQuery';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import AppIcon from '@/framework/component/AppIcon.vue';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import AppDateRange from '@/framework/component/AppDateRange.vue';
import utils from '@/framework/util/Utils.ts';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';

const reportGrid = useDataGrid<ProductionReportDto>();
const reportGridParams = useDataGridParams<ProductionReportQuery>({});

const queryReport = async (reset: boolean = false) => {
  try {
    reset && reportGridParams.reset();
    reportGrid.startLoading();
    const result = await productionReportApi.query(reportGridParams.query, reportGrid.pagination);
    reportGrid.updatePage(result);
  } finally {
    reportGrid.finishLoading();
  }
};

queryReport();
</script>
