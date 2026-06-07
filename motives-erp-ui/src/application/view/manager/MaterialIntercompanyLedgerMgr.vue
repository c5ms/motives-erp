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
        <app-grid-param label="卖方公司">
          <company-select-v2 v-model="ledgerGridParams.query.sellerId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="买方公司">
          <company-select-v2 v-model="ledgerGridParams.query.buyerId" clearable placeholder="全部"/>
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="House"/>
          <span>跨公司物料台账</span>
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
          <el-table-column label="大货款号" prop="style.bulkStyleNo" width="120"/>
          <el-table-column label="供应商" prop="supplier.shortName" width="120"/>
          <el-table-column label="客户" prop="customer.shortName" width="100"/>
          <el-table-column label="加工厂" prop="factory.shortName" width="120"/>
          <el-table-column label="卖方公司" prop="seller.shortName" width="120"/>
          <el-table-column label="买方公司" prop="buyer.shortName" width="120"/>
          <el-table-column label="供应商品号" prop="material.supplierArticle" width="150"/>
          <el-table-column label="开票品名" prop="material.invoiceName" width="200"/>
          <el-table-column label="币种" prop="currency" width="60" align="center"/>
          <el-table-column label="出运时间" prop="businessDate" width="100"/>
          <el-table-column label="入账数量" width="100" align="right">
            <template #default="{row}">
              <span class="text-green-600 font-semibold">{{ utils.formatter.number(row.inQty ?? 0, {digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="入账原成本" width="120" align="right">
            <template #default="{row}">
              <span class="text-green-600">{{ utils.formatter.money(row.inOriginalAmount ?? 0, {currency: row.currency, digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="入账加价" width="120" align="right">
            <template #default="{row}">
              <span class="text-green-600">{{ utils.formatter.money(row.inMarkupAmount ?? 0, {currency: row.currency, digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="入账总额" width="120" align="right">
            <template #default="{row}">
              <span class="text-green-600 font-semibold">{{ utils.formatter.money(row.inTotalAmount ?? 0, {currency: row.currency, digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="出账数量" width="100" align="right">
            <template #default="{row}">
              <span class="text-blue-600">{{ utils.formatter.number(row.outQty ?? 0, {digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="出账原成本" width="120" align="right">
            <template #default="{row}">
              <span class="text-blue-600">{{ utils.formatter.money(row.outOriginalAmount ?? 0, {currency: row.currency, digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="出账加价" width="120" align="right">
            <template #default="{row}">
              <span class="text-blue-600">{{ utils.formatter.money(row.outMarkupAmount ?? 0, {currency: row.currency, digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="出账总额" width="120" align="right">
            <template #default="{row}">
              <span class="text-blue-600">{{ utils.formatter.money(row.outTotalAmount ?? 0, {currency: row.currency, digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="库存数量" width="100" align="right">
            <template #default="{row}">
              <span class="text-red-600 font-bold">{{ utils.formatter.number(row.balanceQty ?? 0, {digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="库存原成本" width="120" align="right">
            <template #default="{row}">
              <span class="text-red-600">{{ utils.formatter.money(row.balanceOriginalAmount ?? 0, {currency: row.currency, digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="库存加价" width="120" align="right">
            <template #default="{row}">
              <span class="text-red-600">{{ utils.formatter.money(row.balanceMarkupAmount ?? 0, {currency: row.currency, digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="库存总额" width="120" align="right">
            <template #default="{row}">
              <span class="text-red-600 font-bold">{{ utils.formatter.money(row.balanceTotalAmount ?? 0, {currency: row.currency, digits: 2}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80" align="center" fixed="right">
            <template #default="{row}">
              <el-button type="primary" link @click="openDetail(row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <material-intercompany-ledger-detail v-model="showDetail" :ledger-id="selectedLedgerId"/>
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
import materialIntercompanyLedgerApi from '@/application/api/materialIntercompanyLedgerApi.ts'
import type { MaterialIntercompanyLedgerDto } from '@/application/model/dto/MaterialIntercompanyLedgerDto.ts'
import type { MaterialIntercompanyLedgerQuery } from '@/application/model/query/MaterialIntercompanyLedgerQuery.ts'
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue'
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue'
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue'
import MaterialSelectV2 from '@/application/view/domain/material/select/MaterialSelectV2.vue'
import CompanySelectV2 from '@/application/view/support/select/CompanySelect.vue'
import MaterialIntercompanyLedgerDetail from '@/application/view/domain/ledger/MaterialIntercompanyLedgerDetail.vue'
import utils from '@/framework/util/Utils.ts'

const ledgerGrid = useDataGrid<MaterialIntercompanyLedgerDto>()
const ledgerGridParams = useDataGridParams<MaterialIntercompanyLedgerQuery>({})
const showDetail = ref(false)
const selectedLedgerId = ref<number>()

const openDetail = (row: MaterialIntercompanyLedgerDto) => {
  if (!row.id) return
  selectedLedgerId.value = row.id
  showDetail.value = true
}

const queryLedger = async (reset = false) => {
  try {
    if (reset) ledgerGridParams.reset()
    ledgerGrid.startLoading()
    const result = await materialIntercompanyLedgerApi.query(ledgerGridParams.query, ledgerGrid.pagination)
    ledgerGrid.updatePage(result)
  } catch (error) {
    Notifier.messageError((error as Error).message || '查询失败')
  } finally {
    ledgerGrid.finishLoading()
  }
}

queryLedger()
</script>