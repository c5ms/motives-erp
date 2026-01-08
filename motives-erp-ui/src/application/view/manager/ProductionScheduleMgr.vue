<template>
  <app-page>
    <app-grid-view :grid="scheduleGrid" pagination query-form-label-width="5em" show-query-form @query="querySchedule">

      <template #form>
        <app-grid-params-field label="加工厂">
          <factory-select v-model="scheduleGridParams.query.factoryId" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <app-icon :icon="Calendar"/>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="querySchedule()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="querySchedule(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="scheduleGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="ID" prop="id" width="50"/>
          <el-table-column label="加工厂" prop="factory.shortName" width="120"/>
          <el-table-column v-slot="{row}" label="订单编号" prop="bulkOrder.no" width="120">
            <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="客户订单号" width="150">
            {{ row.bulkOrder?.customerOrderNo }}{{ row.bulkOrder?.customerOrderItemNo ? '-' + row.bulkOrder.customerOrderItemNo : '' }}
          </el-table-column>
          <el-table-column label="款号" prop="bulkOrder.styleNo" width="100"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.ProductionScheduleContractStatus)" align="center" label="合同状态" prop="contractStatus" width="100"/>
          <el-table-column v-slot="{row}" label="合同编号" prop="contractNo" width="140">
            <production-contract-link v-if="row.contractId" :contract-id="row.contractId" :contract-no="row.contractNo">
              {{ row.contractNo || '-' }}
            </production-contract-link>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="工厂交期" prop="deliveryDate" width="100"/>
          <el-table-column align="right" label="加工费单价" prop="unitPrice" width="120" v-slot="{row}">
            <span v-if="row.unitPrice != null && row.currency">{{ utils.formatter.money(row.unitPrice, {currency: row.currency}) }}</span>
            <span v-else-if="row.unitPrice != null">{{ utils.formatter.number(row.unitPrice, {digits: 2}) }}</span>
            <span v-else>-</span>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="加工数量" prop="quantity" width="100"/>
          <el-table-column align="right" label="加工费合计" prop="totalAmount" width="120" v-slot="{row}">
            <span v-if="row.totalAmount != null && row.currency">{{ utils.formatter.money(row.totalAmount, {currency: row.currency}) }}</span>
            <span v-else-if="row.totalAmount != null">{{ utils.formatter.number(row.totalAmount, {digits: 2}) }}</span>
            <span v-else>-</span>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.dict(BizDictionary.Currency)" align="left" label="结算币种" prop="currency" width="80"/>
          <el-table-column v-slot="{row}" label="生产进度" min-width="280">
            <div class="flex justify-center items-center">
              <progress-line :total="row.quantity || 0" :value="row.produced || 0" warning-if-overflow/>
            </div>
          </el-table-column>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button type="primary" :icon="FileText" @click="handleTrack(row)">跟踪</el-button>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window width="1400px" height="900px" :editor="trackingEditor" title="生产跟踪">
    <production-schedule-tracking v-if="trackingEditor.data?.id" :schedule-id="trackingEditor.data.id" @changed="handleTrackingChanged"/>
  </app-editor-window>
</template>

<script lang="ts" setup>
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
import FactorySelect from "@/application/view/support/select/FactorySelect.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppIcon from "@/framework/component/AppIcon.vue";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import ProductionContractLink from "@/application/view/support/link/ProductionContractLink.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import ProductionScheduleTracking from "@/application/view/domain/production/ProductionScheduleTracking.vue";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import utils from "@/framework/util/Utils.ts";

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

const handleTrackingChanged = () => {
  querySchedule();
};

querySchedule()
</script>
