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
        <el-table height="100%" :data="materialPlanGrid.rows" border row-key="id">
          <el-table-column v-slot="{row}" type="expand">
            <div class="p-4 pb-12 bg-sky-100">
              <material-schedules :plan="row" @changed="handleRefreshSchedule(row)"/>
            </div>
          </el-table-column>
          <el-table-column align="center" label="ID" prop="id" width="60"/>
          <el-table-column v-slot="{row}" label="订单" min-width="200">
            <bulk-order-cell :bulk-order="row.bulkOrder"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="客户" min-width="200">
            <customer-cell :customer="row.customer"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="款式" min-width="200">
            <bulk-style-cell :bulk-order="row.bulkOrder"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="供应商" min-width="200">
            <supplier-cell :supplier="row.supplier"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="物料" min-width="300">
            <material-cell :material="row.material" :material-color="row.materialColor" :material-size="row.materialSize" show-color-and-size/>
          </el-table-column>
          <el-table-column label="数量" width="100" v-slot="{row}">
            <div class="h-[5em] text-xs space-y-1">
              <div>
                需求 {{ row.demandQty }}
              </div>
              <div>
                已采 {{ row.acquiredQty }}
              </div>
              <div>
                未采 {{ row.pendingQty }}
              </div>
            </div>
          </el-table-column>
          <el-table-column label="采购" width="340" v-slot="{row}">
            <div class="h-[5em] space-y-2">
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
              <div class="flex space-x-1" v-if="!row.purchaseCompleted">
                <el-date-picker v-model="row.schedule.deliveryDate" class="flex-5" type="date" value-format="YYYY-MM-DD" placeholder="交期" :automatic-dropdown="false"/>
                <div>
                  <inline-editor type="number" :precision="2" isEditing v-model="row.schedule.quantity"/>
                </div>
                <div>
                  <el-button :icon="UpSquare" title="设置为最大数量" @click="handleSetMaxQuantity(row)"/>
                  <el-button :icon="ShoppingCart" @click="handleSaveSchedule(row)" :loading="savingScheduleId === row.id"/>
                </div>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="调拨" width="90" v-slot="{row}">
            <div class="px-3">
            </div>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import {CheckOne, Play, Search, ShoppingCart, Undo, UpSquare} from "@icon-park/vue-next";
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
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import CustomerCell from "@/application/view/support/cell/CustomerCell.vue";
import BulkStyleCell from "@/application/view/support/cell/BulkStyleCell.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import type {PageResult} from "@/framework/util/useApiClient.ts";
import materialScheduleApi from "@/application/api/materialScheduleApi.ts";
import type MaterialScheduleDto from "@/application/model/dto/MaterialScheduleDto.ts";
import {ref} from "vue";
import InlineEditor from "@/application/view/common/InlineEditor.vue";

type MaterialPlanRow = MaterialPlanDto & {
  schedule: {
    quantity: number,
    deliveryDate?: string | null
  }
}

const materialPlanGrid = useDataGrid<MaterialPlanRow>();
const materialPlanGridParams = useDataGridParams<MaterialPlanQuery>({});
const schedulesWindow = useDataEditor<MaterialPlanDto>();
const savingScheduleId = ref<number | null>(null);


const queryMaterialPlan = async (reset: boolean = false) => {
  try {
    reset && materialPlanGridParams.reset();
    materialPlanGrid.startLoading();
    const result = await materialPlanApi.query(materialPlanGridParams.query, materialPlanGrid.pagination);

    const newResult = {
      items: result.items.map(item => {
        return {
          ...item,
          schedule: {
            quantity: item.pendingQty,
            deliveryDate: null
          }
        } as MaterialPlanRow
      }) as MaterialPlanRow[],
      total: result.total
    } as PageResult<MaterialPlanRow>;

    materialPlanGrid.updatePage(newResult);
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
    // await Notifier.messageConfirm('确认完成采购吗？完成后将标记该物料计划的采购状态为已完成。');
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
    // await Notifier.messageConfirm('确认继续采购吗？继续后将允许修改该物料计划的采购记录。');
    materialPlanGrid.startLoading();
    const updated = await materialPlanApi.pendingPurchase(row.id!);
    Object.assign(row, updated);
    await queryMaterialPlan();
    Notifier.messageSuccess('已继续采购');
  } finally {
    materialPlanGrid.finishLoading();
  }
};

const handleSetMaxQuantity = (row: MaterialPlanRow) => {
  if (row.pendingQty && row.pendingQty > 0) {
    row.schedule.quantity = row.pendingQty;
  } else {
    Notifier.messageWarning('未采数量为0，无法设置');
  }
};

const handleSaveSchedule = async (row: MaterialPlanRow) => {
  if (!row.schedule.quantity || row.schedule.quantity <= 0) {
    Notifier.messageWarning('请填写采购数量');
    return;
  }
  if (!row.schedule.deliveryDate) {
    Notifier.messageWarning('请选择交期');
    return;
  }
  try {
    savingScheduleId.value = row.id!;
    const scheduleDto: MaterialScheduleDto = {
      planId: row.id,
      quantity: row.schedule.quantity,
      deliveryDate: row.schedule.deliveryDate,
      currency: row.material?.purchaseCurrency
    };
    await materialScheduleApi.saveSchedule(row.id!, scheduleDto);
    Notifier.messageSuccess('采购计划已保存');
    const updated = await materialPlanApi.getById(row.id!);
    Object.assign(row, updated);
    row.schedule.quantity = updated.pendingQty!;
    row.schedule.deliveryDate = null;
  } catch (error) {
    Notifier.messageError((error as Error).message || '保存失败');
  } finally {
    savingScheduleId.value = null;
  }
};

queryMaterialPlan();
</script>
