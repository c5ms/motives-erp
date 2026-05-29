<template>
  <app-page>
    <!-- 查询表单区 -->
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

    <!-- 统计汇总区 -->
    <div class="summary-section mb-6" v-loading="isLoading">
      <div class="flex gap-6">
        <el-statistic class="flex-1 bg-white rounded-lg shadow-sm p-4 text-center" title="总数量" :value="totalShipQuantity" :title-style="{ fontSize: '14px', color: '#6b7280' }" :value-style="{ fontSize: '24px', fontWeight: 'bold', color: '#1f2937' }">
          <template #formatter>{{ utils.formatter.number(totalShipQuantity, {digits: 0}) }}</template>
        </el-statistic>
        
        <el-statistic class="flex-1 bg-white rounded-lg shadow-sm p-4 text-center" title="$物料成本" :value="totalMaterialCostUsd" :title-style="{ fontSize: '14px', color: '#6b7280' }" :value-style="{ fontSize: '24px', fontWeight: 'bold', color: '#1f2937' }">
          <template #formatter>{{ utils.formatter.money(totalMaterialCostUsd, {currency: 'USD'}) }}</template>
        </el-statistic>
        
        <el-statistic class="flex-1 bg-white rounded-lg shadow-sm p-4 text-center" title="$加工费" :value="totalProcessingCostUsd" :title-style="{ fontSize: '14px', color: '#6b7280' }" :value-style="{ fontSize: '24px', fontWeight: 'bold', color: '#1f2937' }">
          <template #formatter>{{ utils.formatter.money(totalProcessingCostUsd, {currency: 'USD'}) }}</template>
        </el-statistic>
        
        <el-statistic class="flex-1 bg-white rounded-lg shadow-sm p-4 text-center" title="$成本合计" :value="totalCostUsd" :title-style="{ fontSize: '14px', color: '#6b7280' }" :value-style="{ fontSize: '24px', fontWeight: 'bold', color: '#1f2937' }">
          <template #formatter>{{ utils.formatter.money(totalCostUsd, {currency: 'USD'}) }}</template>
        </el-statistic>
        
        <el-statistic class="flex-1 bg-white rounded-lg shadow-sm p-4 text-center" title="$收汇合计" :value="totalForeignExchange" :title-style="{ fontSize: '14px', color: '#6b7280' }" :value-style="{ fontSize: '24px', fontWeight: 'bold', color: '#16a34a' }">
          <template #formatter>{{ utils.formatter.money(totalForeignExchange, {currency: 'USD'}) }}</template>
        </el-statistic>
        
        <el-statistic class="flex-1 bg-white rounded-lg shadow-sm p-4 text-center" title="$总利润" :value="totalProfit" :title-style="{ fontSize: '14px', color: '#6b7280' }" :value-style="{ fontSize: '24px', fontWeight: 'bold', color: totalProfit >= 0 ? '#16a34a' : '#dc2626' }">
          <template #formatter>{{ utils.formatter.money(totalProfit, {currency: 'USD'}) }}</template>
        </el-statistic>
      </div>
    </div>

    <!-- 明细表格区 -->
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
            <el-table-column label="汇率" width="150" align="center">
              <template #default="{row}">
                {{ formatExchangeRates(row) }}
              </template>
            </el-table-column>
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

        <el-table-column label="成本明细(美元)" align="center" header-cell-class-name="block-detail">
          <el-table-column v-for="company in companies" :key="company.id" :label="company.shortName || company.name" align="center">
            <el-table-column label="$面料" width="90" align="right">
              <template #default="{row}">{{ utils.formatter.money(getCompanyCost(row, company.id!, 'FABRIC_RAW')?.amountUsd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column v-if="company.region === 'DOMESTIC'" label="$面料毛利" width="90" align="right">
              <template #default="{row}">{{ utils.formatter.money(getCompanyCost(row, company.id!, 'FABRIC_MARKUP')?.amountUsd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="$辅料" width="90" align="right">
              <template #default="{row}">{{ utils.formatter.money(getCompanyCost(row, company.id!, 'ACCESSORY_RAW')?.amountUsd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column v-if="company.region === 'DOMESTIC'" label="$辅料毛利" width="90" align="right">
              <template #default="{row}">{{ utils.formatter.money(getCompanyCost(row, company.id!, 'ACCESSORY_MARKUP')?.amountUsd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="$加工费" width="90" align="right">
              <template #default="{row}">{{ utils.formatter.money(getCompanyCost(row, company.id!, 'PROCESSING_RAW')?.amountUsd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column v-if="company.region === 'DOMESTIC'" label="$加工费毛利" width="90" align="right">
              <template #default="{row}">{{ utils.formatter.money(getCompanyCost(row, company.id!, 'PROCESSING_MARKUP')?.amountUsd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="$成衣启运港杂" width="110" align="right">
              <template #default="{row}">{{ utils.formatter.money(getCompanyShippingCost(row, company.id!, 'BULK', 'ORIGIN_PORT_FEE') ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="$成衣目的港杂" width="110" align="right">
              <template #default="{row}">{{ utils.formatter.money(getCompanyShippingCost(row, company.id!, 'BULK', 'DEST_PORT_FEE') ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="$成衣运费" width="100" align="right">
              <template #default="{row}">{{ utils.formatter.money(getCompanyShippingCost(row, company.id!, 'BULK', 'FREIGHT') ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="$物料船务费" width="100" align="right">
              <template #default="{row}">{{ utils.formatter.money(getCompanyShippingCost(row, company.id!, 'MATERIAL') ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
          </el-table-column>
        </el-table-column>

        <el-table-column label="汇总" align="center" header-cell-class-name="block-summary">
          <el-table-column label="" align="center" header-cell-class-name="empty-header">
            <el-table-column label="$税金" prop="taxCostUsd" width="100" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.taxCostUsd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="$佣金1" prop="commissionCost1Usd" width="100" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.commissionCost1Usd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="$佣金2" prop="commissionCost2Usd" width="100" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.commissionCost2Usd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="$其他杂费" prop="otherCostUsd" width="100" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.otherCostUsd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="$成本合计" prop="totalCostUsd" width="120" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.totalCostUsd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="$收汇金额" prop="foreignExchangeAmountUsd" width="120" align="right">
              <template #default="{row}">{{ utils.formatter.money(row.foreignExchangeAmountUsd ?? 0, {currency: 'USD'}) }}</template>
            </el-table-column>
            <el-table-column label="$利润" prop="profitUsd" width="120" align="right">
              <template #default="{row}">
                <span :class="row.profitUsd >= 0 ? 'text-green-600' : 'text-red-600'">{{ utils.formatter.money(row.profitUsd ?? 0, {currency: 'USD'}) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="利润率%" prop="profitRate" width="90" align="right">
              <template #default="{row}">
                <span :class="row.profitRate >= 0 ? 'text-green-600' : 'text-red-600'">{{ row.profitRate?.toFixed(2) ?? '-' }}%</span>
              </template>
            </el-table-column>
          </el-table-column>
        </el-table-column>
      </el-table>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { RefreshLeft, Search } from '@element-plus/icons-vue'
import AppPage from '@/framework/layout/AppPage.vue'
import financialCostReportApi from '@/application/api/financialCostReportApi'
import type { FinancialCostReportItemDto, CompanyShippingCost } from '@/application/model/dto/FinancialCostReportItemDto'
import type { FinancialCostReportQuery } from '@/application/model/query/FinancialCostReportQuery'
import type { CompanyDto } from '@/application/model/dto/CompanyDto'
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
const reportItems = ref<FinancialCostReportItemDto[]>([])
const companies = ref<CompanyDto[]>([])

const summaryData = ref({
  totalShipQuantity: 0,
  totalMaterialCostUsd: 0,
  totalProcessingCostUsd: 0,
  totalShippingCostUsd: 0,
  totalCostUsd: 0,
  totalForeignExchange: 0,
  totalProfit: 0,
})

const totalShipQuantity = computed(() => summaryData.value.totalShipQuantity)
const totalMaterialCostUsd = computed(() => summaryData.value.totalMaterialCostUsd)
const totalProcessingCostUsd = computed(() => summaryData.value.totalProcessingCostUsd)
const totalShippingCostUsd = computed(() => summaryData.value.totalShippingCostUsd)
const totalCostUsd = computed(() => summaryData.value.totalCostUsd)
const totalForeignExchange = computed(() => summaryData.value.totalForeignExchange)
const totalProfit = computed(() => summaryData.value.totalProfit)

const query = async () => {
  isLoading.value = true
  try {
    const result = await financialCostReportApi.query(queryParams.value)
    reportItems.value = result.items ?? []
    companies.value = result.companies ?? []
    summaryData.value = {
      totalShipQuantity: result.totalShipQuantity ?? 0,
      totalMaterialCostUsd: result.totalMaterialCostUsd ?? 0,
      totalProcessingCostUsd: result.totalProcessingCostUsd ?? 0,
      totalShippingCostUsd: result.totalShippingCostUsd ?? 0,
      totalCostUsd: result.totalCostUsd ?? 0,
      totalForeignExchange: result.totalForeignExchange ?? 0,
      totalProfit: result.totalProfit ?? 0,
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

const getCompanyCost = (row: FinancialCostReportItemDto, companyId: number, costType: string) => {
  return row.companyShippingCosts?.find((c: CompanyShippingCost) => c.companyId === companyId && c.feeTypeCate === costType)
}

const roundMoney = (n: number): number => Math.round(Number(n) * 100) / 100;

const getCompanyShippingCost = (row: FinancialCostReportItemDto, companyId: number, goodType: string, feeTypeCate?: string) => {
  if (feeTypeCate) {
    return row.companyShippingCosts?.find(c => c.companyId === companyId && c.goodType === goodType && c.feeTypeCate === feeTypeCate)?.amountUsd
  }
  return row.companyShippingCosts?.filter(c => c.companyId === companyId && c.goodType === goodType).reduce((sum, c) => sum + roundMoney(c.amountUsd ?? 0), 0)
}

const formatExchangeRates = (row: FinancialCostReportItemDto) => {
  if (!row.exchangeRates?.length) return '-'
  return row.exchangeRates.map(e => `${e.currency}=${e.rate?.toFixed(4)}`).join(', ')
}

const handleOpenCost = (row: FinancialCostReportItemDto) => {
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

.el-table :deep(th.block-detail) {
  background-color: #fdf6ec !important;
  border-bottom: 2px solid #fa8c16 !important;
}

.el-table :deep(th.block-summary) {
  background-color: #f4f4f5 !important;
  border-bottom: 2px solid #909399 !important;
}
</style>