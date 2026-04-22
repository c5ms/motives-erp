<template>
  <app-page>
    <app-grid-view :grid="ledgerGrid"
      pagination
      query-form-label-width="5em"
      show-query-form
      @query="queryLedger">
      <template #form>
        <app-grid-param label="物料">
          <material-select-v2 v-model="ledgerGridParams.query.materialId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="ledgerGridParams.query.supplierId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="ledgerGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="工厂">
          <factory-select-v2 v-model="ledgerGridParams.query.factoryId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="公司主体">
          <company-select-v2 v-model="ledgerGridParams.query.buyerId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="是否国外">
          <el-select v-model="ledgerGridParams.query.isOverseas" clearable placeholder="全部">
            <el-option :value="true" label="是"/>
            <el-option :value="false" label="否"/>
          </el-select>
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="House"/>
          <span>物料台账</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryLedger()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryLedger(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="ledgerGrid.rows" border height="100%" highlight-current-row row-key="id">
          <el-table-column label="订单号" prop="bulkOrder.no" width="120"/>
          <el-table-column label="合同编号" prop="contract.no" width="120"/>
          <el-table-column label="PO号" prop="bulkOrder.po" width="100"/>
          <el-table-column label="款号" prop="style.styleNo" width="120"/>
          <el-table-column label="供应商" prop="supplier.shortName" width="120"/>
          <el-table-column label="客户" prop="customer.shortName" width="100"/>
          <el-table-column label="加工厂" prop="factory.shortName" width="120"/>
          <el-table-column label="公司主体" prop="buyer.name" width="120"/>
          <el-table-column label="是否国外" prop="isOverseas" width="80" align="center">
            <template #default="{row}">
              <el-tag v-if="row.isOverseas" type="success" size="small">是</el-tag>
              <el-tag v-else type="info" size="small">否</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="供应商品号" prop="material.supplierArticle" width="150"/>
          <el-table-column label="开票品名" prop="material.invoiceName" width="200"/>
          <el-table-column label="合同单价" prop="contractUnitPrice" width="100" align="right"
            :formatter="appGridFormatter.moneyFromRow((row: MaterialLedgerDto) => row.currency, 2)"/>
          <el-table-column label="结算单价" prop="settledUnitPrice" width="100" align="right"
            :formatter="appGridFormatter.moneyFromRow((row: MaterialLedgerDto) => row.currency, 2)"/>
          <el-table-column label="开票单价" prop="invoiceUnitPrice" width="100" align="right"
            :formatter="appGridFormatter.moneyFromRow((row: MaterialLedgerDto) => row.currency, 2)"/>
          <el-table-column label="加价后单价" width="100" align="right">
            <template #default="{row}">
              <span v-if="row.isOverseas && row.adjustedUnitPrice">{{ utils.formatter.money(row.adjustedUnitPrice, {currency: row.currency, digits: 2}) }}</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="加价率" width="80" align="right">
            <template #default="{row}">
              <span v-if="row.isOverseas && row.markupCoefficient">{{ (row.markupCoefficient * 100).toFixed(2) }}%</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="出口单价" width="100" align="right">
            <template #default="{row}">
              <span v-if="row.isOverseas && row.adjustedUnitPrice">{{ utils.formatter.money(row.adjustedUnitPrice, {currency: row.currency, digits: 2}) }}</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="入库时间" prop="businessDate" width="100"/>
          <el-table-column label="入账数量" width="100" align="right">
            <template #default="{row}">
              <span class="text-green-600 font-semibold">{{ utils.formatter.number(row.inQty, {digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="入账金额" width="120" align="right">
            <template #default="{row}">
              <span class="text-green-600 font-semibold">{{ utils.formatter.money(row.inAmount, {currency: row.currency, digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="出账数量" width="100" align="right">
            <template #default="{row}">
              <span class="text-red-600">{{ utils.formatter.number(row.outQty, {digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="出账金额" width="120" align="right">
            <template #default="{row}">
              <span class="text-red-600">{{ utils.formatter.money(row.outAmount, {currency: row.currency, digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="库存数量" width="100" align="right">
            <template #default="{row}">
              <span class="text-orange-600 font-bold">{{ utils.formatter.number(row.balanceQty, {digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="库存余额" width="120" align="right">
            <template #default="{row}">
              <span class="text-orange-600 font-bold">{{ utils.formatter.money(row.balanceAmount, {currency: row.currency, digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="开票状态" width="80" align="center"
            :formatter="appGridFormatter.dict(SysDictionary.MaterialPurchaseReceiptInvoiceStatus)"/>
          <el-table-column label="已开票金额" width="120" align="right"
            :formatter="appGridFormatter.moneyFromRow((row: MaterialLedgerDto) => row.currency, 2)"/>
          <el-table-column label="未开票金额" width="120" align="right"
            :formatter="appGridFormatter.moneyFromRow((row: MaterialLedgerDto) => row.currency, 2)"/>
          <el-table-column label="操作" width="80" align="center" fixed="right">
            <template #default="{row}">
              <el-button type="primary" link @click="openDetail(row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <material-ledger-detail v-model="showDetail" :ledger-id="selectedLedgerId"/>
  </app-page>
</template>

<script lang="ts" setup>
import { ref } from 'vue'
import { House, RefreshLeft, Search } from '@element-plus/icons-vue'
import Notifier from '@/framework/util/Notifier.ts'
import AppPage from '@/framework/layout/AppPage.vue'
import AppGridView from '@/framework/component/AppGridView.vue'
import AppGridParam from '@/framework/component/AppGridParam.vue'
import AppIcon from '@/framework/component/AppIcon.vue'
import useDataGrid from '@/framework/util/useDataGrid.ts'
import useDataGridParams from '@/framework/util/useDataGridParams.ts'
import materialLedgerApi from '@/application/api/materialLedgerApi.ts'
import type { MaterialLedgerDto } from '@/application/model/dto/MaterialLedgerDto.ts'
import type { MaterialLedgerQuery } from '@/application/model/query/MaterialLedgerQuery.ts'
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx'
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue'
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue'
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue'
import MaterialSelectV2 from '@/application/view/support/select/MaterialSelectV2.vue'
import CompanySelectV2 from '@/application/view/support/select/CompanySelect.vue'
import MaterialLedgerDetail from '@/application/view/domain/ledger/MaterialLedgerDetail.vue'
import utils from '@/framework/util/Utils.ts'
import SysDictionary from '@/application/dictionary/SysDictionary.ts'

const ledgerGrid = useDataGrid<MaterialLedgerDto>()
const ledgerGridParams = useDataGridParams<MaterialLedgerQuery>({})
const showDetail = ref(false)
const selectedLedgerId = ref<number>()

const openDetail = (row: MaterialLedgerDto) => {
  if (!row.id) return
  selectedLedgerId.value = row.id
  showDetail.value = true
}

const queryLedger = async (reset = false) => {
  try {
    if (reset) ledgerGridParams.reset()
    ledgerGrid.startLoading()
    const result = await materialLedgerApi.query(ledgerGridParams.query, ledgerGrid.pagination)
    ledgerGrid.updatePage(result)
  } catch (error) {
    Notifier.messageError((error as Error).message || '查询失败')
  } finally {
    ledgerGrid.finishLoading()
  }
}

queryLedger()
</script>
