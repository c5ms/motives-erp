<template>
  <app-page>
    <app-grid-view :grid="grid"
      pagination
      query-form-label-width="5em"
      show-query-form
      @query="query">
      <template #form>
        <app-grid-param label="物料">
          <material-select-v2 v-model="queryParams.query.materialId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="公司主体">
          <company-select v-model="queryParams.query.companyId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="收货工厂">
          <factory-select-v2 v-model="queryParams.query.receiveFactoryId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="出口类型">
          <app-dict-select v-model="queryParams.query.exportType" :dictionary="SysDictionary.MaterialExportType" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="到仓状态">
          <el-select v-model="queryParams.query.isStocked" clearable placeholder="全部">
            <el-option label="已到仓" :value="true" />
            <el-option label="未到仓" :value="false" />
          </el-select>
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="House" />
          <span>物料出口一览</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="出口单号" width="140" fixed="left">
            <template #default="{ row }">
              <el-link type="primary" :underline="false" @click="openExportOrder(row)">{{ row.materialExportOrderNo }}</el-link>
            </template>
          </el-table-column>
          <el-table-column label="供应商品号" prop="material.supplierArticle" width="130" />
          <el-table-column label="内部品号" prop="material.internalArticle" width="130" />
          <el-table-column label="客户品号" prop="material.customerArticle" width="130" />
          <el-table-column label="品名" prop="material.invoiceName" min-width="180" />
          <el-table-column label="规格" prop="material.specification" width="100" />
          <el-table-column label="供应商" prop="supplier.shortName" width="120" />
          <el-table-column label="公司主体" prop="company.shortName" width="120" />
          <el-table-column label="出口类型" width="90" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.MaterialExportType" :value="row.exportType" />
            </template>
          </el-table-column>
          <el-table-column label="出口数量" prop="exportQuantity" width="90" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="报关单价" prop="customsUnitPrice" width="100" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="总金额" prop="totalAmount" width="110" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="币种" prop="purchaseCurrency" width="70" align="center"
            :formatter="appGridFormatter.dict(bizDictionary.Currency)" />
          <el-table-column label="合同单价" prop="contractUnitPrice" width="100" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="出口单状态" width="90" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.MaterialExportOrderStatus" :value="row.materialExportOrderStatus" />
            </template>
          </el-table-column>
          <el-table-column label="到仓状态" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.isStocked ? 'success' : 'info'" size="small">
                {{ row.isStocked ? '已到仓' : '未到仓' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="HS编码" prop="hsCode" width="110" />
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import { useRouter } from 'vue-router'
import { House, RefreshLeft, Search } from '@element-plus/icons-vue'
import AppPage from '@/framework/layout/AppPage.vue'
import AppGridView from '@/framework/component/AppGridView.vue'
import AppGridParam from '@/framework/component/AppGridParam.vue'
import AppIcon from '@/framework/component/AppIcon.vue'
import AppDictSelect from '@/framework/component/AppDictSelect.vue'
import AppDictRender from '@/framework/component/AppDictRender.vue'
import useDataGrid from '@/framework/util/useDataGrid.ts'
import useDataGridParams from '@/framework/util/useDataGridParams.ts'
import materialExportApi from '@/application/api/materialExportApi.ts'
import type { MaterialExportDto } from '@/application/model/dto/MaterialExportDto'
import type { MaterialExportQuery } from '@/application/model/query/MaterialExportQuery'
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx'
import MaterialSelectV2 from '@/application/view/domain/material/select/MaterialSelectV2.vue'
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue'
import CompanySelect from '@/application/view/support/select/CompanySelect.vue'
import SysDictionary from '@/application/dictionary/SysDictionary.ts'
import bizDictionary from '@/application/dictionary/BizDictionary.ts'
import { SystemPages } from '@/application/common/SystemPages.ts'

const router = useRouter()
const grid = useDataGrid<MaterialExportDto>()
const queryParams = useDataGridParams<MaterialExportQuery>({})

function openExportOrder(row: MaterialExportDto) {
  if (!row.materialExportOrderId) return
  router.push({ name: SystemPages.MaterialExportOrderMgr, query: { id: row.materialExportOrderId } })
}

async function query(reset = false) {
  try {
    if (reset) queryParams.reset()
    grid.startLoading()
    const result = await materialExportApi.query(queryParams.query, grid.pagination)
    grid.updatePage(result)
  } finally {
    grid.finishLoading()
  }
}

query()
</script>
