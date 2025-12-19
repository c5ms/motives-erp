<template>
  <app-page>
    <app-grid-view :grid="materialPlanGrid" @query="queryMaterialPlan" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="客户">
          <customer-select v-model="materialPlanGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="类型">
          <app-dict-select v-model="materialPlanGridParams.query.type" :dictionary="SysDictionary.MaterialPlanType" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="materialPlanGridParams.query.status" :dictionary="SysDictionary.MaterialPlanStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model="materialPlanGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="物料名称">
          <el-input v-model="materialPlanGridParams.query.materialName" clearable placeholder="请输入物料名称"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button type="warning" :icon="Check" @click="handleRandomFulfill" :disabled="!selectedPlanId">随机满足物料</el-button>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryMaterialPlan()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryMaterialPlan(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="materialPlanGrid.rows" highlight-current-row show-overflow-tooltip @current-change="handleRowChange">
          <el-table-column label="ID" prop="id" width="80" align="right"/>
          <el-table-column label="订单编号" prop="salesOrder.no" width="120" v-slot="{row}">
            <sales-order-detail-dialog v-if="row.salesOrder?.no" :no="row.salesOrder.no"/>
          </el-table-column>
          <el-table-column label="客户订单号" prop="salesOrder.customerOrderNo" width="120" v-slot="{row}">
            <span>{{ row.salesOrder?.customerOrderNo }}{{ row.salesOrder?.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '' }}</span>
          </el-table-column>
          <el-table-column label="订单数量" prop="salesOrder.totalQuantity" width="90" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="客户" prop="customer.name" width="120"/>
          <el-table-column label="款号" prop="styleNo" width="100"/>
          <el-table-column label="物料" prop="material.name" width="150"/>
          <el-table-column label="单用量" prop="salesOrderMaterial.consumption" width="60" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="损耗率" prop="salesOrderMaterial.lossRate" width="60" :formatter="appGridFormatter.suffix('%')"/>
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialPlanStatus)"/>
          <el-table-column label="已采/需求" prop="acquiredQty" width="200" align="right" :formatter="appGridFormatter.number(2)" v-slot="{row}">
            <progress-line :value="row.acquiredQty || 0" :total="row.demandQty" warning-if-overflow/>
          </el-table-column>
          <el-table-column label="待采数量" prop="pendingQty" width="90" align="right" :formatter="appGridFormatter.number(2)"/>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script setup lang="ts">
import {onMounted, ref} from "vue";
import {Check, Search, Undo} from "@icon-park/vue-next";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import materialPlanApi from "@/application/api/materialPlanApi.ts";
import devTestApi from "@/application/api/devTestApi.ts";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto";
import type MaterialPlanQuery from "@/application/model/query/MaterialPlanQuery";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import ProgressLine from "@/application/view/component/common/ProgressLine.vue";
import SalesOrderDetailDialog from "@/application/view/component/order/SalesOrderDetailDialog.vue";

const materialPlanGrid = useDataGrid<MaterialPlanDto>();
const materialPlanGridParams = useDataGridParams<MaterialPlanQuery>({});
const selectedPlanId = ref<number | undefined>();

const queryMaterialPlan = async (reset: boolean = false) => {
  try {
    reset && materialPlanGridParams.reset();
    materialPlanGrid.startLoading();
    const result = await materialPlanApi.query(materialPlanGridParams.query, materialPlanGrid.pagination);
    materialPlanGrid.updatePage(result);
  } finally {
    materialPlanGrid.finishLoading();
  }
};

const handleRowChange = (row: MaterialPlanDto | null) => {
  selectedPlanId.value = row?.id;
};

const handleRandomFulfill = async () => {
  if (!selectedPlanId.value) {
    return;
  }
  await Notifier.messageConfirm("确定要随机满足物料吗？");
  try {
    const result = await devTestApi.randomFulfill(selectedPlanId.value);
    Notifier.messageSuccess(result);
    await queryMaterialPlan();
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

onMounted(queryMaterialPlan);
</script>
