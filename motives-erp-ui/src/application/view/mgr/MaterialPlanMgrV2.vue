<template>
  <app-page>
    <app-grid-view :grid="materialPlanGrid" @query="queryMaterialPlan" query-form-label-width="4em" pagination show-query-form>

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
          <el-input v-model.trim="materialPlanGridParams.query.salesOrderId" clearable placeholder="请输入订单ID"/>
        </app-grid-params-field>
        <app-grid-params-field label="采购完成">
          <el-select v-model="materialPlanGridParams.query.purchaseCompleted" clearable placeholder="全部">
            <el-option label="是" :value="true"/>
            <el-option label="否" :value="false"/>
          </el-select>
        </app-grid-params-field>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="ShoppingCart"/>
          <span>物料需求计划</span>
        </div>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryMaterialPlan()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryMaterialPlan(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="materialPlanGrid.rows" highlight-current-row show-overflow-tooltip :show-header="false">
          <el-table-column type="expand" v-slot="{row}">
            <div class="p-4 pl-30 bg-blue-100">
              <material-schedules :plan="row" @changed="handleRefreshSchedule(row)"/>
            </div>
          </el-table-column>
          <el-table-column label="ID" prop="id" width="60" class-name="text-2xl" align="center"/>
          <el-table-column label="订单" v-slot="{row}">
            <sales-order-summary :sales-order="row.salesOrder" :customer="row.customer"/>
          </el-table-column>
          <el-table-column label="物料" v-slot="{row}">
            <material-plan-summary :plan="row"/>
          </el-table-column>
          <el-table-column label="采购进度" width="320" v-slot="{row}">
            <div class=" border border-gray-300 rounded p-2 bg-blue-50">
              <div class=" grid grid-cols-2 gap-2 w-full">
                <div class="flex items-center">
                  <span>未采数量：</span>
                  <span>{{ row.pendingQty }}</span>
                </div>
                <div class="flex items-center">
                  <span>需求数量：</span>
                  <span>{{ row.demandQty }}</span>
                </div>
              </div>
              <div class="flex justify-center items-center space-x-1">
                <app-tag v-if="row.purchaseCompleted" type="success">已完成</app-tag>
                <app-tag v-if="!row.purchaseCompleted" type="primary">未完成</app-tag>
                <progress-line :value="row.acquiredQty || 0" :total="row.demandQty || 0" warning-if-overflow/>
                <el-button type="success" :icon="Check" size="small" @click="handleCompletePurchase(row)" v-if="!row.purchaseCompleted">完成</el-button>
                <el-button type="primary" :icon="Undo" size="small" @click="handlePendingPurchase(row)" v-if="row.purchaseCompleted">继续</el-button>
              </div>
            </div>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    <app-window v-model="schedulesWindow.isVisible" width="1400px" height="800px" :title="`采购编排 - ${schedulesWindow.data.salesOrder?.no || schedulesWindow.data.styleNo}`" :icon="ShoppingCart" @close="schedulesWindow.close()">
      <material-schedules :plan="schedulesWindow.data!" @changed="handleRefreshSchedule(schedulesWindow.data)"/>
    </app-window>

  </app-page>
</template>

<script setup lang="ts">
import {Check, Search, ShoppingCart, Undo} from "@icon-park/vue-next";
import Notifier from "@/framework/util/Notifier.ts";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import materialPlanApiV2 from "@/application/api/materialPlanApiV2.ts";
import type MaterialPlanDtoV2 from "@/application/model/dto/MaterialPlanDtoV2";
import type MaterialPlanQueryV2 from "@/application/model/query/MaterialPlanQueryV2";
import ProgressLine from "@/application/view/component/common/ProgressLine.vue";
import AppIcon from "@/framework/component/AppIcon.vue";
import AppWindow from "@/framework/component/AppWindow.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import MaterialSchedules from "@/application/view/component/material-plan/MaterialSchedules.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import AppTag from "@/framework/component/AppTag.vue";
import SalesOrderSummary from "@/application/view/component/order/SalesOrderSummary.vue";
import MaterialPlanSummary from "@/application/view/component/material-plan/MaterialPlanSummary.vue";

const materialPlanGrid = useDataGrid<MaterialPlanDtoV2>();
const materialPlanGridParams = useDataGridParams<MaterialPlanQueryV2>({});
const schedulesWindow = useDataEditor<MaterialPlanDtoV2>();

const queryMaterialPlan = async (reset: boolean = false) => {
  try {
    reset && materialPlanGridParams.reset();
    materialPlanGrid.startLoading();
    const result = await materialPlanApiV2.query(materialPlanGridParams.query, materialPlanGrid.pagination);
    materialPlanGrid.updatePage(result);
  } finally {
    materialPlanGrid.finishLoading();
  }
};

const handleRefreshSchedule = async (row: MaterialPlanDtoV2) => {
  try {
    materialPlanGrid.startLoading();
    const updated = await materialPlanApiV2.getById(row.id!);
    Object.assign(row, updated);
    schedulesWindow.merge(updated);
    await queryMaterialPlan();
  } finally {
    materialPlanGrid.finishLoading();
  }
};

const handleOpenSchedules = (row: MaterialPlanDtoV2) => {
  schedulesWindow.edit(row);
};

const handleCompletePurchase = async (row: MaterialPlanDtoV2) => {
  try {
    await Notifier.messageConfirm('确认完成采购吗？完成后将标记该物料计划的采购状态为已完成。');
    materialPlanGrid.startLoading();
    const updated = await materialPlanApiV2.completePurchase(row.id!);
    Object.assign(row, updated);
    await queryMaterialPlan();
    Notifier.messageSuccess('采购已完成');
  } finally {
    materialPlanGrid.finishLoading();
  }
};

const handlePendingPurchase = async (row: MaterialPlanDtoV2) => {
  try {
    await Notifier.messageConfirm('确认继续采购吗？继续后将允许修改该物料计划的采购记录。');
    materialPlanGrid.startLoading();
    const updated = await materialPlanApiV2.pendingPurchase(row.id!);
    Object.assign(row, updated);
    await queryMaterialPlan();
    Notifier.messageSuccess('已继续采购');
  } finally {
    materialPlanGrid.finishLoading();
  }
};

const getMaterialCategory = (subcategory?: string): string | undefined => {
  if (!subcategory) return undefined;
  const fabricCodes = bizDictionary.FabricType.entries.map(entry => entry.code);
  if (fabricCodes.includes(subcategory)) {
    return MaterialCategory.FABRIC.name;
  }
  const accessoryCodes = bizDictionary.AccessoryType.entries.map(entry => entry.code);
  if (accessoryCodes.includes(subcategory)) {
    return MaterialCategory.ACCESSORY.name;
  }
  return undefined;
};

queryMaterialPlan();
</script>
