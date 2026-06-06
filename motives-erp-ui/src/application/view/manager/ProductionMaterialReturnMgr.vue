<template>
  <app-page v-show="!id">
    <app-grid-view :grid="orderGrid" pagination query-form-label-width="6em" show-query-form @query="queryOrder">
      <template #form>
        <app-grid-param label="加工厂">
          <factory-select-v2 v-model="orderGridQuery.query.factoryId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="orderGridQuery.query.customerId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="orderGridQuery.query.status" :dictionary="SysDictionary.ProductionMaterialReturnStatus" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <template #title>
        <app-icon :icon="List" />
        <span>核料单</span>
      </template>

      <template #buttons>
        <el-button :icon="Plus" type="primary" @click="showSelectShipment = true">新建</el-button>
        <el-button :icon="Search" type="primary" @click="queryOrder()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryOrder(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="orderGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="核料单号" prop="no" min-width="130" :formatter="appGridFormatter.link(handleOpenOrder)" />
          <el-table-column label="加工厂" prop="factory.shortName" width="120" />
          <el-table-column label="客户" prop="customer.shortName" width="120" />
          <el-table-column label="订单编号" prop="bulkOrder.no" v-slot="{ row }" width="130">
            <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
          </el-table-column>
          <el-table-column label="走货日期" prop="shipDate" width="110" />
          <el-table-column label="走货数量" width="100" align="right" v-slot="{ row }">
            <span>{{ utils.formatter.number(row.shipQuantity) }}</span>
          </el-table-column>
          <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.ProductionMaterialReturnStatus)" />
          <el-table-column label="操作" width="100" align="center" fixed="right" v-slot="{ row }">
            <el-button type="primary" :icon="Document" link @click="handleOpenOrder(row)">详情</el-button>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
  <production-material-return-edit v-if="id" :id="id" @deleted="backToList" />
  <shipment-select-for-material-return v-model="showSelectShipment" @change="handleCreateMaterialReturn" />
</template>

<script lang="ts" setup>
import { ref } from 'vue';
import { Plus, Document, List, RefreshLeft, Search } from '@element-plus/icons-vue';
import productionMaterialReturnApi from '@/application/api/productionMaterialReturnApi.ts';
import type { ProductionMaterialReturnDto } from '@/application/model/dto/ProductionMaterialReturnDto';
import type { ProductionMaterialReturnQuery } from '@/application/model/query/ProductionMaterialReturnQuery.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppIcon from '@/framework/component/AppIcon.vue';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import ProductionMaterialReturnEdit from '@/application/view/domain/production/ProductionMaterialReturnEdit.vue';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import ShipmentSelectForMaterialReturn from '@/application/view/support/select/ShipmentSelectForMaterialReturn.vue';
import Notifier from '@/framework/util/Notifier.ts';

const orderGrid = useDataGrid<ProductionMaterialReturnDto>();
const orderGridQuery = useDataGridParams<ProductionMaterialReturnQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();
const showSelectShipment = ref(false);

const queryOrder = async (reset: boolean = false) => {
  try {
    reset && orderGridQuery.reset();
    orderGrid.startLoading();
    const result = await productionMaterialReturnApi.query(orderGridQuery.query, orderGrid.pagination);
    orderGrid.updatePage(result);
  } finally {
    orderGrid.finishLoading();
  }
};

const handleOpenOrder = (row: ProductionMaterialReturnDto) => {
  openById(row.id);
};

const handleCreateMaterialReturn = async (shipment: any | null) => {
  if (!shipment?.id) return;
  try {
    orderGrid.startLoading();
    const returnDoc = await productionMaterialReturnApi.create({ shipmentId: shipment.id });
    await queryOrder();
    Notifier.messageSuccess('核料单已创建');
    openById(returnDoc.id);
  } finally {
    orderGrid.finishLoading();
  }
};

onBackToList(() => queryOrder());
</script>
