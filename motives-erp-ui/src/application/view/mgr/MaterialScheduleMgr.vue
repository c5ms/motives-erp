<template>
  <app-page>
    <app-grid-view :grid="scheduleGrid" @query="querySchedule" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="供应商">
          <supplier-select v-model="scheduleGridParams.query.supplierId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="合同状态">
          <el-select v-model="scheduleGridParams.query.contracted" clearable placeholder="全部" style="width: 100%">
            <el-option label="已签合同" :value="true"/>
            <el-option label="未签合同" :value="false"/>
          </el-select>
        </app-grid-params-field>
      </template>

      <template #title>
        <app-icon :icon="ShoppingCart"/>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="querySchedule()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="querySchedule(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="scheduleGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column type="expand" width="50" v-slot="{row}">
            <div class="p-4 pl-12 bg-blue-50">
              <material-schedule-items :items="row.items" disabled :currency="row.currency"/>
            </div>
          </el-table-column>
          <el-table-column label="ID" prop="id" width="80" />
          <el-table-column label="物料分类" prop="materialCategory" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)"/>
          <el-table-column label="供应商" prop="supplier.shortName" width="120"/>
          <el-table-column label="订单编号" prop="salesOrder.no" width="120" v-slot="{row}">
            <sales-order-detail-link v-if="row.salesOrder?.no" :no="row.salesOrder.no"/>
          </el-table-column>
          <el-table-column label="客户订单号" width="150" v-slot="{row}">
            {{ row.salesOrder?.customerOrderNo || '-' }}{{ row.salesOrder?.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '' }}
          </el-table-column>
          <el-table-column label="款号" prop="salesOrder.styleNo" width="100"/>
          <el-table-column label="供应品名" min-width="200" v-slot="{row}">
            <span v-if="row.supplierMaterial">{{ row.supplierMaterial.name }}{{ row.supplierMaterial.supplierProductNo ? ` [${row.supplierMaterial.supplierProductNo}]` : '' }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="分采" width="60" align="center" v-slot="{row}">
            <app-tag :type="row.itemLevel ? 'success' : 'info'" size="small">{{ row.itemLevel ? '是' : '否' }}</app-tag>
          </el-table-column>
          <el-table-column label="采购数量" prop="quantity" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="交期" prop="deliveryDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="单价" prop="unitPrice" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="币种" prop="currency" width="80" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)"/>
          <el-table-column label="总金额" prop="totalAmount" width="120" align="right" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="合同状态" width="100" align="center" v-slot="{row}">
            <app-tag type="success" v-if="row.contracted">已签合同</app-tag>
            <app-tag type="warning" v-else>未签合同</app-tag>
          </el-table-column>
          <el-table-column label="合同编号" prop="contractNo" width="140" v-slot="{row}">
            <purchase-contract-detail-link v-if="row.contractId" :contract-id="row.contractId" :contract-no="row.contractNo"/>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script setup lang="ts">
import {ShoppingCart, Search, Undo} from "@icon-park/vue-next";
import materialScheduleApiV2 from '@/application/api/materialScheduleApiV2.ts';
import type MaterialScheduleDto from '@/application/model/dto/MaterialScheduleDto.ts';
import type {MaterialScheduleQuery} from '@/application/model/query/MaterialScheduleQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import SupplierSelect from "@/application/view/component/select/SupplierSelect.vue";
import {SystemFormats} from "@/application/common/const.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";
import AppIcon from "@/framework/component/AppIcon.vue";
import SalesOrderDetailLink from "@/application/view/component/order/SalesOrderDetailLink.vue";
import PurchaseContractDetailLink from "@/application/view/component/purchase-contract/PurchaseContractDetailLink.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import utils from "@/framework/util/Utils.ts";
import MaterialScheduleItems from "@/application/view/component/material-plan/MaterialScheduleItems.vue";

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
    const result = await materialScheduleApiV2.query(scheduleGridParams.query, scheduleGrid.pagination);
    scheduleGrid.updatePage(result)
  } finally {
    scheduleGrid.finishLoading();
  }
};

querySchedule()
</script>

