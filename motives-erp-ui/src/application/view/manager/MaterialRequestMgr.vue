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
        <app-grid-param label="大货单号">
          <el-input v-model.trim="materialPlanGridParams.query.bulkOrderNo" clearable placeholder="请输入大货单号" />
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="materialPlanGridParams.query.styleId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="materialPlanGridParams.query.supplierId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="采购状态">
          <el-select v-model="materialPlanGridParams.query.purchaseCompleted" clearable placeholder="全部">
            <el-option label="待采购" :value="false" />
            <el-option label="已采购" :value="true" />
          </el-select>
        </app-grid-param>
        <app-grid-param label="采购组">
          <el-select v-model="materialPlanGridParams.query.positionIds" multiple clearable collapse-tags collapse-tags-tooltip placeholder="全部">
            <el-option v-for="role in purchasePositions" :key="role.id" :label="role.name" :value="role.id" />
          </el-select>
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="ShoppingCart" />
          <span>大货用料采购规划</span>
        </div>
      </template>

      <template #extra>
        <el-radio-group v-model="materialPlanGridParams.query.purchaseCompleted" size="small" @change="queryMaterialPlan()">
          <el-radio-button :value="undefined">全部</el-radio-button>
          <el-radio-button :value="false">待采购</el-radio-button>
          <el-radio-button :value="true">已采购</el-radio-button>
        </el-radio-group>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryMaterialPlan()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryMaterialPlan(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="materialPlanGrid.rows" border height="100%" highlight-current-row row-key="id">
          <el-table-column v-slot="{ row }" type="expand">
            <div class="p-4 pl-30 bg-blue-100">
              <material-request-schedules :material-request="row" @changed="queryMaterialPlan()" />
            </div>
          </el-table-column>
          <el-table-column label="大货订单" v-slot="{ row }">
            <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder" />
          </el-table-column>
          <el-table-column label="采购状态" v-slot="{ row }">
            <div class="cursor-help">
              <div class="flex items-center space-x-1 justify-between">
                <div>
                  <app-tag v-if="row.isPurchased" type="success">已采购</app-tag>
                  <app-tag v-if="!row.isPurchased" type="warning" class="font-bold">待采购</app-tag>
                </div>
                <div class="grow">
                  <progress-line :total="row.demandQty || 0" :value="(row.purchaseQty || 0) + (row.transferQty || 0)" percentage-mode warning-if-overflow />
                </div>
              </div>
              <div class="space-y-1 text-xs grid grid-cols-4">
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
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">待处理:</span>
                  <span :class="getPendingQtyClass(row)">{{ utils.formatter.number(row.pendingQty || 0) }}</span>
                </div>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="客户" v-slot="{ row }" width="120">
            <customer-cell :customer="row.customer" />
          </el-table-column>
          <el-table-column label="款式" v-slot="{ row }" width="160">
            <style-cell :style="row.style" />
          </el-table-column>
          <el-table-column label="供应商" v-slot="{ row }" width="120">
            <supplier-cell :supplier="row.supplier" />
          </el-table-column>
          <el-table-column label="生产工厂" width="120">
            <template #default="{ row }">
              <template v-if="row.factory">
                <factory-cell :factory="row.factory" />
              </template>
              <template v-else>
                <el-tag type="info" size="small">待排产</el-tag>
              </template>
            </template>
          </el-table-column>
          <el-table-column label="需求物料" v-slot="{ row }">
            <material-cell :columns="2" :material="row.material" show-main />
          </el-table-column>
          <el-table-column label="物料清单" v-slot="{ row }">
            <div>
              <div class="font-semibold flex space-x-2 items-center">
                <span>{{ row.bulkBom?.no || '-' }}</span>
              </div>
              <div class="flex flex-wrap space-x-3">
                <div class="text-xs">
                  <span class="text-gray-400">类型：</span>
                  <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="row.bulkMaterial?.category" />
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
          <el-table-column label="操作" width="100" fixed="right" align="center">
            <template #default="{ row }">
              <el-button :icon="Document" type="primary" size="small" @click="handleQuickPurchase(row)">采购</el-button>
            </template>
          </el-table-column>
          
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
</template>

<script lang="ts" setup>
import { Document, RefreshLeft, Search, ShoppingCart } from '@element-plus/icons-vue';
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
import FactoryCell from '@/application/view/support/cell/FactoryCell.vue';

import utils from '@/framework/util/Utils.ts';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';

import MaterialRequestSchedules from '@/application/view/domain/material/MaterialRequestSchedules.vue';
import { onMounted, ref, watch } from 'vue';
import SysDictionary from '@/application/dictionary/SysDictionary';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import { useAuthentication } from '@/application/store/AuthStore.ts';
import { useRouter } from 'vue-router';
import { SystemConsts } from '@/application/common/SystemConsts';
import { SystemPages } from '@/application/common/SystemPages';
import { putQuickActions } from '@/framework/util/QuickActions.ts';
import PurchasePurpose from '@/application/model/enums/PurchasePurpose.ts';

const auth = useAuthentication();
const materialPlanGrid = useDataGrid<MaterialRequestDto>();
const materialPlanGridParams = useDataGridParams<MaterialRequestQuery>({});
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
      if (!materialPlanGridParams.query.positionIds || materialPlanGridParams.query.positionIds.length === 0) {
        materialPlanGridParams.query.positionIds = user.purchasePositionIds;
      }
    }
    if (isFirstLoad.value) {
      isFirstLoad.value = false;
      queryMaterialPlan();
    }
  },
  { immediate: true }
);

const getPendingQtyClass = (row: MaterialRequestDto): string => {
  const pending = row.pendingQty ?? 0;
  if (pending > 0) return 'text-orange-500 font-bold';
  return 'text-gray-800';
};

const router = useRouter();

const handleQuickPurchase = (row: MaterialRequestDto) => {
  putQuickActions(SystemConsts.quick_action_create_purchase_order, {
    supplierId: row.supplier?.id,
    customerId: row.customer?.id,
    materialCategory: row.material?.category,
    isCustomerSpecified: row.isCustomerSpecified,
    purpose: PurchasePurpose.BULK.name,
  });
  router.push({ name: SystemPages.PurchaseOrderMgr });
};


</script>
