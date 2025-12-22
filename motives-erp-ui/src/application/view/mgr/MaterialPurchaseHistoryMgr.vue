<template>
  <app-page>
    <app-grid-view :grid="historyGrid" @query="queryHistory" query-form-label-width="6em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="供应商">
          <supplier-select v-model="historyGridParams.query.supplierId" clearable placeholder="请选择供应商"/>
        </app-grid-params-field>
        <app-grid-params-field label="供应商物料">
          <el-input v-model.trim="historyGridParams.query.supplierMaterialId" clearable placeholder="请输入供应商物料ID"/>
        </app-grid-params-field>
        <app-grid-params-field label="销售订单">
          <el-input v-model.trim="historyGridParams.query.salesOrderId" clearable placeholder="请输入销售订单ID"/>
        </app-grid-params-field>
        <app-grid-params-field label="采购单">
          <el-input v-model.trim="historyGridParams.query.materialPurchaseOrderId" clearable placeholder="请输入采购单ID"/>
        </app-grid-params-field>
        <app-grid-params-field label="日期范围">
          <app-date-range picker-type="daterange" v-model:start="historyGridParams.query.startDate" v-model:end="historyGridParams.query.endDate"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <div class="space-x-1 justify-center items-center">
          <app-icon :icon="History"/>
          <span>物料采购历史</span>
        </div>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryHistory()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryHistory(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="historyGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="采购日期" prop="purchaseDate" width="110" align="center" :formatter="appGridFormatter.date(SystemFormats.date)" fixed="left"/>
          <el-table-column label="采购单" prop="materialPurchaseOrder.no" width="120" v-slot="{row}">
            <span v-if="row.materialPurchaseOrder?.no">{{ row.materialPurchaseOrder.no }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="合同编号" prop="contractNo" width="150" v-slot="{row}">
            <span v-if="row.contractNo">{{ row.contractNo }}</span>
            <span v-else-if="row.customContractNo" class="text-gray-500">{{ row.customContractNo }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="供应商" prop="supplier.name" width="150" v-slot="{row}">
            <div v-if="row.supplier">
              <div>{{ row.supplier.name }}</div>
              <div v-if="row.supplier.shortName" class="text-xs text-gray-500">{{ row.supplier.shortName }}</div>
            </div>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="供应商物料" prop="supplierMaterial.name" width="200" v-slot="{row}">
            <div v-if="row.supplierMaterial">
              <div>{{ row.supplierMaterial.name }}</div>
              <div v-if="row.supplierMaterial.supplierProductNo" class="text-xs text-gray-500">供应商产品号: {{ row.supplierMaterial.supplierProductNo }}</div>
              <div v-if="row.supplierMaterial.internalProductNo" class="text-xs text-gray-500">内部产品号: {{ row.supplierMaterial.internalProductNo }}</div>
            </div>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="销售订单" prop="salesOrder.no" width="150" v-slot="{row}">
            <div v-if="row.salesOrder">
              <div>订单号: {{ row.salesOrder.no || '-' }}</div>
              <div v-if="row.salesOrder.customerOrderNo" class="text-xs text-gray-500">客户订单号: {{ row.salesOrder.customerOrderNo }}</div>
              <div v-if="row.salesOrder.styleNo" class="text-xs text-gray-500">款号: {{ row.salesOrder.styleNo }}</div>
            </div>
            <span v-else-if="row.salesOrderId" class="text-gray-400">ID: {{ row.salesOrderId }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="订单项" prop="salesOrderItem.color" width="120" v-slot="{row}">
            <div v-if="row.salesOrderItem">
              <div v-if="row.salesOrderItem.color">颜色: {{ row.salesOrderItem.color }}</div>
              <div v-if="row.salesOrderItem.size">尺码: {{ row.salesOrderItem.size }}</div>
              <div v-if="row.salesOrderItem.totalQuantity" class="text-xs text-gray-500">数量: {{ row.salesOrderItem.totalQuantity }}</div>
            </div>
            <span v-else-if="row.salesOrderItemId" class="text-gray-400">ID: {{ row.salesOrderItemId }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="采购类型" prop="purchaseType" width="120" align="center" :formatter="appGridFormatter.dict(SysDictionary.PurchaseType)"/>
          <el-table-column label="采购目的" prop="purpose" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.PurchasePurpose)"/>
          <el-table-column label="采购数量" prop="quantity" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="单价" prop="unitPrice" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="币种" prop="currency" width="80" align="center" :formatter="appGridFormatter.dict(bizDictionary.Currency)"/>
          <el-table-column label="总金额" width="120" align="right" v-slot="{row}">
            <span v-if="row.quantity && row.unitPrice">{{ (row.quantity * row.unitPrice).toFixed(2) }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script setup lang="ts">
import {onMounted} from "vue";
import {History, Search, Undo} from "@icon-park/vue-next";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import AppIcon from "@/framework/component/AppIcon.vue";
import AppDateRange from "@/framework/component/AppDateRange.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import materialPurchaseHistoryApi from "@/application/api/materialPurchaseHistoryApi.ts";
import type MaterialPurchaseHistoryDto from "@/application/model/dto/MaterialPurchaseHistoryDto.ts";
import type MaterialPurchaseHistoryQuery from "@/application/model/query/MaterialPurchaseHistoryQuery.ts";
import {SystemFormats} from "@/application/common/const.ts";
import SupplierSelect from "@/application/view/component/select/SupplierSelect.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";

const getCurrentYearRange = () => {
  const now = new Date();
  const yearStart = new Date(now.getFullYear(), 0, 1);
  const yearEnd = new Date(now.getFullYear(), 11, 31);
  return {
    startDate: yearStart.toISOString().split('T')[0],
    endDate: yearEnd.toISOString().split('T')[0]
  };
};

const historyGrid = useDataGrid<MaterialPurchaseHistoryDto>();
const historyGridParams = useDataGridParams<MaterialPurchaseHistoryQuery>(getCurrentYearRange())

const queryHistory = async (reset: boolean = false) => {
  try {
    if (reset) {
      historyGridParams.reset();
      Object.assign(historyGridParams.query, getCurrentYearRange());
    }
    historyGrid.startLoading();
    const result = await materialPurchaseHistoryApi.query(historyGridParams.query, historyGrid.pagination);
    historyGrid.updatePage(result)
  } finally {
    historyGrid.finishLoading();
  }
};

onMounted(() => queryHistory())
</script>
