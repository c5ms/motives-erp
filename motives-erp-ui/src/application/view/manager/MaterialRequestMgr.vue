<template>
  <app-page>
    <app-grid-view :grid="materialPlanGrid" pagination query-form-label-width="4em" show-query-form @query="queryMaterialPlan">

      <template #form>
        <app-grid-params-field label="客户">
          <customer-select-v2 v-model="materialPlanGridParams.query.customerId" clearable placeholder="全部"/>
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
        <app-grid-params-field label="完成">
          <el-select v-model="materialPlanGridParams.query.isCompleted" clearable placeholder="全部">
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
        <el-table :data="materialPlanGrid.rows" border height="100%" highlight-current-row row-key="id">
          <el-table-column v-slot="{row}" type="expand">
            <div class="p-4 bg-blue-100" >
              <material-schedules :plan="row" @changed="handleRefreshSchedule(row)"/>
            </div>
          </el-table-column>
          <el-table-column label="ID" prop="id" align="center" width="60"/>
          <el-table-column label="业务" v-slot="{row}" min-width="260">
            <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder" show-biz-type border/>
            <material-preparation-cell v-if="row.preparation" :preparation="row.preparation" border/>
          </el-table-column>
          <el-table-column label="客户" v-slot="{row}" min-width="200">
            <customer-cell :customer="row.customer" border/>
          </el-table-column>
          <el-table-column label="供应商" v-slot="{row}" min-width="200">
            <supplier-cell :supplier="row.supplier" border />
          </el-table-column>
          <el-table-column label="物料" v-slot="{row}" min-width="300">
            <material-cell :columns="2" :material="row.material" show-main border/>
          </el-table-column>
          <el-table-column label="采购情况" v-slot="{row}" width="300">
            <div class="space-y-2 rich-cell-box">
              <div class="flex items-center space-x-1 justify-between">
                <div>
                  <app-tag v-if="row.isCompleted" type="success">已完成</app-tag>
                  <app-tag v-if="!row.isCompleted" type="primary">未完成</app-tag>
                </div>
                <div class="grow">
                  <progress-line :total="row.demandQty || 0" :value="(row.purchaseQty || 0) + (row.transferQty || 0)" percentage-mode warning-if-overflow/>
                </div>
                <div>
                  <el-button v-if="!row.isCompleted" :disabled="!row.isCompletable" :icon="CheckOne" type="primary" @click="handleCompletePurchase(row)">完成</el-button>
                  <el-button v-if="row.isCompleted" :icon="Play" type="primary" @click="handlePendingPurchase(row)">继续</el-button>
                </div>
              </div>
              <div class="space-y-1 text-xs grid grid-cols-3">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">待采:</span>
                  <span class=" text-gray-800">{{ utils.formatter.number(row.demandQty || 0) }}</span>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">已采:</span>
                  <span class=" text-orange-600">{{ utils.formatter.number(row.purchaseQty || 0) }}</span>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">调拨:</span>
                  <span class=" text-blue-600">{{ utils.formatter.number(row.transferQty || 0) }}</span>
                </div>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="操作" v-slot="{row}" align="center" width="180" class-name="rich-cell">
            <el-button-group>
              <el-button :disabled="row.isCompleted" :icon="ShoppingCart" type="primary" @click="handlePurchase(row)">采购</el-button>
              <el-button :disabled="row.isCompleted" :icon="Switch" type="warning" @click="handleTransfer(row)">调拨</el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <material-schedule-editor v-if="currentPlan" :editor="scheduleEditor" :plan="currentPlan" @saved="() => handleScheduleSaved()"/>
    <material-transfer-editor v-if="currentTransferPlan" :editor="transferEditor" :plan="currentTransferPlan" @saved="handleTransferSaved"/>
  </app-page>
</template>

<script lang="ts" setup>
import {CheckOne, Play, Search, ShoppingCart, Switch, Undo} from "@icon-park/vue-next";
import Notifier from "@/framework/util/Notifier.ts";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import materialRequestApi from "@/application/api/materialRequestApi.ts";
import type MaterialRequestDto from "@/application/model/dto/MaterialRequestDto.ts";
import type MaterialRequestQuery from "@/application/model/query/MaterialRequestQuery.ts";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import AppIcon from "@/framework/component/AppIcon.vue";
import MaterialSchedules from "@/application/view/domain/material/MaterialSchedules.vue";
import AppTag from "@/framework/component/AppTag.vue";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import CustomerCell from "@/application/view/support/cell/CustomerCell.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import MaterialPreparationCell from "@/application/view/support/cell/MaterialPreparationCell.vue";
import MaterialScheduleEditor from "@/application/view/domain/material/MaterialPurchaseEditor.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import type MaterialPurchaseDto from "@/application/model/dto/MaterialPurchaseDto.ts";
import type MaterialTransferDto from "@/application/model/dto/MaterialTransferDto.ts";
import {ref} from "vue";
import XEUtils from "xe-utils/ctor";
import utils from "@/framework/util/Utils.ts";
import MaterialTransferEditor from "@/application/view/domain/material/MaterialTransferEditor.vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";

const materialPlanGrid = useDataGrid<MaterialRequestDto>();
const materialPlanGridParams = useDataGridParams<MaterialRequestQuery>({});
const scheduleEditor = useDataEditor<MaterialPurchaseDto>();
const transferEditor = useDataEditor<MaterialTransferDto>();
const currentPlan = ref<MaterialRequestDto | null>(null);
const currentTransferPlan = ref<MaterialRequestDto | null>(null);


const queryMaterialPlan = async (reset: boolean = false) => {
  try {
    reset && materialPlanGridParams.reset();
    materialPlanGrid.startLoading();
    const result = await materialRequestApi.query(materialPlanGridParams.query, materialPlanGrid.pagination);
    materialPlanGrid.updatePage(result);
  } finally {
    materialPlanGrid.finishLoading();
  }
};

const handleRefreshSchedule = async (row: MaterialRequestDto) => {
  try {
    // materialPlanGrid.startLoading();
    const updated = await materialRequestApi.getById(row.id!);
    Object.assign(row, updated);
    // await queryMaterialPlan();
  } finally {
    materialPlanGrid.finishLoading();
  }
};

const handleCompletePurchase = async (row: MaterialRequestDto) => {
  try {
    await Notifier.messageConfirm('确认完成采购吗？完成后将标记该物料计划的采购状态为已完成。');
    // materialPlanGrid.startLoading();
    const updated = await materialRequestApi.completePurchase(row.id!);
    Object.assign(row, updated);
    // await queryMaterialPlan();
    Notifier.messageSuccess('采购已完成');
  } finally {
    materialPlanGrid.finishLoading();
  }
};

const handlePendingPurchase = async (row: MaterialRequestDto) => {
  try {
    // await Notifier.messageConfirm('确认继续采购吗？继续后将允许修改该物料计划的采购记录。');
    // materialPlanGrid.startLoading();
    const updated = await materialRequestApi.pendingPurchase(row.id!);
    Object.assign(row, updated);
    // await queryMaterialPlan();
    Notifier.messageSuccess('已继续采购');
  } finally {
    materialPlanGrid.finishLoading();
  }
};

const handlePurchase = (row: MaterialRequestDto) => {
  if (row.isCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许新增采购计划');
    return;
  }
  currentPlan.value = row;
  scheduleEditor.edit({
    requestId: row.id,
    materialId: row.material?.id,
    material: row.material,
    scheduleQty: XEUtils.divide(row.pendingQty || 0, row.material?.conversionRate || 1),
    deliveryDate: undefined,
    remark: undefined,
    currency: row.material?.purchaseCurrency,
    receiveFactoryId: undefined
  });
};

const handleScheduleSaved = async () => {
  if (!currentPlan.value) {
    return;
  }
  const updated = await materialRequestApi.getById(currentPlan.value.id!);
  Object.assign(currentPlan.value, updated);
  await queryMaterialPlan();
};

const handleTransfer = (row: MaterialRequestDto) => {
  if (row.isCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许调拨');
    return;
  }
  currentTransferPlan.value = row;
  transferEditor.edit({
    requestId: row.id,
    materialId: row.material?.id,
    inventoryId: undefined,
    transferQty: undefined,
    deliveryDate: undefined,
    receiveFactoryId: undefined,
    remark: undefined
  });
};

const handleTransferSaved = async () => {
  if (!currentTransferPlan.value) {
    return;
  }
  const updated = await materialRequestApi.getById(currentTransferPlan.value.id!);
  Object.assign(currentTransferPlan.value, updated);
  await queryMaterialPlan();
};

queryMaterialPlan();
</script>
