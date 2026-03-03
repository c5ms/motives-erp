<template>
  <app-page>
    <app-grid-view :grid="productionPlanGrid" pagination show-query-form @query="queryProductionPlan">

      <template #form>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="productionPlanGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="productionPlanGridParams.query.styleId" clearable placeholder="请选择款式"/>
        </app-grid-param>
        <app-grid-param label="排产完成">
          <el-select v-model="scheduleCompletedFilter" clearable placeholder="全部">
            <el-option value="COMPLETED" label="是"/>
            <el-option value="PENDING" label="否"/>
          </el-select>
        </app-grid-param>
        <app-grid-param label="生产完成">
          <el-select v-model="productionPlanGridParams.query.productionStatus" clearable placeholder="全部">
            <el-option value="COMPLETED" label="是"/>
            <el-option value="PENDING" label="否"/>
          </el-select>
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="Calendar"/>
          <span>生产计划</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryProductionPlan()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryProductionPlan(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="productionPlanGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column v-slot="{row}" type="expand">
            <div class="p-4 bg-blue-100">
              <production-schedules :order="row" @changed="handleRefreshSchedule(row)"/>
            </div>
          </el-table-column>
          <el-table-column label="ID" prop="id" width="60"/>
          <el-table-column label="款名" prop="style.styleName" width="150"/>
          <el-table-column label="订单编号" prop="no" v-slot="{row}" width="130">
            <bulk-order-link v-if="row.no" :no="row.no"/>
          </el-table-column>
          <el-table-column label="客户订单号" prop="po" v-slot="{row}" width="150">
            <span>{{ row.po }}{{ row.poItem ? '-' + row.poItem : '' }}</span>
          </el-table-column>
          <el-table-column label="客户" prop="customer.shortName" width="130"/>
          <el-table-column v-slot="{row}" label="款号" prop="style.styleNo" width="100"/>
          <el-table-column label="成衣颜色" prop="color" width="100" :formatter="appGridFormatter.onEmpty('-')"/>
          <el-table-column label="订单交期" prop="deliveryDate" width="100"/>
          <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="订单件数" prop="totalOrderQuantity" width="90"/>
          <el-table-column v-slot="{row}" label="排产情况" min-width="280">
            <div class="flex justify-center items-center space-x-1">
              <app-dict-render :dictionary="SysDictionary.CompleteStatus" :value="row.scheduleStatus"/>
              <progress-line :total="row.totalOrderQuantity || 0" :value="row.scheduledQuantity || 0" warning-if-overflow/>
              <el-button v-if="row.scheduleStatus === CompleteStatus.ONGOING.name" :icon="CheckOne" type="success" @click="handleCompleteSchedule(row)">完成</el-button>
              <el-button v-if="row.scheduleStatus === CompleteStatus.COMPLETED.name" :icon="Play" type="primary" @click="handlePendingSchedule(row)">继续</el-button>
            </div>
          </el-table-column>
          <el-table-column v-slot="{row}" label="生产情况" min-width="380">
            <div class="flex justify-center items-center space-x-1">
              <app-dict-render :dictionary="SysDictionary.CompleteStatus" :value="row.productionStatus"/>
              <progress-line :total="row.totalOrderQuantity || 0" :value="row.producedQuantity || 0" warning-if-overflow/>
              <el-button v-if="row.productionStatus === CompleteStatus.ONGOING.name" :icon="CheckOne" type="success" @click="handleCompleteProduction(row)">完成</el-button>
              <el-button v-if="row.productionStatus === CompleteStatus.COMPLETED.name" :icon="Play" type="primary" @click="handlePendingProduction(row)">继续</el-button>
            </div>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import {computed} from "vue";
import {Calendar, CheckOne, Play, Search, Undo} from "@icon-park/vue-next";
import Notifier from "@/framework/util/Notifier.ts";
import AppPage from "@/framework/layout/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import bulkOrderApi from "@/application/api/bulkOrderApi.ts";
import type {BulkOrderDto} from "@/application/model/dto/BulkOrderDto";
import type {BulkOrderQuery} from "@/application/model/query/BulkOrderQuery";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import ProductionSchedules from "@/application/view/domain/production/ProductionSchedules.vue";
import AppTag from "@/framework/component/AppTag.vue";
import AppIcon from "@/framework/component/AppIcon.vue";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import CompleteStatus from "@/application/model/dict/CompleteStatus.ts";

const productionPlanGrid = useDataGrid<BulkOrderDto>();
const productionPlanGridParams = useDataGridParams<BulkOrderQuery>({});
const scheduleCompletedFilter = computed({
  get: () => productionPlanGridParams.query.scheduleStatus ?? undefined,
  set: (v: string | undefined) => { productionPlanGridParams.query.scheduleStatus = v; }
});

const queryProductionPlan = async (reset: boolean = false) => {
  try {
    reset && productionPlanGridParams.reset();
    productionPlanGrid.startLoading();
    const result = await bulkOrderApi.queryForProduction(productionPlanGridParams.query, productionPlanGrid.pagination);
    productionPlanGrid.updatePage(result);
  } finally {
    productionPlanGrid.finishLoading();
  }
};

const handleRefreshSchedule = async (row: BulkOrderDto) => {
  try {
    productionPlanGrid.startLoading();
    const updated = await bulkOrderApi.getById(row.id!);
    if (updated) Object.assign(row, updated);
  } finally {
    productionPlanGrid.finishLoading();
  }
};

const handleCompleteSchedule = async (row: BulkOrderDto) => {
  try {
    await Notifier.messageConfirm('确认完成排产吗？完成后将标记该订单的排产状态为已完成。');
    productionPlanGrid.startLoading();
    const updated = await bulkOrderApi.completeSchedule(row.id!);
    if (updated) Object.assign(row, updated);
    await queryProductionPlan();
    Notifier.messageSuccess('排产已完成');
  } finally {
    productionPlanGrid.finishLoading();
  }
};

const handlePendingSchedule = async (row: BulkOrderDto) => {
  try {
    await Notifier.messageConfirm('确认继续排产吗？继续后将允许修改该订单的排产记录。');
    productionPlanGrid.startLoading();
    const updated = await bulkOrderApi.pendingSchedule(row.id!);
    if (updated) Object.assign(row, updated);
    await queryProductionPlan();
    Notifier.messageSuccess('已继续排产');
  } finally {
    productionPlanGrid.finishLoading();
  }
};

const handleCompleteProduction = async (row: BulkOrderDto) => {
  try {
    await Notifier.messageConfirm('确认完成生产吗？完成后将标记该订单的生产状态为已完成。');
    productionPlanGrid.startLoading();
    const updated = await bulkOrderApi.completeProduction(row.id!);
    if (updated) Object.assign(row, updated);
    await queryProductionPlan();
    Notifier.messageSuccess('生产已完成');
  } finally {
    productionPlanGrid.finishLoading();
  }
};

const handlePendingProduction = async (row: BulkOrderDto) => {
  try {
    await Notifier.messageConfirm('确认继续生产吗？继续后将允许修改该订单的生产记录。');
    productionPlanGrid.startLoading();
    const updated = await bulkOrderApi.pendingProduction(row.id!);
    if (updated) Object.assign(row, updated);
    await queryProductionPlan();
    Notifier.messageSuccess('已继续生产');
  } finally {
    productionPlanGrid.finishLoading();
  }
};

queryProductionPlan();
</script>
