<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="params.query.customerId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="款号">
          <style-select-v2 v-model="params.query.styleId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="成本单号">
          <el-input v-model="params.query.costNo" clearable placeholder="模糊搜索"/>
        </app-grid-param>
        <app-grid-param label="船期">
          <el-date-picker v-model="params.query.shipDateStart" clearable placeholder="开始日期" type="date" value-format="YYYY-MM-DD"/>
        </app-grid-param>
        <app-grid-param label="至">
          <el-date-picker v-model="params.query.shipDateEnd" clearable placeholder="结束日期" type="date" value-format="YYYY-MM-DD"/>
        </app-grid-param>
        <app-grid-param label="发票号">
          <el-input v-model="params.query.invoiceNo" clearable placeholder="模糊搜索"/>
        </app-grid-param>
        <app-grid-param label="订单PO">
          <el-input v-model="params.query.orderPo" clearable placeholder="模糊搜索"/>
        </app-grid-param>
      </template>

      <template #title>
        <span class="text-lg font-bold">走货成本统计报表</span>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <div class="mb-4 p-4 bg-gray-50 rounded">
          <div class="grid grid-cols-6 gap-4 text-center">
            <div>
              <div class="text-gray-500 text-sm">总数量</div>
              <div class="text-xl font-bold text-gray-800">{{ utils.formatter.number(totalShipQuantity, {digits: 0}) }}</div>
            </div>
            <div>
              <div class="text-gray-500 text-sm">$物料成本</div>
              <div class="text-xl font-bold text-gray-800">{{ utils.formatter.money(totalMaterialCostUsd, {currency: 'USD'}) }}</div>
            </div>
            <div>
              <div class="text-gray-500 text-sm">$加工费</div>
              <div class="text-xl font-bold text-gray-800">{{ utils.formatter.money(totalProcessingCostUsd, {currency: 'USD'}) }}</div>
            </div>
            <div>
              <div class="text-gray-500 text-sm">$成本合计</div>
              <div class="text-xl font-bold text-gray-800">{{ utils.formatter.money(totalCostUsd, {currency: 'USD'}) }}</div>
            </div>
            <div>
              <div class="text-gray-500 text-sm">$收汇合计</div>
              <div class="text-xl font-bold text-green-600">{{ utils.formatter.money(totalForeignExchange, {currency: 'USD'}) }}</div>
            </div>
            <div>
              <div class="text-gray-500 text-sm">$总利润</div>
              <div class="text-xl font-bold" :class="totalProfit >= 0 ? 'text-green-600' : 'text-red-600'">{{ utils.formatter.money(totalProfit, {currency: 'USD'}) }}</div>
            </div>
          </div>
        </div>

        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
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
                 <template #default="{row}">{{ utils.formatter.money(getCompanyCost(row, company.id!, 'FABRIC')?.amountUsd ?? 0, {currency: 'USD'}) }}</template>
               </el-table-column>
               <el-table-column label="$辅料" width="90" align="right">
                 <template #default="{row}">{{ utils.formatter.money(getCompanyCost(row, company.id!, 'ACCESSORY')?.amountUsd ?? 0, {currency: 'USD'}) }}</template>
               </el-table-column>
               <el-table-column label="$加工费" width="90" align="right">
                 <template #default="{row}">{{ utils.formatter.money(getCompanyCost(row, company.id!, 'PROCESSING')?.amountUsd ?? 0, {currency: 'USD'}) }}</template>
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
              <el-table-column label="$佣金成本1" prop="commissionCost1Usd" width="100" align="right">
                <template #default="{row}">{{ utils.formatter.money(row.commissionCost1Usd ?? 0, {currency: 'USD'}) }}</template>
              </el-table-column>
              <el-table-column label="$佣金成本2" prop="commissionCost2Usd" width="100" align="right">
                <template #default="{row}">{{ utils.formatter.money(row.commissionCost2Usd ?? 0, {currency: 'USD'}) }}</template>
              </el-table-column>
              <el-table-column label="$其他费用" prop="otherCostUsd" width="100" align="right">
                <template #default="{row}">{{ utils.formatter.money(row.otherCostUsd ?? 0, {currency: 'USD'}) }}</template>
              </el-table-column>
              <el-table-column label="$成本合计" prop="totalCostUsd" width="110" align="right">
                <template #default="{row}">{{ utils.formatter.money(row.totalCostUsd, {currency: 'USD'}) }}</template>
              </el-table-column>
              <el-table-column label="$收汇合计" prop="foreignExchangeAmountUsd" width="110" align="right">
                <template #default="{row}">{{ utils.formatter.money(row.foreignExchangeAmountUsd, {currency: 'USD'}) }}</template>
              </el-table-column>
              <el-table-column label="$利润" prop="profitUsd" width="100" align="right">
                <template #default="{row}">
                  <span :class="row.profitUsd >= 0 ? 'text-green-600' : 'text-red-600'">{{ utils.formatter.money(row.profitUsd, {currency: 'USD'}) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="利润率(%)" prop="profitRate" width="100" align="right">
                <template #default="{row}">
                  <span :class="row.profitRate >= 0 ? 'text-green-600' : 'text-red-600'">{{ utils.formatter.number(row.profitRate, {digits: 2}) }}</span>
                </template>
              </el-table-column>
            </el-table-column>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { RefreshLeft, Search } from '@element-plus/icons-vue'
import AppPage from '@/framework/layout/AppPage.vue'
import AppGridView from '@/framework/component/AppGridView.vue'
import AppGridParam from '@/framework/component/AppGridParam.vue'
import useDataGrid from '@/framework/util/useDataGrid'
import useDataGridParams from '@/framework/util/useDataGridParams'
import Notifier from '@/framework/util/Notifier'
import appGridFormatter from '@/framework/component/AppGridFormatter'
import utils from '@/framework/util/Utils'
import { SystemConsts } from '@/application/common/SystemConsts'
import { SystemPages } from '@/application/common/SystemPages'
import bulkShipmentCostApi from '@/application/api/bulkShipmentCostApi'
import type { BulkShipmentCostSummaryItemDto } from '@/application/model/dto/BulkShipmentCostSummaryItemDto'
import type { BulkShipmentCostSummaryQuery } from '@/application/model/query/BulkShipmentCostSummaryQuery'
import type { CompanyDto } from '@/application/model/dto/CompanyDto'
import type { BulkShipmentCompanyShippingCostDto, ShipmentCostFeeType, GoodType } from '@/application/model/dto/BulkShipmentCompanyShippingCostDto'
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue'
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue'
import BulkBudgetLink from '@/application/view/support/link/BulkBudgetLink.vue'

const router = useRouter()
const grid = useDataGrid<BulkShipmentCostSummaryItemDto>()
const params = useDataGridParams<BulkShipmentCostSummaryQuery>({})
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

const getCompanyCost = (row: BulkShipmentCostSummaryItemDto, companyId: number, costType: string) => {
  return row.companyShippingCosts?.find((c: BulkShipmentCompanyShippingCostDto) => c.companyId === companyId && c.costType === costType)
}

const getCompanyShippingCost = (row: BulkShipmentCostSummaryItemDto, companyId: number, goodType: GoodType, feeTypeCate?: ShipmentCostFeeType) => {
  if (feeTypeCate) {
    return row.companyShippingCosts?.find(c => c.companyId === companyId && c.goodType === goodType && c.feeTypeCate === feeTypeCate)?.amountUsd
  }
  return row.companyShippingCosts?.filter(c => c.companyId === companyId && c.goodType === goodType).reduce((sum, c) => sum + (c.amountUsd ?? 0), 0)
}

const formatExchangeRates = (row: BulkShipmentCostSummaryItemDto) => {
  if (!row.exchangeRates?.length) return '-'
  return row.exchangeRates.map(e => `${e.currency}=${e.rate?.toFixed(4)}`).join(', ')
}

const handleOpenCost = (row: BulkShipmentCostSummaryItemDto) => {
  if (row.costId) {
    router.push({ name: SystemPages.bulk_shipment_cost_mgr, query: { id: row.costId } })
  }
}

const query = async (reset = false) => {
  try {
    if (reset) params.reset()
    grid.startLoading()
    const result = await bulkShipmentCostApi.querySummary(params.query, grid.pagination)
    const page = result.page
    grid.queryResult.items = page?.content ?? []
    grid.queryResult.total = page?.totalElements ?? 0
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
    Notifier.messageError((error as Error).message || '查询失败')
  } finally {
    grid.finishLoading()
  }
}

const totalShipQuantity = computed(() => summaryData.value.totalShipQuantity)
const totalMaterialCostUsd = computed(() => summaryData.value.totalMaterialCostUsd)
const totalProcessingCostUsd = computed(() => summaryData.value.totalProcessingCostUsd)
const totalShippingCostUsd = computed(() => summaryData.value.totalShippingCostUsd)
const totalCostUsd = computed(() => summaryData.value.totalCostUsd)
const totalForeignExchange = computed(() => summaryData.value.totalForeignExchange)
const totalProfit = computed(() => summaryData.value.totalProfit)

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
