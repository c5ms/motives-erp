<template>
  <app-page>
    <app-grid-view :grid="productionPlanGrid" @query="queryProductionPlan" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="客户">
          <customer-select v-model="productionPlanGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="类型">
          <app-dict-select v-model="productionPlanGridParams.query.type" :dictionary="SysDictionary.ProductionPlanType" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="排产状态">
          <app-dict-select v-model="productionPlanGridParams.query.scheduleStatus" :dictionary="SysDictionary.ProductionScheduleStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="生产状态">
          <app-dict-select v-model="productionPlanGridParams.query.productionStatus" :dictionary="SysDictionary.ProductionPlanStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button type="warning" :icon="Schedule" @click="handleRandomSchedule" :disabled="!selectedPlanId">随机排产</el-button>
        <el-button type="success" :icon="Schedule" @click="handleRandomReport" :disabled="!selectedPlanId">随机报工</el-button>
        <el-button type="primary" :icon="Check" @click="handleCompleteSchedule" :disabled="!selectedPlanId">排产完成</el-button>
        <el-button type="info" :icon="Check" @click="handleCompleteProduction" :disabled="!selectedPlanId">生产完成</el-button>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryProductionPlan()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryProductionPlan(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="productionPlanGrid.rows" highlight-current-row show-overflow-tooltip @current-change="handleRowChange">
          <el-table-column label="ID" prop="id" width="80" align="right"/>
          <el-table-column label="订单编号" prop="salesOrder.no" width="120"/>
          <el-table-column label="客户订单号" prop="salesOrder.customerOrderNo" width="120" v-slot="{row}">
            <span>{{ row.salesOrder?.customerOrderNo }}{{ row.salesOrder?.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '' }}</span>
          </el-table-column>
          <el-table-column label="订单数量" prop="salesOrder.totalQuantity" width="90" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="客户" prop="customer.name" width="120"/>
          <el-table-column label="款号" prop="styleNo" width="100"/>
          <el-table-column label="排产状态" prop="scheduleStatus" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ProductionScheduleStatus)"/>
          <el-table-column label="生产状态" prop="productionStatus" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ProductionPlanStatus)"/>
          <el-table-column label="排产进度" width="200" v-slot="{row}">
            <progress-line :value="row.scheduleActual || 0" :total="(row.schedulePending || 0) + (row.scheduleActual || 0)"/>
          </el-table-column>
          <el-table-column label="生产进度" width="200" v-slot="{row}">
            <progress-line :value="row.productionActual || 0" :total="(row.productionPending || 0) + (row.productionActual || 0)"/>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script setup lang="ts">
import {onMounted, ref} from "vue";
import {Check, Schedule, Search, Undo} from "@icon-park/vue-next";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import productionPlanApi from "@/application/api/productionPlanApi.ts";
import devTestApi from "@/application/api/devTestApi.ts";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto";
import type ProductionPlanQuery from "@/application/model/query/ProductionPlanQuery";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import ProgressLine from "@/application/view/component/common/ProgressLine.vue";

const productionPlanGrid = useDataGrid<ProductionPlanDto>();
const productionPlanGridParams = useDataGridParams<ProductionPlanQuery>({});
const selectedPlanId = ref<number | undefined>();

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

const handleRowChange = (row: ProductionPlanDto | null) => {
  selectedPlanId.value = row?.id;
};

const handleRandomSchedule = async () => {
  if (!selectedPlanId.value) {
    return;
  }
  await Notifier.messageConfirm("确定要随机排产吗？");
  try {
    const result = await devTestApi.randomSchedule(selectedPlanId.value);
    Notifier.messageSuccess(result);
    await queryProductionPlan();
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

const handleRandomReport = async () => {
  if (!selectedPlanId.value) {
    return;
  }
  await Notifier.messageConfirm("确定要随机报工吗？");
  try {
    const result = await devTestApi.randomReport(selectedPlanId.value);
    Notifier.messageSuccess(result);
    await queryProductionPlan();
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

const handleCompleteSchedule = async () => {
  if (!selectedPlanId.value) {
    return;
  }
  await Notifier.messageConfirm("确定要完成排产吗？");
  try {
    await productionPlanApi.completeSchedule(selectedPlanId.value);
    Notifier.messageSuccess("排产完成");
    await queryProductionPlan();
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

const handleCompleteProduction = async () => {
  if (!selectedPlanId.value) {
    return;
  }
  await Notifier.messageConfirm("确定要完成生产吗？");
  try {
    await productionPlanApi.completeProduction(selectedPlanId.value);
    Notifier.messageSuccess("生产完成");
    await queryProductionPlan();
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

onMounted(queryProductionPlan);
</script>
