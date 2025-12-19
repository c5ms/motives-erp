<template>
  <app-page>
    <app-grid-view :grid="productionPlanGrid" @query="queryProductionPlan" query-form-label-width="5em" pagination show-query-form >

      <template #form>
        <app-grid-params-field label="客户">
          <customer-select v-model="productionPlanGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model.trim="productionPlanGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="排产完成">
          <el-select v-model="productionPlanGridParams.query.scheduleCompleted" clearable placeholder="全部">
            <el-option label="是" :value="true"/>
            <el-option label="否" :value="false"/>
          </el-select>
        </app-grid-params-field>
        <app-grid-params-field label="生产完成">
          <el-select v-model="productionPlanGridParams.query.productionCompleted" clearable placeholder="全部">
            <el-option label="是" :value="true"/>
            <el-option label="否" :value="false"/>
          </el-select>
        </app-grid-params-field>
      </template>

      <template #title>
        <app-icon :icon="Calendar"/>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryProductionPlan()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryProductionPlan(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="productionPlanGrid.rows" highlight-current-row show-overflow-tooltip cell-class-name="">
          <el-table-column type="expand" width="50" v-slot="{row}">
           <div class="p-4 ">
             <production-schedules :plan="row" @refresh="handleRefreshSchedule(row)"/>
           </div>
          </el-table-column>
          <el-table-column label="ID" prop="id" width="60"/>
          <el-table-column label="订单编号" prop="salesOrder.no" width="120" v-slot="{row}">
            <sales-order-detail-dialog v-if="row.salesOrder?.no" :no="row.salesOrder.no"/>
          </el-table-column>
          <el-table-column label="客户订单号" prop="salesOrder.customerOrderNo" width="150" v-slot="{row}">
            <span>{{ row.salesOrder?.customerOrderNo || '-' }}{{ row.salesOrder?.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '' }}</span>
          </el-table-column>
          <el-table-column label="客户" prop="customer.name" width="120" v-slot="{row}">
            <span>{{ row.customer?.name || '-' }}</span>
          </el-table-column>
          <el-table-column label="款号" prop="styleNo" width="100" v-slot="{row}">
            <span>{{ row.styleNo || '-' }}</span>
          </el-table-column>
          <el-table-column label="订单件数" prop="salesOrder.totalQuantity" width="90" align="right" v-slot="{row}">
            <span>{{ row.salesOrder?.totalQuantity || 0 }}</span>
          </el-table-column>
          <el-table-column label="订单交期" prop="salesOrder.deliveryDate" width="100" v-slot="{row}">
            <span>{{ row.salesOrder?.deliveryDate || '-' }}</span>
          </el-table-column>
          <el-table-column label="预计成本" prop="totalAmount" width="120" align="right" v-slot="{row}">
            <span v-if="row.totalAmount">{{ formatMoney(row.totalAmount, row.schedules?.[0]?.currency) }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="排产进度" v-slot="{row}">
            <div class="flex justify-center items-center space-x-1">
              <app-tag v-if="row.scheduleCompleted" type="success">已完成</app-tag>
              <app-tag v-if="!row.scheduleCompleted" type="primary">未完成</app-tag>
              <progress-line :value="row.scheduled || 0" :total="row.demand || 0"/>
              <el-button type="primary" :icon="Check" @click="handleCompleteSchedule(row)" v-if="!row.scheduleCompleted" :disabled="row.scheduleCompleted">完成</el-button>
              <el-button type="warning" :icon="Undo" @click="handleUncompleteSchedule(row)" v-if="row.scheduleCompleted" :disabled="!row.scheduleCompleted">重排</el-button>
            </div>
          </el-table-column>
          <el-table-column label="生产进度" v-slot="{row}">
            <div class="flex justify-center items-center space-x-1">
              <app-tag v-if="row.productionCompleted" type="success">已完成</app-tag>
              <app-tag v-if="!row.productionCompleted" type="primary">未完成</app-tag>
              <progress-line :value="row.produced || 0" :total="row.demand || 0"/>
              <el-button type="primary" :icon="Check" @click="handleCompleteProduction(row)" v-if="!row.productionCompleted" :disabled="row.productionCompleted">完成</el-button>
              <el-button type="warning" :icon="Undo" @click="handleUncompleteProduction(row)" v-if="row.productionCompleted" :disabled="!row.productionCompleted">继续</el-button>
            </div>
          </el-table-column>

        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script setup lang="ts">
import {Calendar, Check, Schedule, Search, Undo} from "@icon-park/vue-next";
import Notifier from "@/framework/util/Notifier.ts";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import productionPlanApi from "@/application/api/productionPlanApi.ts";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto";
import type ProductionPlanQuery from "@/application/model/query/ProductionPlanQuery";
import ProgressLine from "@/application/view/component/common/ProgressLine.vue";
import ProductionSchedules from "@/application/view/component/production-plan/ProductionSchedules.vue";
import AppTag from "@/framework/component/AppTag.vue";
import utils from "@/framework/util/Utils.ts";
import AppIcon from "@/framework/component/AppIcon.vue";
import SalesOrderDetailDialog from "@/application/view/component/order/SalesOrderDetailDialog.vue";

const productionPlanGrid = useDataGrid<ProductionPlanDto>();

const formatMoney = (amount: number, currency?: string) => {
  return utils.formatter.money(amount, {currency: currency || 'CNY'});
};
const productionPlanGridParams = useDataGridParams<ProductionPlanQuery>({});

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

const handleRefreshSchedule = async (row: ProductionPlanDto) => {
  try {
    const updated = await productionPlanApi.getById(row.id!);
    Object.assign(row, updated);
  } catch (e) {
    console.error('刷新生产计划失败:', e);
    await queryProductionPlan();
  }
};

const handleCompleteSchedule = async (row: ProductionPlanDto) => {
  await Notifier.messageConfirm('确认完成排产吗？完成后将标记该生产计划的排产状态为已完成。');
  const updated = await productionPlanApi.completeSchedule(row.id!);
  Object.assign(row, updated);
  Notifier.messageSuccess('排产已完成');

};

const handleUncompleteSchedule = async (row: ProductionPlanDto) => {
  await Notifier.messageConfirm('确认重排吗？重排后将允许修改该生产计划的排产记录。');
  const updated = await productionPlanApi.pendingSchedule(row.id!);
  Object.assign(row, updated);
  Notifier.messageSuccess('已重排');
};

const handleCompleteProduction = async (row: ProductionPlanDto) => {
  await Notifier.messageConfirm('确认完成生产吗？完成后将标记该生产计划的生产状态为已完成。');
  const updated = await productionPlanApi.completeProduction(row.id!);
  Object.assign(row, updated);
  Notifier.messageSuccess('生产已完成');
};

const handleUncompleteProduction = async (row: ProductionPlanDto) => {
  await Notifier.messageConfirm('确认继续生产吗？继续后将允许修改该生产计划的生产记录。');
  const updated = await productionPlanApi.pendingProduction(row.id!);
  Object.assign(row, updated);
  Notifier.messageSuccess('已继续');
};

queryProductionPlan();
</script>
