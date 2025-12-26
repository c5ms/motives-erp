<template>
  <app-page>
    <app-grid-view :grid="deliveryPlanGrid" @query="queryDeliveryPlan" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="客户">
          <customer-select v-model="deliveryPlanGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model.trim="deliveryPlanGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="类型">
          <app-dict-select v-model="deliveryPlanGridParams.query.type" :dictionary="SysDictionary.DeliveryPlanType" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="deliveryPlanGridParams.query.status" :dictionary="SysDictionary.DeliveryPlanStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button type="warning" :icon="Schedule" @click="handleRandomDeliverySchedule" :disabled="!selectedPlanId">随机出运</el-button>
        <el-button type="success" :icon="Check" @click="handleCompleteDelivery" :disabled="!selectedPlanId">出运完成</el-button>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryDeliveryPlan()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryDeliveryPlan(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="deliveryPlanGrid.rows" highlight-current-row show-overflow-tooltip @current-change="handleRowChange">
          <el-table-column label="ID" prop="id" width="80" align="right"/>
          <el-table-column label="订单编号" prop="salesOrder.no" width="120" v-slot="{row}">
            <sales-order-detail-link v-if="row.salesOrder?.no" :no="row.salesOrder.no"/>
          </el-table-column>
          <el-table-column label="客户订单号" prop="salesOrder.customerOrderNo" width="120" v-slot="{row}">
            <span>{{ row.salesOrder?.customerOrderNo }}{{ row.salesOrder?.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '' }}</span>
          </el-table-column>
          <el-table-column label="订单数量" prop="salesOrder.totalQuantity" width="90" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="客户" prop="customer.shortName" width="120"/>
          <el-table-column label="款号" prop="styleNo" width="100"/>
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.DeliveryPlanStatus)"/>
          <el-table-column label="待出运" prop="deliveryPending" width="90" align="right" :formatter="appGridFormatter.number()"/>
          <el-table-column label="已出运" prop="deliveryActual" width="90" align="right" :formatter="appGridFormatter.number()"/>
          <el-table-column label="出运进度" width="200" v-slot="{row}">
            <progress-line :value="row.deliveryActual || 0" :total="(row.deliveryPending || 0) + (row.deliveryActual || 0)"/>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script setup lang="ts">
import {ref} from "vue";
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
import deliveryPlanApi from "@/application/api/deliveryPlanApi.ts";
import type DeliveryPlanDto from "@/application/model/dto/DeliveryPlanDto";
import type DeliveryPlanQuery from "@/application/model/query/DeliveryPlanQuery";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import http from "@/application/common/http.ts";
import ProgressLine from "@/application/view/component/common/ProgressLine.vue";
import SalesOrderDetailLink from "@/application/view/component/sales-order/SalesOrderDetailLink.vue";

const deliveryPlanGrid = useDataGrid<DeliveryPlanDto>();
const deliveryPlanGridParams = useDataGridParams<DeliveryPlanQuery>({});
const selectedPlanId = ref<number | undefined>();

const queryDeliveryPlan = async (reset: boolean = false) => {
  try {
    reset && deliveryPlanGridParams.reset();
    deliveryPlanGrid.startLoading();
    const result = await deliveryPlanApi.query(deliveryPlanGridParams.query, deliveryPlanGrid.pagination);
    deliveryPlanGrid.updatePage(result);
  } finally {
    deliveryPlanGrid.finishLoading();
  }
};

const handleRowChange = (row: DeliveryPlanDto | null) => {
  selectedPlanId.value = row?.id;
};

const handleRandomDeliverySchedule = async () => {
  if (!selectedPlanId.value) {
    return;
  }
  await Notifier.messageConfirm("确定要随机出运吗？");
  try {
    const result = await http.get<string>(`devTest.randomDeliverySchedule?planId=${selectedPlanId.value}`);
    Notifier.messageSuccess(result);
    await queryDeliveryPlan();
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

const handleCompleteDelivery = async () => {
  if (!selectedPlanId.value) {
    return;
  }
  await Notifier.messageConfirm("确定要完成出运吗？");
  try {
    await deliveryPlanApi.completeDelivery(selectedPlanId.value);
    Notifier.messageSuccess("出运完成");
    await queryDeliveryPlan();
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

queryDeliveryPlan();
</script>
