<template>
  <app-page>
    <app-grid-view :grid="scheduleGrid" pagination show-query-form @query="querySchedule">

      <template #form>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="scheduleGridParams.query.supplierId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="scheduleGridParams.query.styleId" clearable placeholder="请选择款式"/>
        </app-grid-param>
        <app-grid-param label="订单编号">
          <el-input v-model.trim="scheduleGridParams.query.bulkOrderNo" clearable placeholder="请输入订单编号"/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="scheduleGridParams.query.status" :dictionary="SysDictionary.MaterialPurchaseScheduleStatus" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="采购交期" label-width="4em">
          <app-date-range v-model:end="scheduleGridParams.query.deliveryDateTo"
                          v-model:start="scheduleGridParams.query.deliveryDateFrom"
                          picker-type="daterange"/>
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="ShoppingCart"/>
          <span>采购跟踪</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="querySchedule()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="querySchedule(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="scheduleGrid.rows"
                  height="100%"
                  highlight-current-row
                  row-key="id"
                  @current-change="(selection:MaterialPurchaseScheduleDto)=>current=selection">
          <el-table-column label="ID" prop="id" align="center" width="60"/>
          <el-table-column label="合同" v-slot="{row}" min-width="200">
            <div class="rich-cell-box h-17">
              <purchase-contract-cell v-if="row.contract" :contract="row.contract"/>
              <div v-else class="flex items-center space-x-2">
                <span class="text-gray-500">未做合同</span>
                <el-button :icon="Document" link type="primary" @click="handleCreateContract(row)">做合同</el-button>
              </div>
              <div class="text-xs text-orange-500">
                <span>单价</span>
                {{ row.unitPrice ? formatMoney(row.unitPrice, row.currency) : '' }}
                {{ BizDictionary.Currency.findLabel(row.currency) || row.currency || '' }}
              </div>
              <div class="text-xs text-orange-500 ">
                <span>共计</span>
                {{ formatMoney(row.purchaseAmount + row.extraAmount, row.currency) }}
              </div>
            </div>
          </el-table-column>
          <el-table-column label="客户" v-slot="{row}" min-width="200">
            <customer-cell :customer="row.customer" border/>
          </el-table-column>
          <el-table-column label="款式" v-slot="{row}" width="200">
            <style-cell :style="row.style" border/>
          </el-table-column>
          <el-table-column label="业务" v-slot="{row}" min-width="260">
            <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder" show-biz-type border/>
            <material-purchase-order-cell v-if="row.purchaseOrder" :order="row.purchaseOrder" border/>
          </el-table-column>
          <el-table-column label="采购物料" v-slot="{row}" min-width="300">
            <material-cell :columns="2" :material="row.material" show-main border/>
          </el-table-column>
          <el-table-column label="到料情况" v-slot="{row}" width="280">
            <div class="rich-cell-box">
              <div class="flex items-center space-x-1 justify-between">
                <div>
                  <app-tag v-if="row.isReceived" type="success">已完成</app-tag>
                  <app-tag v-if="!row.isReceived" type="primary">未完成</app-tag>
                </div>
                <div class="grow">
                  <progress-line :total="row.purchaseQuantity || 0" :value="getReceivedQtyInPurchaseUnit(row)" warning-if-overflow/>
                </div>
              </div>
              <div class=" text-xs grid grid-cols-2">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">交期：{{ row.deliveryDate }}</span>
                </div>

                <div class="flex items-center space-x-1">
                  <template v-if="row.material?.conversionRate && row.material.conversionRate > 1">
                    <span class="text-gray-500">数量:</span>
                    <span class=" text-gray-800 font-semibold">
                        {{ utils.formatter.number((row.purchaseQuantity || 0) * row.material.conversionRate, {digits: 2}) }}
                        {{ BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) }}
                    </span>
                  </template>
                </div>
              </div>
              <div class="text-xs grid grid-cols-3">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">采购:</span>
                  <span class="text-gray-800 font-semibold">
                    {{ utils.formatter.number(row.purchaseQuantity, {digits: 2}) || '' }}
                    {{ BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit) }}
                  </span>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">出运:</span>
                  <span class="text-gray-800 font-semibold">
                    {{ utils.formatter.number(row.shippedQty ?? 0, {digits: 2}) }}
                    {{ BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit) || '' }}
                  </span>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">到料:</span>
                  <span class="text-orange-600">
                    {{ utils.formatter.number(getReceivedQtyInPurchaseUnit(row), {digits: 2}) }}
                    {{ BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit) }}
                  </span>
                </div>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="供应商" v-slot="{row}" min-width="150">
            <supplier-cell :supplier="row.supplier" border/>
          </el-table-column>
          <el-table-column label="收料工厂" v-slot="{row}" min-width="150">
            <factory-cell v-if="row.receiveFactory" :factory="row.receiveFactory" border/>
          </el-table-column>
          <el-table-column label="备注" prop="remark" show-overflow-tooltip class-name="rich-cell"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="130">
            <el-button-group>
              <el-button :disabled="!MaterialPurchaseScheduleService.canEdit(row)" :icon="Edit" type="primary" @click="handleEdit(row)"/>
              <el-button :disabled="!MaterialPurchaseScheduleService.canDelete(row)" :icon="Delete" type="danger" @click="handleDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <material-purchase-schedule-editor v-if="currentPlan && scheduleEditor.isVisible" :editor="scheduleEditor" :request="currentPlan" @saved="handleEditSaved"/>
  </app-page>
</template>

<script lang="ts" setup>
import {Delete, Document, Edit, RefreshLeft, Search, ShoppingCart} from "@element-plus/icons-vue";
import materialPurchaseScheduleApi from '@/application/api/materialPurchaseScheduleApi.ts';
import materialRequestApi from '@/application/api/materialRequestApi.ts';
import type {MaterialPurchaseScheduleDto} from '@/application/model/dto/MaterialPurchaseScheduleDto'
import type {MaterialRequestDto} from '@/application/model/dto/MaterialRequestDto'
import type {MaterialPurchaseScheduleQuery} from '@/application/model/query/MaterialPurchaseScheduleQuery.ts';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppPage from "@/framework/layout/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import AppIcon from "@/framework/component/AppIcon.vue";
import PurchaseContractCell from "@/application/view/support/cell/MaterialPurchaseContractCell.vue";
import utils from "@/framework/util/Utils.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDateRange from "@/framework/component/AppDateRange.vue";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import CustomerCell from "@/application/view/support/cell/CustomerCell.vue";
import Notifier from "@/framework/util/Notifier.ts";
import {ref} from "vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import MaterialPurchaseScheduleEditor from "@/application/view/domain/material/MaterialScheduler.vue";
import MaterialPurchaseScheduleService from "@/application/service/MaterialPurchaseScheduleService.ts";
import MaterialPurchaseOrderCell from "@/application/view/support/cell/MaterialPurchaseOrderCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import {useRouter} from "vue-router";
import {SystemDefaults, SystemPages} from "@/application/common/const.ts";
import {putQuickActions} from "@/framework/util/QuickActions.ts";
import AppTag from "@/framework/component/AppTag.vue";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";
import StyleCell from "@/application/view/support/cell/StyleCell.vue";

const scheduleGrid = useDataGrid<MaterialPurchaseScheduleDto>();
const scheduleGridParams = useDataGridParams<MaterialPurchaseScheduleQuery>({});
const current = ref<MaterialPurchaseScheduleDto>();
const router = useRouter();
const scheduleEditor = useDataEditor<MaterialPurchaseScheduleDto>();
const currentPlan = ref<MaterialRequestDto | null>(null);

const formatMoney = (amount?: number, currency?: string) => {
  if (amount == null) return '-';
  return utils.formatter.money(amount, {currency: currency});
};

const getReceivedQtyInPurchaseUnit = (row: MaterialPurchaseScheduleDto) => {
  if (!row.receivedQty || !row.material?.conversionRate || row.material.conversionRate <= 0) {
    return 0;
  }
  return row.receivedQty / row.material.conversionRate;
};

const querySchedule = async (reset: boolean = false) => {
  try {
    reset && scheduleGridParams.reset();
    scheduleGrid.startLoading();
    const result = await materialPurchaseScheduleApi.query(scheduleGridParams.query, scheduleGrid.pagination);
    scheduleGrid.updatePage(result)
  } finally {
    scheduleGrid.finishLoading();
  }
};

const handleDelete = async (row: MaterialPurchaseScheduleDto) => {
  if (!row.id) {
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该采购计划吗？');
    scheduleGrid.startLoading();
    await materialPurchaseScheduleApi.deleteSchedule(row.id);
    Notifier.messageSuccess('删除成功');
    await querySchedule();
  } finally {
    scheduleGrid.finishLoading();
  }
};

const handleEdit = async (row: MaterialPurchaseScheduleDto) => {
  if (!row.requestId) {
    Notifier.messageWarning('该采购计划无关联物料需求，无法编辑');
    return;
  }
  try {
    currentPlan.value = await materialRequestApi.getById(row.requestId);
    scheduleEditor.edit({...row});
  } catch (e) {
    Notifier.messageError((e as Error).message || '加载物料需求失败');
  }
};

const handleEditSaved = () => {
  currentPlan.value = null;
  scheduleEditor.close();
  querySchedule();
};

const handleCreateContract = (purchaseSchedule: MaterialPurchaseScheduleDto) => {
  putQuickActions(SystemDefaults.QUICK_ACTION_CREATE_PURCHASE_CONTRACT, {
    supplierId: purchaseSchedule.supplierId,
    customerId: purchaseSchedule.customer?.id,
    currency: purchaseSchedule.currency,
    purpose: purchaseSchedule.purpose,
    materialCategory: purchaseSchedule.material?.category,
    isCustomerSpecified: purchaseSchedule.isCustomerSpecified,
    scheduleId: purchaseSchedule.id,
    paymentMethod: purchaseSchedule.supplier?.paymentMethod,
    paymentTerm: purchaseSchedule.supplier?.paymentTerm,
  })
  router.push({name: SystemPages.purchase_contract_mgr});
};

querySchedule()
</script>

