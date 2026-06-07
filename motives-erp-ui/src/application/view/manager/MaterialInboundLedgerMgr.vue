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
          <company-select-v2 v-model="ledgerGridParams.query.companyId" clearable placeholder="全部"/>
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
          <el-table-column label="合同编号" prop="purchaseOrder.no" width="120"/>
          <el-table-column label="PO号" prop="bulkOrder.po" width="100"/>
          <el-table-column label="大货款号" prop="style.bulkStyleNo" width="120"/>
          <el-table-column label="供应商" prop="supplier.shortName" width="120"/>
          <el-table-column label="客户" prop="customer.shortName" width="100"/>
          <el-table-column label="加工厂" prop="factory.shortName" width="120"/>
          <el-table-column label="公司主体" prop="company.shortName" width="120"/>
          <el-table-column label="供应商品号" prop="material.supplierArticle" width="150"/>
          <el-table-column label="开票品名" prop="material.invoiceName" width="200"/>
          <el-table-column label="结算单价" prop="settledUnitPrice" width="100" align="right"
            :formatter="appGridFormatter.moneyFromRow((row: MaterialInboundLedgerDto) => row.currency, 2)"/>
          <el-table-column label="开票单价" prop="invoiceUnitPrice" width="100" align="right"
            :formatter="appGridFormatter.moneyFromRow((row: MaterialInboundLedgerDto) => row.currency, 2)"/>
          <el-table-column label="税率" prop="taxRate" width="80" align="right">
            <template #default="{row}">
              <span>{{ row.taxRate ? row.taxRate.toFixed(2) + '%' : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="入库时间" prop="businessDate" width="100"/>
          <el-table-column label="入账数量" width="100" align="right">
            <template #default="{row}">
              <span class="text-green-600 font-semibold">{{ utils.formatter.number(row.inQty ?? 0, {digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="入账金额" width="120" align="right">
            <template #default="{row}">
              <span class="text-green-600 font-semibold">{{ utils.formatter.money(row.inAmount ?? 0, {currency: row.currency, digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="出账数量" width="100" align="right">
            <template #default="{row}">
              <span class="text-blue-600">{{ utils.formatter.number(row.outQty ?? 0, {digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="出账金额" width="120" align="right">
            <template #default="{row}">
              <span class="text-blue-600">{{ utils.formatter.money(row.outAmount ?? 0, {currency: row.currency, digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="库存数量" width="100" align="right">
            <template #default="{row}">
              <span class="text-red-600 font-bold">{{ utils.formatter.number(row.balanceQty ?? 0, {digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="库存余额" width="120" align="right">
            <template #default="{row}">
              <span class="text-red-600 font-bold">{{ utils.formatter.money(row.balanceAmount ?? 0, {currency: row.currency, digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="开票状态" width="80" align="center"
            :formatter="appGridFormatter.dict(SysDictionary.MaterialReceiptInvoiceStatus)"/>
          <el-table-column label="已开票金额" width="120" align="right"
            :formatter="appGridFormatter.moneyFromRow((row: MaterialInboundLedgerDto) => row.currency, 2)"/>
          <el-table-column label="未开票金额" width="120" align="right"
            :formatter="appGridFormatter.moneyFromRow((row: MaterialInboundLedgerDto) => row.currency, 2)"/>
          <el-table-column label="操作" width="80" align="center" fixed="right">
            <template #default="{row}">
              <el-button type="primary" link @click="openDetail(row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <material-inbound-ledger-detail v-model="showDetail" :ledger-id="selectedLedgerId"/>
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
import materialInboundLedgerApi from '@/application/api/materialInboundLedgerApi.ts'
import type { MaterialInboundLedgerDto } from '@/application/model/dto/MaterialInboundLedgerDto.ts'
import type { MaterialInboundLedgerQuery } from '@/application/model/query/MaterialInboundLedgerQuery.ts'
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx'
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue'
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue'
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue'
import MaterialSelectV2 from '@/application/view/domain/material/select/MaterialSelectV2.vue'
import CompanySelectV2 from '@/application/view/support/select/CompanySelect.vue'
import MaterialInboundLedgerDetail from '@/application/view/domain/ledger/MaterialInboundLedgerDetail.vue'
import utils from '@/framework/util/Utils.ts'
import SysDictionary from '@/application/dictionary/SysDictionary.ts'

const ledgerGrid = useDataGrid<MaterialInboundLedgerDto>()
const ledgerGridParams = useDataGridParams<MaterialInboundLedgerQuery>({})
const showDetail = ref(false)
const selectedLedgerId = ref<number>()

const openDetail = (row: MaterialInboundLedgerDto) => {
  if (!row.id) return
  selectedLedgerId.value = row.id
  showDetail.value = true
}

const queryLedger = async (reset = false) => {
  try {
    if (reset) ledgerGridParams.reset()
    ledgerGrid.startLoading()
    const result = await materialInboundLedgerApi.query(ledgerGridParams.query, ledgerGrid.pagination)
    ledgerGrid.updatePage(result)
  } catch (error) {
    Notifier.messageError((error as Error).message || '查询失败')
  } finally {
    ledgerGrid.finishLoading()
  }
}

queryLedger()
</script>
