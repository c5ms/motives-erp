<template>
  <app-page>
    <app-grid-view :grid="batchGrid"
      pagination
      query-form-label-width="5em"
      show-query-form
      @query="queryBatch">
      <template #form>
        <app-grid-param label="收料单号">
          <el-input v-model="batchGridParams.query.materialReceiptNo" clearable placeholder="请输入收料单号"/>
        </app-grid-param>
        <app-grid-param label="采购单号">
          <el-input v-model="batchGridParams.query.purchaseOrderNo" clearable placeholder="请输入采购单号"/>
        </app-grid-param>
        <app-grid-param label="大货单号">
          <el-input v-model="batchGridParams.query.bulkOrderNo" clearable placeholder="请输入大货单号"/>
        </app-grid-param>
        <app-grid-param label="物料">
          <material-select-v2 v-model="batchGridParams.query.materialId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="batchGridParams.query.supplierId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="batchGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="收料工厂">
          <factory-select-v2 v-model="batchGridParams.query.receiveFactoryId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="公司主体">
          <company-select-v2 v-model="batchGridParams.query.companyId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="batchGridParams.query.styleId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="结算进度">
          <app-dict-select v-model="batchGridParams.query.settlementProgress" :dictionary="SysDictionary.SettlementProgress" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="开票状态">
          <app-dict-select v-model="batchGridParams.query.invoiceProgress" :dictionary="SysDictionary.InvoiceProgress" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="出运状态">
          <app-dict-select v-model="batchGridParams.query.shipmentProgress" :dictionary="SysDictionary.ShipmentProgress" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="报关状态">
          <app-dict-select v-model="batchGridParams.query.customsProgress" :dictionary="SysDictionary.CustomsProgress" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="入库状态">
          <app-dict-select v-model="batchGridParams.query.receiveStatus" :dictionary="SysDictionary.MaterialReceiveStatus" clearable placeholder="全部"/>
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="House"/>
          <span>收料批次查询</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryBatch()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryBatch(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="batchGrid.rows" border height="100%" highlight-current-row row-key="id">
          <el-table-column label="批次号" prop="id" width="60" />
          <el-table-column label="收料单号" prop="materialReceiptNo" width="140" :formatter="appGridFormatter.link(openMaterialReceipt)"/>
          <el-table-column label="采购单号" prop="purchaseOrder.no" width="120"/>
          <el-table-column label="大货订单" prop="bulkOrder.no" width="120"/>
          <el-table-column label="客户PO" prop="bulkOrder.po" width="120"/>
          <el-table-column label="款号" prop="style.styleNo" width="80"/>
          <el-table-column label="供应商" prop="supplier.shortName" width="100"/>
          <el-table-column label="客户" prop="customer.shortName" width="80"/>
          <el-table-column label="收料工厂" prop="receiveFactory.shortName" width="80"/>
          <el-table-column label="供应商品号" prop="material.supplierArticle" width="130"/>
          <el-table-column label="品名" prop="material.invoiceName" min-width="140"/>
          <el-table-column label="颜色" prop="material.color" width="80"/>
          <el-table-column label="规格" prop="material.specification" width="100"/>
          <el-table-column label="预计数量" prop="expectedQty" width="90" align="right"
            :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="实际入库" prop="receiveQty" width="90" align="right"
            :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="结算数量" prop="settledQty" width="90" align="right"
            :formatter="appGridFormatter.number(2)"/>
          <el-table-column label="结算单价" prop="settledUnitPrice" width="100" align="right"
            :formatter="appGridFormatter.money('CNY', 2)"/>
          <el-table-column label="结算金额" prop="settledAmount" width="100" align="right"
            :formatter="appGridFormatter.money('CNY', 2)"/>
          <el-table-column label="开票单价" prop="invoiceUnitPrice" width="100" align="right"
            :formatter="appGridFormatter.money('CNY', 2)"/>
          <el-table-column label="已开票金额" prop="invoicedAmount" width="100" align="right"
            :formatter="appGridFormatter.money('CNY', 2)"/>
          <el-table-column label="入库状态" prop="receiveStatus" width="90" align="center"
                           :formatter="appGridFormatter.dict(SysDictionary.MaterialReceiveStatus)"/>
          <el-table-column label="出运状态" prop="shipmentProgress" width="90" align="center"
            :formatter="appGridFormatter.dict(SysDictionary.ShipmentProgress)"/>
          <el-table-column label="报关状态" prop="customsProgress" width="90" align="center"
            :formatter="appGridFormatter.dict(SysDictionary.CustomsProgress)"/>
          <el-table-column label="结算进度" prop="settlementProgress" width="90" align="center"
            :formatter="appGridFormatter.dict(SysDictionary.SettlementProgress)"/>
          <el-table-column label="开票状态" prop="invoiceProgress" width="90" align="center"
            :formatter="appGridFormatter.dict(SysDictionary.InvoiceProgress)"/>

        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import { useRouter } from 'vue-router'
import { House, RefreshLeft, Search } from '@element-plus/icons-vue'
import Notifier from '@/framework/util/Notifier.ts'
import AppPage from '@/framework/layout/AppPage.vue'
import AppGridView from '@/framework/component/AppGridView.vue'
import AppGridParam from '@/framework/component/AppGridParam.vue'
import AppIcon from '@/framework/component/AppIcon.vue'
import AppDictSelect from '@/framework/component/AppDictSelect.vue'
import useDataGrid from '@/framework/util/useDataGrid.ts'
import useDataGridParams from '@/framework/util/useDataGridParams.ts'
import materialBatchApi from '@/application/api/materialBatchApi.ts'
import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto.ts'
import type { MaterialBatchQuery } from '@/application/model/query/MaterialBatchQuery.ts'
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx'
import MaterialSelectV2 from '@/application/view/support/select/MaterialSelectV2.vue'
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue'
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue'
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue'
import CompanySelectV2 from '@/application/view/support/select/CompanySelect.vue'
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue'
import SysDictionary from '@/application/dictionary/SysDictionary.ts'
import { SystemPages } from '@/application/common/SystemPages.ts'

const router = useRouter()
const batchGrid = useDataGrid<MaterialBatchDto>()
const batchGridParams = useDataGridParams<MaterialBatchQuery>({})

const openMaterialReceipt = (row: MaterialBatchDto) => {
  if (!row.materialReceiptId) return
  router.push({ name: SystemPages.material_receipt_mgr, query: { id: row.materialReceiptId } })
}

const queryBatch = async (reset = false) => {
  try {
    if (reset) batchGridParams.reset()
    batchGrid.startLoading()
    const result = await materialBatchApi.query(batchGridParams.query, batchGrid.pagination)
    batchGrid.updatePage(result)
  } catch (error) {
    Notifier.messageError((error as Error).message || '查询失败')
  } finally {
    batchGrid.finishLoading()
  }
}

queryBatch()
</script>
