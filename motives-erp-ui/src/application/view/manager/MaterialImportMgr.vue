<template>
  <app-page>
    <app-grid-view :grid="grid"
      pagination
      query-form-label-width="5em"
      show-query-form
      @query="query">
      <template #form>
        <app-grid-param label="进口单号">
          <el-input v-model="queryParams.query.importOrderNo" clearable placeholder="进口单号" />
        </app-grid-param>
        <app-grid-param label="物料">
          <material-select-v2 v-model="queryParams.query.materialId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="queryParams.query.supplierId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="公司主体">
          <company-select v-model="queryParams.query.companyId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="收货工厂">
          <factory-select-v2 v-model="queryParams.query.receiveFactoryId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="进口单状态">
          <app-dict-select v-model="queryParams.query.importOrderStatus" :dictionary="SysDictionary.MaterialImportOrderStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="货物类型">
          <app-dict-select v-model="queryParams.query.goodType" :dictionary="SysDictionary.GoodType" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="House" />
          <span>物料进口明细</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="进口单号" prop="importOrderNo" width="140" fixed="left"
            :formatter="appGridFormatter.link(openImportOrder)" />
          <el-table-column label="供应商品号" prop="materialVo.supplierArticle" width="130" />
          <el-table-column label="内部品号" prop="materialVo.internalArticle" width="130" />
          <el-table-column label="客户品号" prop="materialVo.customerArticle" width="130" />
          <el-table-column label="品名" prop="materialVo.invoiceName" min-width="180" />
          <el-table-column label="规格" prop="materialVo.specification" width="100" />
          <el-table-column label="纱织密度" prop="materialVo.density" width="100" />
          <el-table-column label="克重" prop="materialVo.weight" width="80" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="供应商" prop="supplierVo.shortName" width="120" />
          <el-table-column label="公司主体" prop="companyVo.shortName" width="120" />
          <el-table-column label="收货工厂" prop="receiveFactoryVo.name" width="120" />
          <el-table-column label="进口数量" prop="importQty" width="90" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="已保税" prop="assignedQty" width="80" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="已复出口" width="90" align="right">
            <template #default="{ row }">
              <span :class="row.reExportedQty > 0 ? 'text-green-600' : ''">
                {{ utils.formatter.number(row.reExportedQty, { digits: 2 }) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="可复出口" width="90" align="right">
            <template #default="{ row }">
              <span :class="row.availableReExportQty > 0 ? 'text-green-600' : ''">
                {{ utils.formatter.number(row.availableReExportQty, { digits: 2 }) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="币种" prop="purchaseCurrency" width="70" align="center"
            :formatter="appGridFormatter.dict(bizDictionary.Currency)" />
          <el-table-column label="合同单价" prop="contractUnitPrice" width="100" align="right"
            :formatter="appGridFormatter.number(2)" />
          <el-table-column label="总金额" prop="totalAmount" width="110" align="right"
            :formatter="appGridFormatter.number(2)" />
          <el-table-column label="入库状态" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.isStocked ? 'success' : 'info'" size="small">
                {{ row.isStocked ? '已入库' : '未入库' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import { useRouter } from 'vue-router'
import { House, RefreshLeft, Search } from '@element-plus/icons-vue'
import utils from '@/framework/util/Utils'
import Notifier from '@/framework/util/Notifier.ts'
import AppPage from '@/framework/layout/AppPage.vue'
import AppGridView from '@/framework/component/AppGridView.vue'
import AppGridParam from '@/framework/component/AppGridParam.vue'
import AppIcon from '@/framework/component/AppIcon.vue'
import AppDictSelect from '@/framework/component/AppDictSelect.vue'
import useDataGrid from '@/framework/util/useDataGrid.ts'
import useDataGridParams from '@/framework/util/useDataGridParams.ts'
import materialImportApi from '@/application/api/materialImportApi.ts'
import type { MaterialImportDto } from '@/application/model/dto/MaterialImportDto'
import type { MaterialImportQuery } from '@/application/model/query/MaterialImportQuery'
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx'
import MaterialSelectV2 from '@/application/view/domain/material/select/MaterialSelectV2.vue'
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue'
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue'
import CompanySelect from '@/application/view/support/select/CompanySelect.vue'
import SysDictionary from '@/application/dictionary/SysDictionary.ts'
import bizDictionary from '@/application/dictionary/BizDictionary.ts'
import { SystemPages } from '@/application/common/SystemPages.ts'

const router = useRouter()
const grid = useDataGrid<MaterialImportDto>()
const queryParams = useDataGridParams<MaterialImportQuery>({})

function openImportOrder(row: MaterialImportDto) {
  if (!row.importOrderId) return
  router.push({ name: SystemPages.MaterialImportOrderMgr, query: { id: row.importOrderId } })
}

async function query(reset = false) {
  try {
    if (reset) queryParams.reset()
    grid.startLoading()
    const result = await materialImportApi.query(queryParams.query, grid.pagination)
    grid.updatePage(result)
  } catch (error) {
    Notifier.messageError((error as Error).message || '查询失败')
  } finally {
    grid.finishLoading()
  }
}

query()
</script>
