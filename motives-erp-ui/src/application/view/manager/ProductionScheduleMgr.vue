<template>
  <app-page>
    <app-grid-view :grid="scheduleGrid" pagination query-form-label-width="5em" show-query-form @query="querySchedule">

      <template #form>
        <app-grid-params-field label="加工厂">
          <factory-select-v2 v-model="scheduleGridParams.query.factoryId" clearable placeholder="全部"/>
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
          <el-table-column label="订单编号" prop="bulkOrder.no" v-slot="{row}" width="120">
            <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
          </el-table-column>
          <el-table-column label="客户订单号" v-slot="{row}" width="150">
            {{ row.bulkOrder?.customerOrderNo }}{{ row.bulkOrder?.customerOrderItemNo ? '-' + row.bulkOrder.customerOrderItemNo : '' }}
          </el-table-column>
          <el-table-column label="款号" prop="bulkOrder.styleNo" width="100"/>
          <el-table-column label="合同状态" prop="contractStatus" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.ProductionScheduleContractStatus)"/>
          <el-table-column label="合同编号" prop="contractNo" v-slot="{row}" width="140">
            <production-contract-link v-if="row.contractId" :contract-id="row.contractId" :contract-no="row.contractNo">
              {{ row.contractNo || '-' }}
            </production-contract-link>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="工厂交期" prop="deliveryDate" align="center" width="100" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="加工数量" prop="quantity" align="right" width="100" :formatter="appGridFormatter.number(0)"/>
          <el-table-column label="核料状态" prop="materialRemainderStatus" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.ProductionScheduleMaterialRemainderStatus)"/>
          <el-table-column label="生产进度" v-slot="{row}" min-width="180">
            <div class="flex justify-center items-center space-x-1">
              <app-tag v-if="row.isCompleted" type="success">已完成</app-tag>
              <app-tag v-if="!row.isCompleted" type="primary">未完成</app-tag>
              <progress-line :total="row.quantity || 0" :value="row.produced || 0" warning-if-overflow/>
              <el-button v-if="!row.isCompleted && canOperateProgress(row)" :icon="CheckOne" type="success" @click="handleCompleteProduction(row)">完成</el-button>
              <el-button v-if="row.isCompleted && canOperateProgress(row)" :icon="Play" type="primary" @click="handlePendingProduction(row)">继续</el-button>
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
import {Calendar, CheckOne, FileText, Play, Search, Undo} from "@icon-park/vue-next";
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
import AppIcon from "@/framework/component/AppIcon.vue";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import ProductionContractLink from "@/application/view/support/link/ProductionContractLink.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import ProductionScheduleTracking from "@/application/view/domain/production/ProductionScheduleTracking.vue";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import Notifier from "@/framework/util/Notifier.ts";
import AppTag from "@/framework/component/AppTag.vue";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";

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

const canOperateProgress = (row: ProductionScheduleDto) => {
  return row?.materialRemainderStatus === 'PENDING'
}

const handleCompleteProduction = async (row: ProductionScheduleDto) => {
  if (!canOperateProgress(row)) {
    Notifier.messageWarning('排产已进入核料流程，不允许操作生产进度')
    return
  }
  try {
    await Notifier.messageConfirm('确认完成生产吗？完成后将标记该排产记录的生产状态为已完成。');
    scheduleGrid.startLoading();
    const updated = await productionScheduleApi.completeProduction(row.id!);
    Object.assign(row, updated);
    await querySchedule();
    Notifier.messageSuccess('生产已完成');
  } finally {
    scheduleGrid.finishLoading();
  }
};

const handlePendingProduction = async (row: ProductionScheduleDto) => {
  if (!canOperateProgress(row)) {
    Notifier.messageWarning('排产已进入核料流程，不允许操作生产进度')
    return
  }
  try {
    await Notifier.messageConfirm('确认继续生产吗？继续后将允许修改该排产记录的生产状态。');
    scheduleGrid.startLoading();
    const updated = await productionScheduleApi.pendingProduction(row.id!);
    Object.assign(row, updated);
    await querySchedule();
    Notifier.messageSuccess('已继续生产');
  } finally {
    scheduleGrid.finishLoading();
  }
};

querySchedule()
</script>
