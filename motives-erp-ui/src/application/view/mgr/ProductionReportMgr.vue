<template>
  <app-page>
    <app-grid-view :grid="reportGrid" @query="queryReport" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="客户">
          <customer-select v-model="reportGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model.trim="reportGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="日期">
          <app-date-range picker-type="daterange" v-model:start="reportGridParams.query.reportDateFrom"  v-model:end="reportGridParams.query.reportDateTo"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <app-icon :icon="List"/>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryReport()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryReport(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="reportGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="ID" prop="id" width="80"/>
          <el-table-column label="日期" prop="reportDate" width="110" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="工厂" prop="factory.shortName"/>
          <el-table-column label="订单编号" prop="salesOrder.no" width="120" v-slot="{row}">
            <sales-order-detail-link :no="row.salesOrder.no"/>
          </el-table-column>
          <el-table-column label="客户订单号" width="150" v-slot="{row}">
            {{ row.salesOrder?.customerOrderNo || '-' }}{{ row.salesOrder?.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '' }}
          </el-table-column>
          <el-table-column label="客户" prop="customer.shortName" />
          <el-table-column label="款号" prop="styleNo" width="100"/>
          <el-table-column label="下单数量" prop="salesOrder.totalQuantity" width="100" align="right" v-slot="{row}">
            <span class="font-semibold text-gray-700">{{ row.salesOrder?.totalQuantity || 0 }}</span>
          </el-table-column>
          <el-table-column label="订单交期" prop="salesOrder.deliveryDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="生产数量" prop="quantity" width="100" align="right" v-slot="{row}">
            <span class="font-semibold text-blue-600">{{ row.quantity || 0 }}</span>
          </el-table-column>
          <el-table-column label="B品数量" prop="defectiveQuantity" width="100" align="right" v-slot="{row}">
            <span class="font-semibold text-red-600">{{ row.defectiveQuantity || 0 }}</span>
          </el-table-column>
          <el-table-column label="备注" prop="remark" min-width="150" show-overflow-tooltip>
            <template #default="{row}">
              <span class="text-gray-600">{{ row.remark || '-' }}</span>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script setup lang="ts">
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
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import {SystemFormats} from "@/application/common/const.ts";
import AppIcon from "@/framework/component/AppIcon.vue";
import SalesOrderDetailLink from "@/application/view/component/sales-order/SalesOrderDetailLink.vue";
import FactoryDetailLink from "@/application/view/component/factory/FactoryDetailLink.vue";
import AppDateRange from "@/framework/component/AppDateRange.vue";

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
