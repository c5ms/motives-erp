<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="款式">
          <style-select-v2 v-model="gridQuery.query.styleId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="订单编号">
          <el-input v-model.trim="gridQuery.query.bulkOrderNo" clearable placeholder="输入订单编号" />
        </app-grid-param>
        <app-grid-param label="加工厂">
          <factory-select-v2 v-model="gridQuery.query.factoryId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="gridQuery.query.supplierId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="gridQuery.query.customerId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="齐料状态">
          <el-select v-model="gridQuery.query.isReady" clearable placeholder="全部">
            <el-option :value="true" label="已齐料" />
            <el-option :value="false" label="未齐料" />
          </el-select>
        </app-grid-param>
      </template>

      <template #title>
        <app-icon :icon="List" />
        <span>用料管理</span>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="订单编号" min-width="120" fixed="left" v-slot="{ row }">
            <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
          </el-table-column>
          <el-table-column label="客户订单号" prop="bulkOrder.po" min-width="100" />
          <el-table-column label="订单数量" prop="bulkOrder.totalOrderQuantity" align="right" min-width="80" :formatter="appGridFormatter.number(0)" />
          <el-table-column label="款号" prop="style.styleNo" min-width="100" />
          <el-table-column label="季节" prop="style.styleSeason" min-width="60" />
          <el-table-column label="年份" prop="style.styleYear" min-width="60" />
          <el-table-column label="加工厂" prop="factory.shortName" min-width="80" />
          <el-table-column label="交期" prop="schedule.deliveryDate" min-width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="物料清单" min-width="120" v-slot="{ row }">
            {{ row.vasBom?.no || row.bulkBom?.no || '-' }}
          </el-table-column>
          <el-table-column label="用途" min-width="80" v-slot="{ row }">
            {{ row.vasBomItem?.purpose || row.bulkMaterial?.purpose || '-' }}
          </el-table-column>
          <el-table-column label="开票品名" prop="material.invoiceName" min-width="140" />
          <el-table-column label="供应商品号" prop="material.supplierArticle" min-width="120" />
          <el-table-column label="客户品号" prop="material.customerArticle" min-width="120" />
          <el-table-column label="规格" prop="material.specification" min-width="80" />
          <el-table-column label="颜色" prop="material.color" min-width="80" />
          <el-table-column label="成分" prop="material.composition" min-width="120" />
          <el-table-column label="排产数量" prop="schedule.scheduleQty" align="right" min-width="80" :formatter="appGridFormatter.number(0)" />
          <el-table-column label="采购单耗" prop="bulkMaterial.purchaseConsumption" align="right" min-width="80" :formatter="appGridFormatter.number(4)" />
          <el-table-column label="采购需求" prop="purchaseDemandQty" align="right" min-width="90" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="大货单耗" prop="bulkMaterial.productionConsumption" align="right" min-width="80" :formatter="appGridFormatter.number(4)" />
          <el-table-column label="生产需求" prop="productionDemandQty" align="right" min-width="90" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="已收数量" prop="receivedQty" align="right" min-width="90" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="料差数量" align="right" min-width="90" v-slot="{ row }">
            <span v-if="getMaterialDiff(row) > 0" class="text-green-500 font-semibold">+{{ formatMaterialDiff(row) }}</span>
            <span v-else-if="getMaterialDiff(row) < 0" class="text-red-500 font-semibold">-{{ formatMaterialDiff(row) }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="齐料状态" prop="isReady" align="center" min-width="80" :formatter="appGridFormatter.yesOrNo('已齐料', '未齐料')" />
          <el-table-column label="操作" min-width="60" fixed="right" align="center" v-slot="{ row }">
            <el-button type="primary" link size="small" @click="showDetail(row)">来源</el-button>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <production-material-request-detail v-model="detailVisible" :pmr-id="selectedPmrId" />
  </app-page>
</template>

<script lang="ts" setup>
import { List, RefreshLeft, Search } from '@element-plus/icons-vue';
import { ref } from 'vue';
import productionMaterialRequestApi from '@/application/api/productionMaterialRequestApi.ts';
import type { ProductionMaterialRequestDto } from '@/application/model/dto/ProductionMaterialRequestDto';
import type { ProductionMaterialRequestQuery } from '@/application/model/query/ProductionMaterialRequestQuery.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import AppIcon from '@/framework/component/AppIcon.vue';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import ProductionMaterialRequestDetail from '@/application/view/domain/production/ProductionMaterialRequestDetail.vue';
import utils from '@/framework/util/Utils.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import { onMounted } from 'vue';

const grid = useDataGrid<ProductionMaterialRequestDto>();
const gridQuery = useDataGridParams<ProductionMaterialRequestQuery>({});

const detailVisible = ref(false);
const selectedPmrId = ref<number>();

const query = async (reset: boolean = false) => {
  try {
    reset && gridQuery.reset();
    grid.startLoading();
    const result = await productionMaterialRequestApi.query(gridQuery.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const getMaterialDiff = (row: ProductionMaterialRequestDto): number => {
  const demand = row.productionDemandQty ?? 0;
  const received = row.receivedQty ?? 0;
  return received - demand;
};

const formatMaterialDiff = (row: ProductionMaterialRequestDto): string => {
  const diff = getMaterialDiff(row);
  return utils.formatter.number(Math.abs(diff), { digits: 2 });
};

const showDetail = (row: ProductionMaterialRequestDto) => {
  selectedPmrId.value = row.id;
  detailVisible.value = true;
};

onMounted(query);
</script>
