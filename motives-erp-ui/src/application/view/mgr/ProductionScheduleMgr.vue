<template>
  <app-page>
    <app-grid-view :grid="scheduleGrid" @query="querySchedule" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="加工厂">
          <factory-select v-model="scheduleGridParams.query.factoryId" clearable placeholder="全部"/>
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
          <el-table-column label="订单编号" prop="bulkOrder.no" width="120" v-slot="{row}">
            <bulk-order-detail-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
          </el-table-column>
          <el-table-column label="客户订单号" width="150" v-slot="{row}">
            {{ row.bulkOrder?.customerOrderNo }}{{ row.bulkOrder?.customerOrderItemNo ? '-' + row.bulkOrder.customerOrderItemNo : '' }}
          </el-table-column>
          <el-table-column label="款号" prop="bulkOrder.styleNo" width="100"/>
          <el-table-column label="合同状态" prop="contractStatus" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ProductionScheduleContractStatus)" />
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
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button type="primary" :icon="FileText" @click="handleTrack(row)">跟踪</el-button>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window width="1400px" height="900px" :editor="trackingEditor" title="生产跟踪">
    <production-schedule-tracking v-if="trackingEditor.data?.id" :schedule-id="trackingEditor.data.id"/>
  </app-editor-window>
</template>

<script setup lang="ts">
import {Calendar, FileText, Search, Undo} from "@icon-park/vue-next";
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
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppIcon from "@/framework/component/AppIcon.vue";
import BulkOrderDetailLink from "@/application/view/component/bulk/BulkOrderDetailLink.vue";
import ProductionContractDetailLink from "@/application/view/component/production/ProductionContractDetailLink.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import ProductionScheduleTracking from "@/application/view/component/production/ProductionScheduleTracking.vue";

const scheduleGrid = useDataGrid<ProductionScheduleDto>();
const trackingEditor = useDataEditor<ProductionScheduleDto>();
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

const handleTrack = (row: ProductionScheduleDto) => {
  trackingEditor.edit(row);
};

querySchedule()
</script>
