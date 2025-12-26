<template>
  <app-page>
    <app-grid-view :grid="scheduleGrid" @query="querySchedule" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="加工厂">
          <factory-select v-model="scheduleGridParams.query.factoryId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="合同状态">
          <el-select v-model="scheduleGridParams.query.contracted" clearable placeholder="全部" style="width: 100%">
            <el-option label="已签合同" :value="true"/>
            <el-option label="未签合同" :value="false"/>
          </el-select>
        </app-grid-params-field>
      </template>

      <template #title>
        <app-icon :icon="Calendar"/>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="querySchedule()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="querySchedule(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="scheduleGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="ID" prop="id" width="80" />
          <el-table-column label="加工厂" prop="factory.shortName" width="120"/>
          <el-table-column label="订单编号" prop="salesOrder.no" width="120" v-slot="{row}">
            <sales-order-detail-link v-if="row.salesOrder?.no" :no="row.salesOrder.no"/>
          </el-table-column>
          <el-table-column label="客户订单号" width="150" v-slot="{row}">
            {{ row.salesOrder?.customerOrderNo }}{{ row.salesOrder?.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '' }}
          </el-table-column>
          <el-table-column label="款号" prop="salesOrder.styleNo" width="100"/>
          <el-table-column label="合同状态" width="100" align="center" v-slot="{row}">
            <app-tag type="success" v-if="row.contracted">已签合同</app-tag>
            <app-tag type="warning" v-else>未签合同</app-tag>
          </el-table-column>
          <el-table-column label="合同编号" prop="contractNo" width="140" v-slot="{row}">
            <production-contract-detail-link v-if="row.contractId" :contract-id="row.contractId" :contract-no="row.contractNo">
              {{ row.contractNo || '-' }}
            </production-contract-detail-link>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="工厂交期" prop="deliveryDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="主面料到场日" prop="fabricArrivalDate" width="120" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="加工费单价" prop="unitPrice" width="120" align="right" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="加工数量" prop="quantity" width="100" align="right"/>
          <el-table-column label="加工费合计" prop="totalAmount" width="120" align="right" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="结算币种" prop="currency" width="80" align="left" :formatter="appGridFormatter.dict(BizDictionary.Currency)"/>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script setup lang="ts">
import {Calendar, Search, Undo} from "@icon-park/vue-next";
import productionScheduleApi from '@/application/api/productionScheduleApi.ts';
import type ProductionScheduleDto from '@/application/model/dto/ProductionScheduleDto.ts';
import type {ProductionScheduleQuery} from '@/application/model/query/ProductionScheduleQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import FactorySelect from "@/application/view/component/select/FactorySelect.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";
import AppIcon from "@/framework/component/AppIcon.vue";
import SalesOrderDetailLink from "@/application/view/component/sales-order/SalesOrderDetailLink.vue";
import ProductionContractDetailLink from "@/application/view/component/production-contract/ProductionContractDetailLink.vue";

const scheduleGrid = useDataGrid<ProductionScheduleDto>();
const scheduleGridParams = useDataGridParams<ProductionScheduleQuery>({})

const querySchedule = async (reset: boolean = false) => {
  try {
    reset && scheduleGridParams.reset();
    scheduleGrid.startLoading();
    const result = await productionScheduleApi.query(scheduleGridParams.query, scheduleGrid.pagination);
    scheduleGrid.updatePage(result)
  } finally {
    scheduleGrid.finishLoading();
  }
};

querySchedule()
</script>
