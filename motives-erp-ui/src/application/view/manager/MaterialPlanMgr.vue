<template>
  <app-page>
    <app-grid-view :grid="materialPlanGrid" pagination query-form-label-width="4em" show-query-form @query="queryMaterialPlan">

      <template #form>
        <app-grid-params-field label="客户">
          <customer-select v-model="materialPlanGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model.trim="materialPlanGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="物料名称">
          <el-input v-model.trim="materialPlanGridParams.query.materialName" clearable placeholder="请输入物料名称"/>
        </app-grid-params-field>
        <app-grid-params-field label="订单编号">
          <el-input v-model.trim="materialPlanGridParams.query.bulkOrderId" clearable placeholder="请输入订单ID"/>
        </app-grid-params-field>
        <app-grid-params-field label="采购完成">
          <el-select v-model="materialPlanGridParams.query.purchaseCompleted" clearable placeholder="全部">
            <el-option :value="true" label="是"/>
            <el-option :value="false" label="否"/>
          </el-select>
        </app-grid-params-field>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="ShoppingCart"/>
          <span>采购计划</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryMaterialPlan()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryMaterialPlan(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="materialPlanGrid.rows" border row-key="id">
          <el-table-column v-slot="{row}" type="expand">
            <div class="p-4 pb-12 bg-sky-100">
              <material-schedules :plan="row" @changed="handleRefreshSchedule(row)"/>
            </div>
          </el-table-column>
          <el-table-column align="center" label="ID" prop="id" width="60"/>
          <el-table-column v-slot="{row}" label="订单" min-width="130">
            <bulk-order-cell :bulk-order="row.bulkOrder"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="客户" min-width="150">
            <customer-cell :customer="row.customer"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="款式" min-width="140">
            <bulk-style-cell :bulk-order="row.bulkOrder"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="物料" min-width="200">
            <material-cell :material="row.material" :material-color="row.materialColor" :material-size="row.materialSize" show-color-and-size/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="供应商" min-width="150">
            <supplier-cell :supplier="row.supplier"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="采购进度" width="300">
            <div class="h-[5em]">

              <div class="flex items-center space-x-1 text-xs">
                <span class=" text-gray-500">单耗：</span>
                <span>{{ row.bulkMaterial?.consumption }}</span>
                <span>+</span>
                <span>{{ row.bulkMaterial?.lossRate }}%</span>
                <span>=</span>
                <span>{{ utils.formatter.number((row.bulkMaterial?.consumption || 0) + (row.bulkMaterial?.lossRate ?? 0) / 100, {digits: 2}) }}</span>
              </div>
              <div class="grid grid-cols-2 space-x-4 ">
                <div class="flex items-center">
                  <span class=" text-gray-500">需求：</span>
                  <span class="font-semibold ml-1">{{ utils.formatter.number(row.demandQty, {digits: 2}) || 0 }}</span>
                </div>
                <div class="flex items-center">
                  <span class=" text-gray-500">未采：</span>
                  <span class="font-semibold text-orange-500 ml-1">{{ utils.formatter.number(row.pendingQty, {digits: 2}) || 0 }}</span>
                </div>
              </div>
              <div class="flex items-center space-x-2 justify-between">
                <div>
                  <app-tag v-if="row.purchaseCompleted" type="success">已完成</app-tag>
                  <app-tag v-if="!row.purchaseCompleted" type="primary">未完成</app-tag>
                </div>
                <div class="grow">
                  <progress-line :total="row.demandQty || 0" :value="row.acquiredQty || 0" warning-if-overflow percentage-mode/>
                </div>
                <div>
                  <el-button v-if="!row.purchaseCompleted" :icon="CheckOne" type="primary" @click="handleCompletePurchase(row)">完成</el-button>
                  <el-button v-if="row.purchaseCompleted" :icon="Play" type="primary" @click="handlePendingPurchase(row)">继续</el-button>
                </div>
              </div>
            </div>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import {CheckOne, Play, Search, ShoppingCart, Undo} from "@icon-park/vue-next";
import Notifier from "@/framework/util/Notifier.ts";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import materialPlanApi from "@/application/api/materialPlanApi.ts";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto.ts";
import type MaterialPlanQuery from "@/application/model/query/MaterialPlanQuery.ts";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import AppIcon from "@/framework/component/AppIcon.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import MaterialSchedules from "@/application/view/domain/material/MaterialSchedules.vue";
import AppTag from "@/framework/component/AppTag.vue";
import utils from "@/framework/util/Utils.ts";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import CustomerCell from "@/application/view/support/cell/CustomerCell.vue";
import BulkStyleCell from "@/application/view/support/cell/BulkStyleCell.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";

const materialPlanGrid = useDataGrid<MaterialPlanDto>();
const materialPlanGridParams = useDataGridParams<MaterialPlanQuery>({});
const schedulesWindow = useDataEditor<MaterialPlanDto>();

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

const handleRefreshSchedule = async (row: MaterialPlanDto) => {
  try {
    materialPlanGrid.startLoading();
    const updated = await materialPlanApi.getById(row.id!);
    Object.assign(row, updated);
    schedulesWindow.merge(updated);
    await queryMaterialPlan();
  } finally {
    materialPlanGrid.finishLoading();
  }
};

const handleCompletePurchase = async (row: MaterialPlanDto) => {
  try {
    await Notifier.messageConfirm('确认完成采购吗？完成后将标记该物料计划的采购状态为已完成。');
    materialPlanGrid.startLoading();
    const updated = await materialPlanApi.completePurchase(row.id!);
    Object.assign(row, updated);
    await queryMaterialPlan();
    Notifier.messageSuccess('采购已完成');
  } finally {
    materialPlanGrid.finishLoading();
  }
};

const handlePendingPurchase = async (row: MaterialPlanDto) => {
  try {
    await Notifier.messageConfirm('确认继续采购吗？继续后将允许修改该物料计划的采购记录。');
    materialPlanGrid.startLoading();
    const updated = await materialPlanApi.pendingPurchase(row.id!);
    Object.assign(row, updated);
    await queryMaterialPlan();
    Notifier.messageSuccess('已继续采购');
  } finally {
    materialPlanGrid.finishLoading();
  }
};


queryMaterialPlan();
</script>
