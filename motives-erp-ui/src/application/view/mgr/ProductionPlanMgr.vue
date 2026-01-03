<template>
  <app-page>
    <app-grid-view :grid="productionPlanGrid" pagination query-form-label-width="4em" show-query-form @query="queryProductionPlan">

      <template #form>
        <app-grid-params-field label="客户">
          <customer-select v-model="productionPlanGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model.trim="productionPlanGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="排产完成">
          <el-select v-model="productionPlanGridParams.query.scheduleCompleted" clearable placeholder="全部">
            <el-option :value="true" label="是"/>
            <el-option :value="false" label="否"/>
          </el-select>
        </app-grid-params-field>
        <app-grid-params-field label="生产完成">
          <el-select v-model="productionPlanGridParams.query.productionCompleted" clearable placeholder="全部">
            <el-option :value="true" label="是"/>
            <el-option :value="false" label="否"/>
          </el-select>
        </app-grid-params-field>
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
            <div class="p-4  bg-blue-100">
              <el-tabs type="border-card">
                <el-tab-pane label="排产">
                  <production-schedules :plan="row" @changed="handleRefreshSchedule(row)"/>
                </el-tab-pane>
                <el-tab-pane label="日报">
                  <production-reports :plan="row" @changed="handleRefreshSchedule(row)"/>
                </el-tab-pane>
              </el-tabs>
            </div>
          </el-table-column>
          <el-table-column label="ID" prop="id" width="60"/>
          <el-table-column v-slot="{row}" label="订单编号" prop="bulkOrder.no" width="120">
            <bulk-order-detail-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="客户订单号" prop="bulkOrder.customerOrderNo" width="150">
            <span>{{ row.bulkOrder?.customerOrderNo }}{{ row.bulkOrder?.customerOrderItemNo ? '-' + row.bulkOrder.customerOrderItemNo : '' }}</span>
          </el-table-column>
          <el-table-column label="客户" prop="customer.shortName" width="120"/>
          <el-table-column v-slot="{row}" label="款号" prop="styleNo" width="100"/>
          <el-table-column label="订单交期" prop="bulkOrder.deliveryDate" width="100"/>
          <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="订单件数" prop="bulkOrder.totalQuantity" width="90"/>
          <el-table-column v-slot="{row}" align="right" label="预计成本" prop="totalAmount" width="100">
            <span>{{ formatMoney(row.totalAmount) }}</span>
          </el-table-column>
          <el-table-column v-slot="{row}" label="排产进度" min-width="280">
            <div class="flex justify-center items-center space-x-1">
              <app-tag v-if="row.scheduleCompleted" type="success">已完成</app-tag>
              <app-tag v-if="!row.scheduleCompleted" type="primary">未完成</app-tag>
              <progress-line :total="row.demand || 0" :value="row.scheduled || 0" warning-if-overflow/>
              <el-button v-if="!row.scheduleCompleted" :icon="CheckOne" type="success" @click="handleCompleteSchedule(row)">完成</el-button>
              <el-button v-if="row.scheduleCompleted" :icon="Play" type="primary" @click="handlePendingSchedule(row)">继续</el-button>
              <!--              <el-button type="primary" :icon="Schedule"  @click="handleOpenSchedules(row)">排产</el-button>-->
            </div>
          </el-table-column>
          <el-table-column v-slot="{row}" label="生产进度" min-width="380">
            <div class="flex justify-center items-center space-x-1">
              <app-tag v-if="row.productionCompleted" type="success">已完成</app-tag>
              <app-tag v-if="!row.productionCompleted" type="primary">未完成</app-tag>
              <progress-line :total="row.demand || 0" :value="row.produced || 0" warning-if-overflow/>
              <el-button v-if="!row.productionCompleted" :icon="CheckOne" type="success" @click="handleCompleteProduction(row)">完成</el-button>
              <el-button v-if="row.productionCompleted" :icon="Play" type="primary" @click="handlePendingProduction(row)">继续</el-button>
              <!--              <el-button type="primary" :icon="List"  @click="handleOpenReports(row)" >日报</el-button>-->
            </div>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    <!--    <app-window v-model="reportsWindow.isVisible" width="1400px" height="90%" :title="`生产日报 - ${reportsWindow.data.bulkOrder?.no }`" :icon="List" @close="reportsWindow.close()">-->
    <!--      <production-reports :plan="reportsWindow.data!" @changed="handleRefreshRepoerts(reportsWindow.data)"/>-->
    <!--    </app-window>-->
    <!--    <app-window v-model="schedulesWindow.isVisible" width="1400px" height="90%" :title="`排产管理 - ${schedulesWindow.data.bulkOrder?.no }`" :icon="Schedule" @close="schedulesWindow.close()">-->
    <!--      <production-schedules :plan="schedulesWindow.data!" @changed="handleRefreshSchedule(schedulesWindow.data)"/>-->
    <!--    </app-window>-->

  </app-page>
</template>

<script lang="ts" setup>
import {Calendar, CheckOne, Play, Search, Undo} from "@icon-park/vue-next";
import Notifier from "@/framework/util/Notifier.ts";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import CustomerSelect from "@/application/view/component/support/CustomerSelect.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import productionPlanApi from "@/application/api/productionPlanApi.ts";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto";
import type ProductionPlanQuery from "@/application/model/query/ProductionPlanQuery";
import ProgressLine from "@/application/view/component/common/ProgressLine.vue";
import ProductionSchedules from "@/application/view/component/production/ProductionSchedules.vue";
import ProductionReports from "@/application/view/component/production/ProductionReports.vue";
import AppTag from "@/framework/component/AppTag.vue";
import utils from "@/framework/util/Utils.ts";
import AppIcon from "@/framework/component/AppIcon.vue";
import BulkOrderDetailLink from "@/application/view/component/bulk/BulkOrderDetailLink.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";

const productionPlanGrid = useDataGrid<ProductionPlanDto>();
const productionPlanGridParams = useDataGridParams<ProductionPlanQuery>({});
const reportsWindow = useDataEditor<ProductionPlanDto>();
const schedulesWindow = useDataEditor<ProductionPlanDto>();

const formatMoney = (amount: number, currency?: string) => {
  return utils.formatter.money(amount, {currency: currency || 'CNY'});
};

const queryProductionPlan = async (reset: boolean = false) => {
  try {
    reset && productionPlanGridParams.reset();
    productionPlanGrid.startLoading();
    const result = await productionPlanApi.query(productionPlanGridParams.query, productionPlanGrid.pagination);
    productionPlanGrid.updatePage(result);
  } finally {
    productionPlanGrid.finishLoading();
  }
};

const handleRefreshRepoerts = async (row: ProductionPlanDto) => {
  try {
    productionPlanGrid.startLoading();
    const updated = await productionPlanApi.getById(row.id!);
    Object.assign(row, updated);
    reportsWindow.merge(updated);
  } finally {
    productionPlanGrid.finishLoading();
  }
};

const handleRefreshSchedule = async (row: ProductionPlanDto) => {
  try {
    productionPlanGrid.startLoading();
    const updated = await productionPlanApi.getById(row.id!);
    Object.assign(row, updated);
    schedulesWindow.merge(updated);
  } finally {
    productionPlanGrid.finishLoading();
  }
};

const handleOpenReports = (row: ProductionPlanDto) => {
  reportsWindow.edit(row);
};

const handleOpenSchedules = (row: ProductionPlanDto) => {
  schedulesWindow.edit(row);
};

const handleCompleteSchedule = async (row: ProductionPlanDto) => {
  try {
    await Notifier.messageConfirm('确认完成排产吗？完成后将标记该生产计划的排产状态为已完成。');
    productionPlanGrid.startLoading();
    const updated = await productionPlanApi.completeSchedule(row.id!);
    Object.assign(row, updated);
    await queryProductionPlan();
    Notifier.messageSuccess('排产已完成');
  } finally {
    productionPlanGrid.finishLoading();
  }
};

const handlePendingSchedule = async (row: ProductionPlanDto) => {
  try {
    await Notifier.messageConfirm('确认继续排产吗？继续后将允许修改该生产计划的排产记录。');
    productionPlanGrid.startLoading();
    const updated = await productionPlanApi.pendingSchedule(row.id!);
    Object.assign(row, updated);
    await queryProductionPlan();
    Notifier.messageSuccess('已继续排产');
  } finally {
    productionPlanGrid.finishLoading();
  }
};

const handleCompleteProduction = async (row: ProductionPlanDto) => {
  try {
    await Notifier.messageConfirm('确认完成生产吗？完成后将标记该生产计划的生产状态为已完成。');
    productionPlanGrid.startLoading();
    const updated = await productionPlanApi.completeProduction(row.id!);
    Object.assign(row, updated);
    await queryProductionPlan();
    Notifier.messageSuccess('生产已完成');
  } finally {
    productionPlanGrid.finishLoading();
  }
};

const handlePendingProduction = async (row: ProductionPlanDto) => {
  try {
    await Notifier.messageConfirm('确认继续生产吗？继续后将允许修改该生产计划的生产记录。');
    productionPlanGrid.startLoading();
    const updated = await productionPlanApi.pendingProduction(row.id!);
    Object.assign(row, updated);
    await queryProductionPlan();
    Notifier.messageSuccess('已继续生产');
  } finally {
    productionPlanGrid.finishLoading();
  }
};

queryProductionPlan();
</script>
