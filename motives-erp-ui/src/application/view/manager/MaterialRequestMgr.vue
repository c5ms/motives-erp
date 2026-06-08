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
        <app-grid-param label="采购组" class="w-full">
          <el-select v-model="materialPlanGridParams.query.positionIds" multiple clearable  placeholder="全部">
            <el-option v-for="role in purchasePositions" :key="role.id" :label="role.name" :value="role.id" />
          </el-select>
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="ShoppingCart" />
          <span>大货用料采购规划</span>
          <el-radio-group v-model="materialPlanGridParams.query.purchaseCompleted" size="small" @change="queryMaterialPlan()">
            <el-radio-button :value="undefined">全部</el-radio-button>
            <el-radio-button :value="false">待采购</el-radio-button>
            <el-radio-button :value="true">已采购</el-radio-button>
          </el-radio-group>
        </div>
      </template>


      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryMaterialPlan()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryMaterialPlan(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="materialPlanGrid.rows" border height="100%" highlight-current-row row-key="id" native-scrollbar>
          <el-table-column type="expand" v-slot="{ row }">
            <div class="p-1 pb-12  bg-blue-100 w-[1560px]">
              <material-request-schedules :material-request="row" :purchase-read-only="true" @changed="queryMaterialPlan()" />
            </div>
          </el-table-column>
          <el-table-column label="订单编号" width="120" >
            <template #default="{ row }">
              <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
            </template>
          </el-table-column>
          <el-table-column label="PO号" width="150">
            <template #default="{ row }">
              {{ row.bulkOrder?.po }}{{ row.bulkOrder?.poItem ? '-' + row.bulkOrder.poItem : '' }}
            </template>
          </el-table-column>
          <el-table-column label="订单数量" width="100" align="right">
            <template #default="{ row }">
              {{ utils.formatter.number(row.bulkOrder?.totalOrderQuantity || 0, { digits: 0 }) }}
            </template>
          </el-table-column>
          <el-table-column label="订单颜色" prop="bulkOrder.color" width="80" />
          <el-table-column label="订单要求出厂日" width="110">
            <template #default="{ row }">
              {{ row.bulkOrder?.requiredFactoryDate ? utils.formatter.date(row.bulkOrder.requiredFactoryDate, SystemConsts.format_date) : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="大货款号" prop="style.bulkStyleNo" width="120" />
          <el-table-column label="季节" prop="style.styleSeason" width="80" />
          <el-table-column label="年份" prop="style.styleYear" width="60" align="center" />
          <el-table-column label="客户简称" prop="customer.shortName" width="120" />
          <el-table-column label="客户编码" prop="customer.code" width="100" />
          <el-table-column label="供应商简称" prop="supplier.shortName" width="120" />
          <el-table-column label="供应商编码" prop="supplier.code" width="100" />
          <el-table-column label="采购岗位" width="120">
            <template #default="{ row }">
              {{ row.purchasePosition?.name || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="工厂简称" width="120">
            <template #default="{ row }">
              <span v-if="row.factory?.shortName">{{ row.factory.shortName }}</span>
              <el-tag v-else type="info" size="small">待排产</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="排产地域" width="80" align="center">
            <template #default="{ row }">
              <app-dict-render v-if="row.factory?.region" :dictionary="SysDictionary.Region" :value="row.factory.region" />
              <span v-else class="text-gray-400">-</span>
            </template>
          </el-table-column>
          <el-table-column label="物料类别" width="90" align="center">
            <template #default="{ row }">
              <app-dict-render v-if="row.material?.category" :dictionary="SysDictionary.MaterialCategory" :value="row.material.category" />
            </template>
          </el-table-column>
          <el-table-column label="开票品名" prop="material.invoiceName" width="150" show-overflow-tooltip />
          <el-table-column label="供应商品号" prop="material.supplierArticle" width="120" show-overflow-tooltip />
          <el-table-column label="物料颜色" prop="material.color" width="80" />
          <el-table-column label="规格" prop="material.specification" width="100" show-overflow-tooltip />
          <el-table-column label="成分" prop="material.composition" width="100" show-overflow-tooltip />
          <el-table-column label="采购单耗" width="80" align="right">
            <template #default="{ row }">
              {{ row.bulkMaterial?.purchaseConsumption }}
            </template>
          </el-table-column>
          <el-table-column label="大货单耗" width="80" align="right">
            <template #default="{ row }">
              {{ row.bulkMaterial?.productionConsumption }}
            </template>
          </el-table-column>
          <el-table-column label="BOM编号" width="120">
            <template #default="{ row }">
              {{ row.bulkBom?.no || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="客户指定" width="80" align="center">
            <template #default="{ row }">
              {{ row.bulkMaterial?.isCustomerSpecified ? '是' : '否' }}
            </template>
          </el-table-column>
          <el-table-column label="用途" prop="bulkMaterial.purpose" width="100" />
          <el-table-column label="采购状态" width="80" align="center">
            <template #default="{ row }">
              <app-tag v-if="row.isPurchased" type="success" size="small">已采购</app-tag>
              <app-tag v-else type="warning" size="small">待采购</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="采购进度" width="150">
            <template #default="{ row }">
              <progress-line :total="row.demandQty || 0" :value="(row.purchaseQty || 0) + (row.transferQty || 0)" percentage-mode warning-if-overflow />
            </template>
          </el-table-column>
          <el-table-column label="采购需求量" width="90" align="right">
            <template #default="{ row }">
              {{ utils.formatter.number(row.demandQty || 0, { digits: 2 }) }}
            </template>
          </el-table-column>
          <el-table-column label="采购量" width="80" align="right">
            <template #default="{ row }">
              <span class="text-orange-600">{{ utils.formatter.number(row.purchaseQty || 0, { digits: 2 }) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="调拨量" width="80" align="right">
            <template #default="{ row }">
              <span class="text-blue-600">{{ utils.formatter.number(row.transferQty || 0, { digits: 2 }) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="待采购量" width="80" align="right">
            <template #default="{ row }">
              <span :class="getPendingQtyClass(row)">{{ utils.formatter.number(row.pendingQty || 0, { digits: 2 }) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="生产需求量" width="90" align="right">
            <template #default="{ row }">
              <span v-if="row.productionDemandQty" class="text-blue-600">{{ utils.formatter.number(row.productionDemandQty || 0, { digits: 2 }) }}</span>
              <span v-else class="text-gray-400">待排产</span>
            </template>
          </el-table-column>
          <el-table-column label="到料数量" width="90" align="right">
            <template #default="{ row }">
              <span v-if="row.receivedQty" class="text-blue-600">{{ utils.formatter.number(row.receivedQty || 0, { digits: 2 }) }}</span>
              <span v-else class="text-gray-400">0</span>
            </template>
          </el-table-column>
          <el-table-column label="余料数量" width="90" align="right">
            <template #default="{ row }">
              <span v-if="row.remainingQty" class="text-orange-600">{{ utils.formatter.number(row.remainingQty || 0, { digits: 2 }) }}</span>
              <span v-else class="text-gray-400">0</span>
            </template>
          </el-table-column>
          <el-table-column label="料差数量" width="90" align="right">
            <template #default="{ row }">
              <span v-if="getMaterialDiff(row) > 0" class="text-green-500 font-semibold">+{{ utils.formatter.number(Math.abs(getMaterialDiff(row)), { digits: 2 }) }}</span>
              <span v-else-if="getMaterialDiff(row) < 0" class="text-red-500 font-semibold">-{{ utils.formatter.number(Math.abs(getMaterialDiff(row)), { digits: 2 }) }}</span>
              <span v-else class="text-gray-400">-</span>
            </template>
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

import utils from '@/framework/util/Utils.ts';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';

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
const materialPlanGridParams = useDataGridParams<MaterialRequestQuery>({
  purchaseCompleted: false
});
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

const getMaterialDiff = (row: MaterialRequestDto): number => {
  const demand = row.productionDemandQty ?? 0;
  const received = row.receivedQty ?? 0;
  return received - demand;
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
