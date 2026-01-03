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
        <app-grid-params-field label="交期起">
          <el-date-picker v-model="scheduleGridParams.query.deliveryDateFrom" :format="SystemFormats.date" :value-format="SystemFormats.date" type="date" placeholder="选择日期" clearable style="width: 100%"/>
        </app-grid-params-field>
        <app-grid-params-field label="交期止">
          <el-date-picker v-model="scheduleGridParams.query.deliveryDateTo" :format="SystemFormats.date" :value-format="SystemFormats.date" type="date" placeholder="选择日期" clearable style="width: 100%"/>
        </app-grid-params-field>
        <app-grid-params-field label="合同状态">
          <el-select v-model="scheduleGridParams.query.hasContract" clearable placeholder="全部">
            <el-option :value="true" label="已签合同"/>
            <el-option :value="false" label="未签合同"/>
          </el-select>
        </app-grid-params-field>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="ShoppingCart"/>
          <span>采购跟踪</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="querySchedule()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="querySchedule(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="scheduleGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column v-slot="{row}" label="合同" width="150">
            <div class="h-[4em]">
              <div class="font-semibold">
                <purchase-contract-detail-link v-if="row.contractId" :contract-id="row.contractId" :contract-no="row.contract?.no"/>
                <span v-else>{{ row.contract?.no || '无合同编号' }}</span>
              </div>
              <div>
                <app-dict-render :dictionary="SysDictionary.MaterialScheduleStatus" :value="row.status"/>
              </div>
            </div>
          </el-table-column>
          <el-table-column v-slot="{row}" label="订单信息" min-width="160">
            <div class="h-[4em]">
              <div class="font-semibold">
                <bulk-order-detail-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
                <span v-else>{{ row.bulkOrder?.no || '' }}</span>
              </div>
              <div class="text-xs text-gray-500">客户单号：{{ row.bulkOrder?.customerOrderNo || '' }}{{ row.bulkOrder?.customerOrderItemNo ? '-' + row.bulkOrder.customerOrderItemNo : '' }}</div>
              <div class="text-xs text-gray-500">订单交期：{{ row.bulkOrder?.deliveryDate ? utils.formatter.date(row.bulkOrder.deliveryDate, SystemFormats.date) : '' }}</div>
            </div>
          </el-table-column>
          <el-table-column v-slot="{row}" label="款式信息" min-width="140">
            <div class="h-[4em]">
              <div class="font-semibold h-[2em]">款号：{{ row.bulkOrder?.styleNo || '' }}</div>
              <div class="text-xs text-gray-500">数量：{{ row.bulkOrder?.totalQuantity ? utils.formatter.number(row.bulkOrder.totalQuantity, {digits: 0}) : '' }}{{ row.bulkOrder?.unit || '' }}</div>
              <div class="text-xs text-gray-500">款描：{{ row.bulkOrder?.styleDescription }}</div>
            </div>
          </el-table-column>
          <el-table-column v-slot="{row}" label="物料信息" min-width="200">
            <div class="h-[4em]">
              <div class="flex items-center space-x-2">
                <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="row.material?.category" plain/>
                <div class="font-semibold">{{ row.material?.name || '' }}</div>
              </div>
              <div class="text-xs text-gray-500">品号： {{ row.material?.supplierProductNo || '' }}</div>
              <div class="text-xs text-gray-500">规格：<span>{{ row.materialColor || '' }}</span> / <span>{{ row.materialSize || '' }}</span></div>
            </div>
          </el-table-column>
          <el-table-column v-slot="{row}" label="供应商" min-width="200">
            <div class="h-[4em]">
              <div class="font-semibold">{{ row.supplier?.name || '' }}</div>
              <div class="text-xs text-gray-500">简称：{{ row.supplier?.shortName || '' }}</div>
            </div>
          </el-table-column>
          <el-table-column v-slot="{row}" label="采购信息" min-width="150">
            <div class="h-[4em]">
              <div class="font-semibold ">
                {{ utils.formatter.number(row.quantity, {digits: 2}) || '' }}
                {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}
              </div>
              <div class="text-xs text-gray-500">
                {{ row.unitPrice ? formatMoney(row.unitPrice, row.currency) : '' }}
                {{ BizDictionary.Currency.findLabel(row.currency) || row.currency || '' }}
                /
                {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}
              </div>
              <div class="text-xs text-orange-500">
                <span>共计：</span>
                {{ row.totalAmount ? formatMoney(row.totalAmount, row.currency) : '' }}
                {{ BizDictionary.Currency.findLabel(row.currency) || row.currency || '' }}
              </div>
            </div>
          </el-table-column>
          <el-table-column label="备注" prop="remark"  show-overflow-tooltip/>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import {Search, ShoppingCart, Undo} from "@icon-park/vue-next";
import materialScheduleApi from '@/application/api/materialScheduleApi.ts';
import type MaterialScheduleDto from '@/application/model/dto/MaterialScheduleDto.ts';
import type {MaterialScheduleQuery} from '@/application/model/query/MaterialScheduleQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import SupplierSelect from "@/application/view/component/select/SupplierSelect.vue";
import {SystemFormats} from "@/application/common/const.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppIcon from "@/framework/component/AppIcon.vue";
import BulkOrderDetailLink from "@/application/view/component/bulk/BulkOrderDetailLink.vue";
import PurchaseContractDetailLink from "@/application/view/component/purchase/PurchaseContractDetailLink.vue";
import utils from "@/framework/util/Utils.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";

const scheduleGrid = useDataGrid<MaterialScheduleDto>();
const scheduleGridParams = useDataGridParams<MaterialScheduleQuery>({})


const formatMoney = (amount?: number, currency?: string) => {
  if (amount == null) return '-';
  return utils.formatter.money(amount, {currency: currency || 'CNY'});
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

querySchedule()
</script>

