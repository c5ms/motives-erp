<template>
  <app-page>
    <app-grid-view :grid="reportGrid" pagination query-form-label-width="5em" show-query-form @query="queryReport">

      <template #form>
        <app-grid-params-field label="客户">
          <customer-select-v2 v-model="reportGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model.trim="reportGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="日期" label-width="2em">
          <app-date-range v-model:end="reportGridParams.query.reportDateTo" v-model:start="reportGridParams.query.reportDateFrom" picker-type="daterange"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <app-icon :icon="List"/>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryReport()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryReport(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="reportGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="ID" prop="id" width="80"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="日期" prop="reportDate" width="110"/>
          <el-table-column label="工厂" prop="factory.shortName"/>
          <el-table-column label="订单编号" prop="bulkOrder.no" v-slot="{row}" width="120">
            <bulk-order-link :no="row.bulkOrder.no"/>
          </el-table-column>
          <el-table-column label="客户订单号" v-slot="{row}" width="150">
            {{ row.bulkOrder?.customerOrderNo || '-' }}{{ row.bulkOrder?.customerOrderItemNo ? '-' + row.bulkOrder.customerOrderItemNo : '' }}
          </el-table-column>
          <el-table-column label="客户" prop="customer.shortName" width="100"/>
          <el-table-column label="款号" prop="styleNo" width="100"/>
          <el-table-column label="颜色" prop="color" show-overflow-tooltip width="100"/>
          <el-table-column label="生产班组" prop="productionTeam" show-overflow-tooltip width="100"/>
          <el-table-column label="下单数量" prop="bulkOrder.totalQuantity" v-slot="{row}" align="right" width="100">
            <span class="font-semibold text-gray-700">{{ utils.formatter.number(row.bulkOrder?.totalQuantity || 0) }}</span>
          </el-table-column>
          <el-table-column label="订单交期" prop="bulkOrder.deliveryDate" align="center" width="100" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="在册人数" prop="registeredCount" v-slot="{row}" align="right" width="90">
            {{ utils.formatter.number(row.registeredCount || 0) }}
          </el-table-column>
          <el-table-column label="出勤人数" prop="attendanceCount" v-slot="{row}" align="right" width="90">
            {{ utils.formatter.number(row.attendanceCount || 0) }}
          </el-table-column>
          <el-table-column v-slot="{row}" align="right" label="裁剪数量" prop="cuttingQuantity" width="100">
            {{ utils.formatter.number(row.cuttingQuantity || 0) }}
          </el-table-column>
          <el-table-column v-slot="{row}" align="right" label="上线数量" prop="onlineQuantity" width="100">
            {{ utils.formatter.number(row.onlineQuantity || 0) }}
          </el-table-column>
          <el-table-column v-slot="{row}" align="right" label="下线数量" prop="offlineQuantity" width="100">
            <span class="font-semibold text-green-600">{{ utils.formatter.number(row.offlineQuantity || 0) }}</span>
          </el-table-column>
          <el-table-column v-slot="{row}" align="right" label="整熨数量" prop="ironingQuantity" width="100">
            {{ utils.formatter.number(row.ironingQuantity || 0) }}
          </el-table-column>
          <el-table-column v-slot="{row}" align="right" label="包装数量" prop="packagingQuantity" width="100">
            {{ utils.formatter.number(row.packagingQuantity || 0) }}
          </el-table-column>
          <el-table-column label="备注" min-width="150" prop="remark" show-overflow-tooltip>
            <template #default="{row}">
              <span class="text-gray-600">{{ row.remark || '-' }}</span>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import {List, Search, Undo} from "@icon-park/vue-next";
import productionReportApi from '@/application/api/productionReportApi.ts';
import type ProductionReportDto from '@/application/model/dto/ProductionReportDto.ts';
import type ProductionReportQuery from '@/application/model/query/ProductionReportQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import {SystemFormats} from "@/application/common/const.ts";
import AppIcon from "@/framework/component/AppIcon.vue";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import AppDateRange from "@/framework/component/AppDateRange.vue";
import utils from "@/framework/util/Utils.ts";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";

const reportGrid = useDataGrid<ProductionReportDto>();
const reportGridParams = useDataGridParams<ProductionReportQuery>({})

const queryReport = async (reset: boolean = false) => {
  try {
    reset && reportGridParams.reset();
    reportGrid.startLoading();
    const result = await productionReportApi.query(reportGridParams.query, reportGrid.pagination);
    reportGrid.updatePage(result)
  } finally {
    reportGrid.finishLoading();
  }
};

queryReport()
</script>
