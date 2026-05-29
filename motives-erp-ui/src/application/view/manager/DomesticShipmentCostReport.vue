<template>
  <app-page>
    <div class="query-section bg-white rounded-lg border border-gray-200 p-5 mb-6">
      <div class="flex flex-wrap items-end gap-4 mb-4">
        <div class="flex items-center gap-2">
          <label class="text-sm text-gray-600 w-12">客户</label>
          <customer-select-v2 v-model="queryParams.customerId" clearable placeholder="全部" class="w-40"/>
        </div>
        <div class="flex items-center gap-2">
          <label class="text-sm text-gray-600 w-12">款号</label>
          <style-select-v2 v-model="queryParams.styleId" clearable placeholder="全部" class="w-40"/>
        </div>
        <div class="flex items-center gap-2">
          <label class="text-sm text-gray-600 w-20">成本单号</label>
          <el-input v-model="queryParams.costNo" clearable placeholder="模糊搜索" class="w-40"/>
        </div>
        <div class="flex items-center gap-2">
          <label class="text-sm text-gray-600 w-12">船期</label>
          <el-date-picker v-model="queryParams.shipDateStart" clearable placeholder="开始日期" type="date" value-format="YYYY-MM-DD" class="w-44"/>
          <span class="text-gray-400 text-sm">至</span>
          <el-date-picker v-model="queryParams.shipDateEnd" clearable placeholder="结束日期" type="date" value-format="YYYY-MM-DD" class="w-44"/>
        </div>
        <div class="flex items-center gap-2">
          <label class="text-sm text-gray-600 w-16">发票号</label>
          <el-input v-model="queryParams.invoiceNo" clearable placeholder="模糊搜索" class="w-40"/>
        </div>
        <div class="flex items-center gap-2">
          <label class="text-sm text-gray-600 w-20">订单PO</label>
          <el-input v-model="queryParams.orderPo" clearable placeholder="模糊搜索" class="w-40"/>
        </div>
      </div>
      <div class="flex gap-2">
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" @click="resetQuery()">重置</el-button>
      </div>
    </div>

    <div class="summary-section mb-6" v-loading="isLoading">
      <div class="flex gap-6">
        <el-statistic class="flex-1 bg-white rounded-lg shadow-sm p-4 text-center" title="总数量" :value="summaryData.totalShipQuantity" :title-style="{ fontSize: '14px', color: '#6b7280' }" :value-style="{ fontSize: '24px', fontWeight: 'bold', color: '#1f2937' }">
          <template #formatter>{{ utils.formatter.number(summaryData.totalShipQuantity, {digits: 0}) }}</template>
        </el-statistic>
        <el-statistic class="flex-1 bg-white rounded-lg shadow-sm p-4 text-center" title="￥面料成本" :value="summaryData.totalFabricCostRmb" :title-style="{ fontSize: '14px', color: '#6b7280' }" :value-style="{ fontSize: '24px', fontWeight: 'bold', color: '#1f2937' }">
          <template #formatter>{{ utils.formatter.money(summaryData.totalFabricCostRmb, {currency: 'CNY'}) }}</template>
        </el-statistic>
        <el-statistic class="flex-1 bg-white rounded-lg shadow-sm p-4 text-center" title="￥辅料成本" :value="summaryData.totalAccessoryCostRmb" :title-style="{ fontSize: '14px', color: '#6b7280' }" :value-style="{ fontSize: '24px', fontWeight: 'bold', color: '#1f2937' }">
          <template #formatter>{{ utils.formatter.money(summaryData.totalAccessoryCostRmb, {currency: 'CNY'}) }}</template>
        </el-statistic>
        <el-statistic class="flex-1 bg-white rounded-lg shadow-sm p-4 text-center" title="￥加工费" :value="summaryData.totalProcessingCostRmb" :title-style="{ fontSize: '14px', color: '#6b7280' }" :value-style="{ fontSize: '24px', fontWeight: 'bold', color: '#1f2937' }">
          <template #formatter>{{ utils.formatter.money(summaryData.totalProcessingCostRmb, {currency: 'CNY'}) }}</template>
        </el-statistic>
        <el-statistic class="flex-1 bg-white rounded-lg shadow-sm p-4 text-center" title="￥港杂费" :value="summaryData.totalPortFeeRmb" :title-style="{ fontSize: '14px', color: '#6b7280' }" :value-style="{ fontSize: '24px', fontWeight: 'bold', color: '#1f2937' }">
          <template #formatter>{{ utils.formatter.money(summaryData.totalPortFeeRmb, {currency: 'CNY'}) }}</template>
        </el-statistic>
        <el-statistic class="flex-1 bg-white rounded-lg shadow-sm p-4 text-center" title="￥运输费" :value="summaryData.totalTransportFeeRmb" :title-style="{ fontSize: '14px', color: '#6b7280' }" :value-style="{ fontSize: '24px', fontWeight: 'bold', color: '#1f2937' }">
          <template #formatter>{{ utils.formatter.money(summaryData.totalTransportFeeRmb, {currency: 'CNY'}) }}</template>
        </el-statistic>
        <el-statistic class="flex-1 bg-white rounded-lg shadow-sm p-4 text-center" title="￥国内成本合计" :value="summaryData.totalDomesticCostRmb" :title-style="{ fontSize: '14px', color: '#6b7280' }" :value-style="{ fontSize: '24px', fontWeight: 'bold', color: '#1f2937' }">
          <template #formatter>{{ utils.formatter.money(summaryData.totalDomesticCostRmb, {currency: 'CNY'}) }}</template>
        </el-statistic>
      </div>
    </div>

    <div class="detail-section bg-white rounded-lg border border-gray-200 p-4 flex-1 overflow-hidden" v-loading="isLoading">
      <el-table :data="reportItems" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip size="small">
        <el-table-column label="基础资料" align="center" header-cell-class-name="block-base">
          <el-table-column label="" align="center" header-cell-class-name="empty-header">
            <el-table-column label="成本单编号" prop="costNo" width="120" :formatter="appGridFormatter.link(handleOpenCost)"/>
            <el-table-column label="预算单号" width="120" v-slot="{row}">
              <bulk-budget-link v-if="row.budgetId" :id="row.budgetId" :display="row.budgetNo"/>
              <span v-else>-</span>
            </el-table-column>
            <el-table-column label="部门" prop="costCreateByDeptName" width="100" fixed="left"/>
            <el-table-column label="创建人" prop="costCreateByName" width="80"/>
            <el-table-column label="走货往来账户" prop="settlementCompanyName" width="100"/>
            <el-table-column label="客户" prop="customerShortName" width="100"/>
            <el-table-column label="出口发票号" prop="invoiceNo" width="140"/>
            <el-table-column label="款号" prop="styleNo" width="100"/>
            <el-table-column label="订单PO号" prop="orderPo" width="120"/>
            <el-table-column label="船期" prop="shipDate" width="100" align="center" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
            <el-table-column label="海关手册号" prop="emlHead" width="120"/>
            <el-table-column label="加工厂" prop="factoryName" width="100"/>
            <el-table-column label="数量" prop="shipQuantity" width="80" align="right" :formatter="appGridFormatter.number(0)"/>
            <el-table-column label="汇率" width="150" align="center" prop="exchangeRates"/>
          </el-table-column>
        </el-table-column>

        <el-table-column label="国内走货成本" align="center" header-cell-class-name="block-cost">
          <el-table-column label="物料费(不含税)" align="center">
            <el-table-column label="$面料成本" prop="fabricCostUsd" width="100" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.fabricCostUsd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="$辅料成本" prop="accessoryCostUsd" width="100" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.accessoryCostUsd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="￥面料成本" prop="fabricCostRmb" width="100" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.fabricCostRmb ?? 0, {currency: 'CNY'}) }}</template>
            </el-table-column>
            <el-table-column label="￥辅料成本" prop="accessoryCostRmb" width="100" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.accessoryCostRmb ?? 0, {currency: 'CNY'}) }}</template>
            </el-table-column>
          </el-table-column>
          <el-table-column label="加工费" align="center">
            <el-table-column label="￥去税加工费" prop="processingCostRmbWithoutTax" width="110" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.processingCostRmbWithoutTax ?? 0, {currency: 'CNY'}) }}</template>
            </el-table-column>
            <el-table-column label="￥含税加工费" prop="processingCostRmbWithTax" width="110" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.processingCostRmbWithTax ?? 0, {currency: 'CNY'}) }}</template>
            </el-table-column>
          </el-table-column>
          <el-table-column label="运输费（含税）" align="center">
            <el-table-column label="￥港杂费" prop="portFeeRmb" width="100" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.portFeeRmb ?? 0, {currency: 'CNY'}) }}</template>
            </el-table-column>
            <el-table-column label="￥运输费" prop="transportFeeRmb" width="100" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.transportFeeRmb ?? 0, {currency: 'CNY'}) }}</template>
            </el-table-column>
          </el-table-column>
          <el-table-column label="合计" align="center">
            <el-table-column label="￥国内成本合计" prop="domesticCostRmb" width="120" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.domesticCostRmb, {currency: 'CNY'}) }}</template>
            </el-table-column>
            <el-table-column label="$国外成本合计" prop="domesticCostUsd" width="120" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.domesticCostUsd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
          </el-table-column>
        </el-table-column>
      </el-table>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { RefreshLeft, Search } from '@element-plus/icons-vue'
import AppPage from '@/framework/layout/AppPage.vue'
import domesticShipmentCostReportApi from '@/application/api/domesticShipmentCostReportApi'
import type { DomesticShipmentCostReportItemDto } from '@/application/model/dto/DomesticShipmentCostReportItemDto'
import type { FinancialCostReportQuery } from '@/application/model/query/FinancialCostReportQuery'
import { SystemPages } from '@/application/common/SystemPages'
import utils from '@/framework/util/Utils'
import appGridFormatter from '@/framework/component/AppGridFormatter'
import { SystemConsts } from '@/application/common/SystemConsts'
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue'
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue'
import BulkBudgetLink from '@/application/view/support/link/BulkBudgetLink.vue'

const router = useRouter()

const queryParams = ref<FinancialCostReportQuery>({
  customerId: undefined,
  styleId: undefined,
  shipDateStart: undefined,
  shipDateEnd: undefined,
  costNo: undefined,
  invoiceNo: undefined,
  orderPo: undefined,
})

const isLoading = ref(false)
const reportItems = ref<DomesticShipmentCostReportItemDto[]>([])

const summaryData = ref({
  totalShipQuantity: 0,
  totalFabricCostRmb: 0,
  totalAccessoryCostRmb: 0,
  totalProcessingCostRmb: 0,
  totalPortFeeRmb: 0,
  totalTransportFeeRmb: 0,
  totalDomesticCostRmb: 0,
})

const query = async () => {
  isLoading.value = true
  try {
    const result = await domesticShipmentCostReportApi.query(queryParams.value)
    reportItems.value = result.items ?? []
    summaryData.value = {
      totalShipQuantity: result.totalShipQuantity ?? 0,
      totalFabricCostRmb: result.totalFabricCostRmb ?? 0,
      totalAccessoryCostRmb: result.totalAccessoryCostRmb ?? 0,
      totalProcessingCostRmb: result.totalProcessingCostRmb ?? 0,
      totalPortFeeRmb: result.totalPortFeeRmb ?? 0,
      totalTransportFeeRmb: result.totalTransportFeeRmb ?? 0,
      totalDomesticCostRmb: result.totalDomesticCostRmb ?? 0,
    }
  } catch (error) {
    console.error(error)
  } finally {
    isLoading.value = false
  }
}

const resetQuery = () => {
  queryParams.value = {
    customerId: undefined,
    styleId: undefined,
    shipDateStart: undefined,
    shipDateEnd: undefined,
    costNo: undefined,
    invoiceNo: undefined,
    orderPo: undefined,
  }
  query()
}

const handleOpenCost = (row: DomesticShipmentCostReportItemDto) => {
  if (row.shipmentCostId) {
    router.push({ name: SystemPages.bulk_shipment_cost_mgr, query: { id: row.shipmentCostId } })
  }
}

onMounted(query)
</script>

<style scoped>
.el-table :deep(th.empty-header) {
  border-bottom: none;
}
.el-table :deep(th.empty-header .cell) {
  display: none;
}
.el-table :deep(th.block-base) {
  background-color: #e6f4ff !important;
  border-bottom: 2px solid #1890ff !important;
}
.el-table :deep(th.block-cost) {
  background-color: #f0f9eb !important;
  border-bottom: 2px solid #52c41a !important;
}
</style>