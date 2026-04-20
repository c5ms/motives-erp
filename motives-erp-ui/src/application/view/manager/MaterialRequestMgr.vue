<template>
  <app-page>
    <app-grid-view :grid="materialPlanGrid" pagination show-query-form @query="queryMaterialPlan">
      <template #form>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="materialPlanGridParams.query.customerId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="物料名称">
          <el-input v-model.trim="materialPlanGridParams.query.materialName" clearable placeholder="请输入物料名称" />
        </app-grid-param>
        <app-grid-param label="大货订单号">
          <el-input v-model.trim="materialPlanGridParams.query.bulkOrderNo" clearable placeholder="请输入大货订单号" />
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="materialPlanGridParams.query.styleId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="materialPlanGridParams.query.supplierId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="已采购">
          <el-select v-model="materialPlanGridParams.query.purchaseCompleted" clearable placeholder="全部">
            <el-option label="是" :value="true" />
            <el-option label="否" :value="false" />
          </el-select>
        </app-grid-param>
        <app-grid-param label="采购组">
          <el-select v-model="materialPlanGridParams.query.purchasePositionIds" multiple clearable collapse-tags collapse-tags-tooltip placeholder="全部">
            <el-option v-for="role in purchasePositions" :key="role.id" :label="role.name" :value="role.id" />
          </el-select>
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="ShoppingCart" />
          <span>大货物料采购需求</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryMaterialPlan()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryMaterialPlan(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="materialPlanGrid.rows" border height="100%" highlight-current-row row-key="id">
          <el-table-column v-slot="{ row }" type="expand">
            <div class="p-4 pl-30 bg-blue-100">
              <material-request-schedules :request="row" />
            </div>
          </el-table-column>
          <el-table-column label="ID" prop="id" align="center" width="60" />
          <el-table-column label="大货订单" v-slot="{ row }" min-width="260">
            <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder" border />
          </el-table-column>
          <el-table-column label="客户" v-slot="{ row }" min-width="200">
            <customer-cell :customer="row.customer" border />
          </el-table-column>
          <el-table-column label="款式" v-slot="{ row }" width="200">
            <style-cell :style="row.style" border />
          </el-table-column>
          <el-table-column label="供应商" v-slot="{ row }" min-width="200">
            <supplier-cell :supplier="row.supplier" border />
          </el-table-column>
          <el-table-column label="需求物料" v-slot="{ row }" min-width="300">
            <material-cell :columns="2" :material="row.material" show-main border />
          </el-table-column>
          <el-table-column label="物料清单" v-slot="{ row }" min-width="250">
            <div class="rich-cell-box">
              <div class="font-semibold flex space-x-2 items-center">
                <span>{{ row.bulkBom?.no || '-' }}</span>
              </div>
              <div class="flex flex-wrap space-x-3">
                <div class="text-xs">
                  <span class="text-gray-400">类型：</span>
                  <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="row.bulkMaterial?.category" text />
                </div>
                <div class="text-xs">
                  <span class="text-gray-400">客户指定：</span>
                  <span class="text-black">{{ row.bulkMaterial?.isCustomerSpecified ? '是' : '否' }}</span>
                </div>
                <div class="text-xs">
                  <span class="text-gray-400">用途：</span>
                  <span class="text-black">{{ row.bulkMaterial?.purpose || '-' }}</span>
                </div>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="规划情况" v-slot="{ row }" width="300">
            <div class="rich-cell-box">
              <div class="flex items-center space-x-1 justify-between">
                <div>
                  <app-tag v-if="row.isPurchased" type="success">已采购</app-tag>
                  <app-tag v-if="!row.isPurchased" type="primary">待采购</app-tag>
                </div>
                <div class="grow">
                  <progress-line :total="row.demandQty || 0" :value="(row.purchaseQty || 0) + (row.transferQty || 0)" percentage-mode warning-if-overflow />
                </div>
              </div>
              <div class="space-y-1 text-xs grid grid-cols-3">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">需求:</span>
                  <span class="text-gray-800">{{ utils.formatter.number(row.demandQty || 0) }}</span>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">采购:</span>
                  <span class="text-orange-600">{{ utils.formatter.number(row.purchaseQty || 0) }}</span>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">调拨:</span>
                  <span class="text-blue-600">{{ utils.formatter.number(row.transferQty || 0) }}</span>
                </div>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="操作" v-slot="{ row }" align="center" width="90">
            <el-button-group direction="vertical">
              <el-button :icon="ShoppingCart" type="primary" @click="handleOpenScheduler(row)">采购</el-button>
              <el-button :icon="Sort" type="warning" @click="handleOpenScheduler(row)">调拨</el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-window v-model="requestScheduler.isVisible" title="物料采购规划" height="1000px" width="1380px" @close="handleSchedulerClose">
      <material-scheduler v-if="requestScheduler.data" :request="requestScheduler.original" />
    </app-window>
  </app-page>
</template>

<script lang="ts" setup>
import { RefreshLeft, Search, ShoppingCart, Sort } from '@element-plus/icons-vue';
import Notifier from '@/framework/util/Notifier.ts';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import materialRequestApi from '@/application/api/materialRequestApi.ts';
import purchasePositionApi from '@/application/api/purchasePositionApi.ts';
import type { MaterialRequestDto } from '@/application/model/dto/MaterialRequestDto';
import type { MaterialRequestQuery } from '@/application/model/query/MaterialRequestQuery';
import type { PurchasePositionDto } from '@/application/model/dto/PurchasePositionDto';
import ProgressLine from '@/application/view/common/ProgressLine.vue';
import AppIcon from '@/framework/component/AppIcon.vue';
import AppTag from '@/framework/component/AppTag.vue';
import BulkOrderCell from '@/application/view/support/cell/BulkOrderCell.vue';
import CustomerCell from '@/application/view/support/cell/CustomerCell.vue';
import MaterialCell from '@/application/view/support/cell/MaterialCell.vue';
import SupplierCell from '@/application/view/support/cell/SupplierCell.vue';
import StyleCell from '@/application/view/support/cell/StyleCell.vue';
import MaterialScheduler from '@/application/view/domain/material/MaterialScheduler.vue';
import utils from '@/framework/util/Utils.ts';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import AppWindow from '@/framework/component/AppWindow.vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import MaterialRequestSchedules from '@/application/view/domain/material/MaterialRequestSchedules.vue';
import { onMounted, ref, watch } from 'vue';
import SysDictionary from '@/application/dictionary/SysDictionary';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import { useAuthentication } from '@/application/store/AuthStore.ts';

const auth = useAuthentication();
const materialPlanGrid = useDataGrid<MaterialRequestDto>();
const materialPlanGridParams = useDataGridParams<MaterialRequestQuery>({});
const requestScheduler = useDataEditor<MaterialRequestDto>();
const purchasePositions = ref<PurchasePositionDto[]>([]);

const loadPurchaseRoles = async () => {
  const result = await purchasePositionApi.list();
  purchasePositions.value = result;
};

onMounted(() => {
  loadPurchaseRoles();
});

const queryMaterialPlan = async (reset: boolean = false) => {
  try {
    reset && materialPlanGridParams.reset();
    materialPlanGrid.startLoading();
    const result = await materialRequestApi.query(materialPlanGridParams.query, materialPlanGrid.pagination);
    materialPlanGrid.updatePage(result);
  } finally {
    materialPlanGrid.finishLoading();
  }
};

const isFirstLoad = ref(true);

watch(
  () => auth.user,
  user => {
    if (user?.purchasePositionIds && user.purchasePositionIds.length > 0 && !auth.isAnonymous && !auth.user.permissions?.includes('ROLE_admin')) {
      if (!materialPlanGridParams.query.purchasePositionIds || materialPlanGridParams.query.purchasePositionIds.length === 0) {
        materialPlanGridParams.query.purchasePositionIds = user.purchasePositionIds;
      }
    }
    if (isFirstLoad.value) {
      isFirstLoad.value = false;
      queryMaterialPlan();
    }
  },
  { immediate: true },
);

const handleOpenScheduler = (row: MaterialRequestDto) => {
  requestScheduler.edit(row);
};

const handleSchedulerClose = () => {
  requestScheduler.isVisible = false;
  setTimeout(() => requestScheduler.close(), 0);
};
</script>
