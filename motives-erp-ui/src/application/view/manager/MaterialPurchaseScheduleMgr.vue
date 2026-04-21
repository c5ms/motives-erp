<template>
  <app-page>
    <app-grid-view :grid="scheduleGrid" pagination show-query-form @query="querySchedule">
      <template #form>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="scheduleGridParams.query.supplierId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="scheduleGridParams.query.styleId" clearable placeholder="请选择款式" />
        </app-grid-param>
        <app-grid-param label="订单编号">
          <el-input v-model.trim="scheduleGridParams.query.bulkOrderNo" clearable placeholder="请输入订单编号" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="scheduleGridParams.query.status" :dictionary="SysDictionary.MaterialPurchaseScheduleStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="采购组">
          <el-select v-model="scheduleGridParams.query.purchasePositionIds" multiple clearable placeholder="全部">
            <el-option v-for="role in purchasePositions" :key="role.id" :label="role.name" :value="role.id!" />
          </el-select>
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="ShoppingCart" />
          <span>采购跟踪</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="querySchedule()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="querySchedule(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="scheduleGrid.rows" height="100%" highlight-current-row row-key="id" border @current-change="(selection: MaterialPurchaseScheduleDto) => (current = selection)">
          <el-table-column label="ID" prop="id" align="center" width="60" />
          <el-table-column label="大货订单/采购单" min-width="140" v-slot="{ row }">
            <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
            <material-purchase-order-link v-if="row.purchaseOrder?.no" :no="row.purchaseOrder.no" />
          </el-table-column>
          <el-table-column label="客户" prop="customer.shortName" min-width="100" />
          <el-table-column label="PO号" prop="bulkOrder.po" width="120" :formatter="formatPo" />
          <el-table-column label="订单交期" prop="bulkOrder.deliveryDate" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="订单颜色" prop="bulkOrder.color" width="80" />
          <el-table-column label="订单数量" prop="bulkOrder.totalOrderQuantity" width="90" align="right" :formatter="appGridFormatter.number(0)" />
          <el-table-column label="供应商" prop="supplier.shortName" min-width="120" />
          <el-table-column label="开票品名" prop="material.invoiceName" min-width="150" show-overflow-tooltip />
          <el-table-column label="物料类型" prop="material.category" min-width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)" />
          <el-table-column label="客户指定" prop="isCustomerSpecified" width="90" align="center" :formatter="appGridFormatter.yesOrNo('客户指定', '自主开发')" />
          <el-table-column label="供应商品号" prop="material.supplierArticle" width="120" show-overflow-tooltip />
          <el-table-column label="客户品号" prop="material.customerArticle" width="120" show-overflow-tooltip />
          <el-table-column label="规格" prop="material.specification" width="100" show-overflow-tooltip />
          <el-table-column label="颜色" prop="material.color" width="80" show-overflow-tooltip />
          <el-table-column label="成分" prop="material.composition" min-width="100" show-overflow-tooltip />
          <el-table-column label="采购组" prop="purchasePosition.name" width="100" align="center" />
          <el-table-column label="采购数量" prop="purchaseQuantity" width="100" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="单价" prop="unitPrice" width="80" align="right" />
          <el-table-column label="状态" prop="status" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialPurchaseScheduleStatus)" />
          <el-table-column label="合同" min-width="200" v-slot="{ row }">
            <div v-if="row.contract" class="flex items-center space-x-2">
              <span class="font-medium">{{ row.contract.no }}</span>
              <span v-if="row.purchaseAmount != null" class="text-orange-600 text-xs">
                {{ utils.formatter.money(row.purchaseAmount, { currency: row.currency }) }}
              </span>
            </div>
            <div v-else class="flex items-center space-x-2">
              <span class="text-gray-400">未做合同</span>
              <el-button :icon="Document" link size="small" type="primary" @click="handleCreateContract(row)">做合同</el-button>
            </div>
          </el-table-column>
          <el-table-column label="备注" prop="remark" min-width="120" show-overflow-tooltip />
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="130">
            <el-button-group>
              <el-button :disabled="!MaterialPurchaseScheduleService.canEdit(row)" :icon="Edit" type="primary" @click="handleEdit(row)" />
              <el-button :disabled="!MaterialPurchaseScheduleService.canDelete(row)" :icon="Delete" type="danger" @click="handleDelete(row)" />
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <material-scheduler v-if="currentPlan && scheduleEditor.isVisible" :request="currentPlan" @saved="handleEditSaved" />
  </app-page>
</template>

<script lang="ts" setup>
import { Delete, Document, Edit, RefreshLeft, Search, ShoppingCart } from '@element-plus/icons-vue';
import materialPurchaseScheduleApi from '@/application/api/materialPurchaseScheduleApi.ts';
import type { MaterialPurchaseScheduleDto } from '@/application/model/dto/MaterialPurchaseScheduleDto';
import type { MaterialRequestDto } from '@/application/model/dto/MaterialRequestDto';
import type { MaterialPurchaseScheduleQuery } from '@/application/model/query/MaterialPurchaseScheduleQuery.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppIcon from '@/framework/component/AppIcon.vue';
import utils from '@/framework/util/Utils.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter';
import Notifier from '@/framework/util/Notifier.ts';
import { onMounted, ref, watch } from 'vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import MaterialScheduler from '@/application/view/domain/material/MaterialScheduler.vue';
import MaterialPurchaseScheduleService from '@/application/service/MaterialPurchaseScheduleService.ts';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import { useRouter } from 'vue-router';
import { SystemConsts } from '@/application/common/SystemConsts';
import { SystemPages } from '@/application/common/SystemPages';
import { putQuickActions } from '@/framework/util/QuickActions.ts';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import MaterialPurchaseOrderLink from '@/application/view/support/link/MaterialPurchaseOrderLink.vue';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import purchasePositionApi from '@/application/api/purchasePositionApi.ts';
import type { PurchasePositionDto } from '@/application/model/dto/PurchasePositionDto.ts';
import { useAuthentication } from '@/application/store/AuthStore.ts';

const auth = useAuthentication();

const scheduleGrid = useDataGrid<MaterialPurchaseScheduleDto>();
const scheduleGridParams = useDataGridParams<MaterialPurchaseScheduleQuery>({});
const current = ref<MaterialPurchaseScheduleDto>();
const router = useRouter();
const scheduleEditor = useDataEditor<MaterialPurchaseScheduleDto>();
const currentPlan = ref<MaterialRequestDto | null>(null);
const purchasePositions = ref<PurchasePositionDto[]>([]);

const loadPurchaseRoles = async () => {
  try {
    purchasePositions.value = await purchasePositionApi.list();
  } catch (e) {
    console.error('加载采购组列表失败', e);
  }
};

onMounted(() => {
  loadPurchaseRoles();
});

const querySchedule = async (reset: boolean = false) => {
  try {
    reset && scheduleGridParams.reset();
    scheduleGrid.startLoading();
    const result = await materialPurchaseScheduleApi.query(scheduleGridParams.query, scheduleGrid.pagination);
    scheduleGrid.updatePage(result);
  } finally {
    scheduleGrid.finishLoading();
  }
};

const isFirstLoad = ref(true);

watch(
  () => auth.user,
  user => {
    if (user?.purchasePositionIds && user.purchasePositionIds.length > 0 && !auth.isAnonymous && !auth.user.permissions?.includes('ROLE_admin')) {
      if (!scheduleGridParams.query.purchasePositionIds || scheduleGridParams.query.purchasePositionIds.length === 0) {
        scheduleGridParams.query.purchasePositionIds = user.purchasePositionIds;
      }
    }
    if (isFirstLoad.value) {
      isFirstLoad.value = false;
      querySchedule();
    }
  },
  { immediate: true },
);

const formatPo = (row: MaterialPurchaseScheduleDto) => {
  if (!row.bulkOrder?.po) return '-';
  return row.bulkOrder.poItem ? `${row.bulkOrder.po}-${row.bulkOrder.poItem}` : row.bulkOrder.po;
};

const handleDelete = async (row: MaterialPurchaseScheduleDto) => {
  if (!row.id) {
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该采购计划吗？');
    scheduleGrid.startLoading();
    await materialPurchaseScheduleApi.deleteSchedule(row.id);
    Notifier.messageSuccess('删除成功');
    await querySchedule();
  } finally {
    scheduleGrid.finishLoading();
  }
};

const handleEdit = async (row: MaterialPurchaseScheduleDto) => {
  if (!row.requestId) {
    Notifier.messageWarning('该采购计划无关联物料需求，无法编辑');
    return;
  }
  try {
    currentPlan.value = row;
    scheduleEditor.edit(row);
  } catch (e) {
    Notifier.messageError((e as Error).message || '加载物料需求失败');
  }
};

const handleEditSaved = () => {
  currentPlan.value = null;
  scheduleEditor.close();
  querySchedule();
};

const handleCreateContract = (purchaseSchedule: MaterialPurchaseScheduleDto) => {
  putQuickActions(SystemConsts.quick_action_create_purchase_contract, {
    supplierId: purchaseSchedule.supplierId ?? purchaseSchedule.supplier?.id,
    customerId: purchaseSchedule.customer?.id,
    currency: purchaseSchedule.currency,
    purpose: purchaseSchedule.purpose,
    materialCategory: purchaseSchedule.material?.category,
    isCustomerSpecified: purchaseSchedule.isCustomerSpecified,
    scheduleId: purchaseSchedule.id,
    paymentMethod: purchaseSchedule.supplier?.paymentMethod,
    paymentTerm: purchaseSchedule.supplier?.paymentTerm,
  });
  router.push({ name: SystemPages.purchase_contract_mgr });
};
</script>
