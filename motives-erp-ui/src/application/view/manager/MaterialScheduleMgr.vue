<template>
  <app-page>
    <app-grid-view :grid="scheduleGrid" pagination query-form-label-width="5em" show-query-form @query="querySchedule">

      <template #form>
        <app-grid-params-field label="供应商">
          <supplier-select v-model="scheduleGridParams.query.supplierId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="订单编号">
          <el-input v-model.trim="scheduleGridParams.query.bulkOrderNo" clearable placeholder="请输入订单编号"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="scheduleGridParams.query.status" :dictionary="SysDictionary.MaterialScheduleStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="采购交期">
          <app-date-range v-model:end="scheduleGridParams.query.deliveryDateTo"
                          v-model:start="scheduleGridParams.query.deliveryDateFrom"
                          picker-type="daterange"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="ShoppingCart"/>
          <span>采购跟踪</span>
        </div>
      </template>

      <template #buttons>
        <el-button type="danger" :icon="Delete" @click="handleDelete(current!)" :disabled="!current || !MaterialScheduleService.canDelete(current)"/>
        <el-button :icon="Search" type="primary" @click="querySchedule()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="querySchedule(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="scheduleGrid.rows"
                  border
                  height="100%"
                  highlight-current-row
                  row-key="id"
                  cellClassName="app-rich-cell"
                  @current-change="(selection:MaterialScheduleDto)=>current=selection">
          <el-table-column align="center" label="ID" prop="id" width="60"/>
          <el-table-column v-slot="{row}" label="业务" width="80" align="center">
            <div class="flex flex-col space-y-1 pt-1">
              <app-dict-render :dictionary="sysDictionary.MaterialPlanPurpose" :value="row.purpose"/>
              <app-dict-render :dictionary="sysDictionary.MaterialSource" :value="row.material.source"/>
            </div>
          </el-table-column>
          <el-table-column v-slot="{row}" label="合同" min-width="150">
            <purchase-contract-cell :contract="row.contract" v-if="row.contract"/>
            <div v-else CLASS="text-gray-500">未做合同</div>
          </el-table-column>
          <el-table-column v-slot="{row}" label="单据" min-width="260">
            <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder"/>
            <material-preparation-cell v-if="row.preparation" :preparation="row.preparation"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="客户" min-width="200">
            <customer-cell :customer="row.customer"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="物料" min-width="300">
            <div class="grid grid-cols-2">
              <material-cell :material="row.material" show-header show-color show-spec/>
              <material-cell :material="row.material" show-supplier-material-no show-price show-composition/>
            </div>
          </el-table-column>
          <el-table-column v-slot="{row}" label="供应商" min-width="200">
            <supplier-cell :supplier="row.supplier"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="收料工厂" min-width="200">
            <factory-cell v-if="row.receiveFactory" :factory="row.receiveFactory"/>
            <span class="text-xs text-gray-500">{{ row.deliveryDate }}</span>
          </el-table-column>
          <el-table-column v-slot="{row}" label="采购" width="180">
            <div>
              <div class="font-semibold flex items-center space-x-1">
                <span>{{ utils.formatter.number(row.scheduleQty, {digits: 2}) || '' }}</span>
                <span>{{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}</span>
              </div>
              <div class="text-xs text-orange-500">
                <span>单价：</span>
                {{ row.unitPrice ? formatMoney(row.unitPrice, row.currency) : '' }}
                {{ BizDictionary.Currency.findLabel(row.currency) || row.currency || '' }}
                /
                {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}
              </div>
              <div class="text-xs text-orange-500 ">
                <span>共计：</span>
                {{ row.totalAmount ? formatMoney(row.totalAmount, row.currency) : '' }}
                {{ BizDictionary.Currency.findLabel(row.currency) || row.currency || '' }}
              </div>
            </div>
          </el-table-column>
          <el-table-column label="备注" prop="remark" show-overflow-tooltip/>
          <el-table-column label="操作" width="80" align="center" fixed="right" v-slot="{row}">
            <el-button type="danger" :icon="Delete" @click="handleDelete(row)" :disabled="!MaterialScheduleService.canDelete(row)"/>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import {Delete, Search, ShoppingCart, Undo} from "@icon-park/vue-next";
import materialScheduleApi from '@/application/api/materialScheduleApi.ts';
import type MaterialScheduleDto from '@/application/model/dto/MaterialScheduleDto.ts';
import type {MaterialScheduleQuery} from '@/application/model/query/MaterialScheduleQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import SupplierSelect from "@/application/view/support/select/SupplierSelect.vue";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import sysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppIcon from "@/framework/component/AppIcon.vue";
import PurchaseContractCell from "@/application/view/support/cell/PurchaseContractCell.vue";
import utils from "@/framework/util/Utils.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDateRange from "@/framework/component/AppDateRange.vue";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import CustomerCell from "@/application/view/support/cell/CustomerCell.vue";
import Notifier from "@/framework/util/Notifier.ts";
import {ref} from "vue";
import MaterialScheduleService from "@/application/service/MaterialScheduleService.ts";
import MaterialPreparationCell from "@/application/view/support/cell/MaterialPreparationCell.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";

const scheduleGrid = useDataGrid<MaterialScheduleDto>();
const scheduleGridParams = useDataGridParams<MaterialScheduleQuery>({});
const current = ref<MaterialScheduleDto>();

const formatMoney = (amount?: number, currency?: string) => {
  if (amount == null) return '-';
  return utils.formatter.money(amount, {currency: currency});
};

const querySchedule = async (reset: boolean = false) => {
  try {
    reset && scheduleGridParams.reset();
    scheduleGrid.startLoading();
    const result = await materialScheduleApi.query(scheduleGridParams.query, scheduleGrid.pagination);
    scheduleGrid.updatePage(result)
  } finally {
    scheduleGrid.finishLoading();
  }
};

const handleDelete = async (row: MaterialScheduleDto) => {
  if (!row.id) {
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该采购计划吗？');
    scheduleGrid.startLoading();
    await materialScheduleApi.deleteSchedule(row.id);
    Notifier.messageSuccess('删除成功');
    await querySchedule();
  }finally {
    scheduleGrid.finishLoading();
  }
};

querySchedule()
</script>

