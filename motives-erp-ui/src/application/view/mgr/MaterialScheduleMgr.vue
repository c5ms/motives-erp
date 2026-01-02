<template>
  <app-page>
    <app-grid-view :grid="scheduleGrid" pagination query-form-label-width="5em" show-query-form @query="querySchedule">

      <template #form>
        <app-grid-params-field label="供应商">
          <supplier-select v-model="scheduleGridParams.query.supplierId" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <app-icon :icon="ShoppingCart"/>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="querySchedule()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="querySchedule(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="scheduleGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="ID" prop="id" width="60"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)" align="center" label="物料分类" prop="materialCategory" width="100"/>
          <el-table-column label="供应商" prop="supplier.shortName" width="120"/>
          <el-table-column v-slot="{row}" label="订单编号" prop="bulkOrder.no" width="120">
            <bulk-order-detail-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="客户订单号" width="150">
            {{ row.bulkOrder?.customerOrderNo || '-' }}{{ row.bulkOrder?.customerOrderItemNo ? '-' + row.bulkOrder.customerOrderItemNo : '' }}
          </el-table-column>
          <el-table-column label="款号" prop="bulkOrder.styleNo" width="100"/>
          <el-table-column v-slot="{row}" label="供应品名" min-width="200">
            <span v-if="row.supplierMaterial">{{ row.supplierMaterial.name }}{{ row.supplierMaterial.supplierProductNo ? ` [${row.supplierMaterial.supplierProductNo}]` : '' }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column v-slot="{row}" align="center" label="分采" width="60">
            <app-tag :type="row.itemLevel ? 'success' : 'info'" size="small">{{ row.itemLevel ? '是' : '否' }}</app-tag>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="采购数量" prop="quantity" width="100"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="交期" prop="deliveryDate" width="100"/>
          <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="单价" prop="unitPrice" width="100"/>
          <el-table-column :formatter="appGridFormatter.dict(BizDictionary.Currency)" align="center" label="币种" prop="currency" width="80"/>
          <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="总金额" prop="totalAmount" width="100"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.MaterialScheduleStatus)" align="center" label="状态" prop="status" width="100"/>
          <el-table-column v-slot="{row}" label="合同编号" prop="contract.no" width="140">
            <purchase-contract-detail-link v-if="row.contractId" :contract-id="row.contractId" :contract-no="row.contract?.no"/>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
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
import BulkOrderDetailLink from "@/application/view/component/bulk/BulkOrderDetailLink.vue";
import PurchaseContractDetailLink from "@/application/view/component/purchase/PurchaseContractDetailLink.vue";
import utils from "@/framework/util/Utils.ts";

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

