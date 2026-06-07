<template>
  <app-panel :icon="List">
    <template #title>
      <span>采购明细</span>
    </template>
    <template #buttons>
      <el-button :disabled="!props.purchaseOrder?.$action?.edit" :icon="Plus" :loading="loading.isLoading" type="success" @click="handleAddFromMaterialRequest()">从物料需求创建</el-button>
      <el-button :disabled="!props.purchaseOrder?.$action?.edit" :icon="Calendar" :loading="loading.isLoading" type="primary" @click="handleAddSchedule()">添加采购计划</el-button>
    </template>
    <el-table :data="items" border empty-text="暂无合同项目" row-key="id" show-overflow-tooltip native-scrollbar show-summary :summary-method="getSummaries">
      <el-table-column label="计划编号" prop="id" align="center" width="70" />
      <el-table-column v-if="!isPreparePurchase" label="大货订单" min-width="140" v-slot="{ row }">
        <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
      </el-table-column>
      <el-table-column v-if="!isPreparePurchase" label="PO号" width="120" :formatter="formatPo" />
      <el-table-column v-if="!isPreparePurchase" label="订单要求出厂日" prop="bulkOrder.requiredFactoryDate" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
      <el-table-column v-if="!isPreparePurchase" label="订单颜色" prop="bulkOrder.color" width="80" />
      <el-table-column v-if="!isPreparePurchase" label="订单数量" prop="bulkOrder.totalOrderQuantity" width="90" align="right" :formatter="appGridFormatter.number(0)" />
      <el-table-column label="生产工厂" prop="factory.shortName" width="120" />
      <el-table-column label="供应商" prop="supplier.shortName" min-width="120" />
      <el-table-column label="开票品名" prop="material.invoiceName" min-width="150" show-overflow-tooltip />
      <el-table-column label="物料类型" prop="material.category" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)" />
      <el-table-column label="客户指定" prop="isCustomerSpecified" width="90" align="center" :formatter="appGridFormatter.boolean('客户指定', '自主开发')" />
      <el-table-column label="供应商品号" prop="material.supplierArticle" width="120" show-overflow-tooltip />
      <el-table-column label="客户品号" prop="material.customerArticle" width="120" show-overflow-tooltip />
      <el-table-column label="规格" prop="material.specification" width="100" show-overflow-tooltip />
      <el-table-column label="物料颜色" prop="material.color" width="80" show-overflow-tooltip />
      <el-table-column label="成分" prop="material.composition" min-width="100" show-overflow-tooltip />
      <el-table-column label="采购组" prop="purchasePosition.name" width="100" align="center" />
      <el-table-column label="采购数量" prop="purchaseQuantity" width="100" align="right" :formatter="appGridFormatter.number(2)" />
      <el-table-column label="单价" prop="unitPrice" width="80" align="right" />
      <el-table-column label="金额" prop="purchaseAmount" width="110" align="right" :formatter="appGridFormatter.moneyFromRow(() => props.purchaseOrder?.currency)" />
      <el-table-column label="状态" prop="status" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.PurchaseScheduleStatus)" />
      <el-table-column v-slot="{ row }" align="center" fixed="right" label="操作" width="80">
        <el-button :disabled="!props.purchaseOrder?.$action?.edit" :icon="Delete" :loading="loading.isLoading" type="danger" @click="handleDeleteItem(row)">删除</el-button>
      </el-table-column>
</el-table>
</app-panel>
  <el-dialog v-model="showScheduleSelector" :close-on-click-modal="false" title="选择采购计划" width="1360px" align-center>
    <div class="mb-4">
      <el-button :icon="Refresh" :loading="scheduleGrid.isLoading" type="primary" @click="loadSchedulesForSelector">刷新</el-button>
    </div>
    <div class="h-200">
      <el-table ref="scheduleTable" height="100%" :data="scheduleGrid.rows" border empty-text="暂无可选择的物料计划" row-key="id" show-overflow-tooltip @selection-change="(selection: PurchaseScheduleDto[]) => scheduleGrid.select(selection)" @row-click="handleScheduleRowClick">
        <el-table-column align="center" type="selection" width="55" />
        <el-table-column label="ID" prop="id" align="center" width="60" />
        <el-table-column v-slot="{ row }" label="大货订单/采购申请" min-width="140">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
          <purchase-order-link v-if="row.purchaseOrder?.no" :no="row.purchaseOrder.no" />
        </el-table-column>
        <el-table-column label="PO号" width="120" :formatter="formatPo" />
<el-table-column label="订单要求出厂日" prop="bulkOrder.requiredFactoryDate" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
        <el-table-column label="订单颜色" prop="bulkOrder.color" width="80" />
        <el-table-column label="订单数量" prop="bulkOrder.totalOrderQuantity" width="90" align="right" :formatter="appGridFormatter.number(0)" />
        <el-table-column label="生产工厂" prop="factory.shortName" width="120" />
        <el-table-column label="供应商" prop="supplier.shortName" min-width="120" />
        <el-table-column label="开票品名" prop="material.invoiceName" min-width="150" show-overflow-tooltip />
        <el-table-column label="供应商品号" prop="material.supplierArticle" width="120" show-overflow-tooltip />
        <el-table-column label="客户品号" prop="material.customerArticle" width="120" show-overflow-tooltip />
        <el-table-column label="规格" prop="material.specification" width="100" show-overflow-tooltip />
        <el-table-column label="颜色" prop="material.color" width="80" show-overflow-tooltip />
        <el-table-column label="成分" prop="material.composition" min-width="100" show-overflow-tooltip />
        <el-table-column label="采购数量" prop="purchaseQuantity" width="100" align="right" :formatter="appGridFormatter.number(2)" />
        <el-table-column label="单价" prop="unitPrice" width="100" align="right" />
        <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.PurchaseScheduleStatus)" />
        <el-table-column label="计划金额" :formatter="appGridFormatter.moneyFromRow((row: PurchaseScheduleDto) => row.currency)" align="right" prop="purchaseAmount" width="110" />
      </el-table>
    </div>
    <template #footer>
      <div class="flex justify-between items-center">
        <span class="text-gray-600">已选择 {{ scheduleGrid.selection.length }} 个物料计划</span>
        <div class="flex gap-2">
          <el-button @click="showScheduleSelector = false">取消</el-button>
          <el-button :disabled="scheduleGrid.selection.length === 0" type="primary" @click="handleConfirmScheduleSelect">确定 ({{ scheduleGrid.selection.length }})</el-button>
        </div>
      </div>
    </template>
  </el-dialog>

  <el-dialog v-model="showMaterialRequestSelector" :close-on-click-modal="false" title="从物料需求创建采购计划" width="1360px" align-center destroy-on-close append-to-body>
    <div class="mb-2">
      <div class="flex items-center gap-2 mb-2">
        <el-button :icon="Refresh" :loading="requestGrid.isLoading" type="primary" @click="loadMaterialRequestsForSelector">刷新</el-button>
        <div class="flex items-center gap-2">
          <span class="text-gray-600">显示已采购物料</span>
          <el-switch v-model="queryParams.includePurchased" @change="loadMaterialRequestsForSelector" />
        </div>
      </div>
      <div class="flex items-center gap-2">
        <el-input v-model.trim="queryParams.po" clearable placeholder="客户订单号" class="w-150" @keyup.enter="loadMaterialRequestsForSelector" />
        <el-input v-model.trim="queryParams.poItem" clearable placeholder="客户子单号" class="w-150" @keyup.enter="loadMaterialRequestsForSelector" />
        <style-select-v2 v-model="queryParams.styleId" clearable placeholder="全部款式" class="w-150" @change="loadMaterialRequestsForSelector" />
        <factory-select-v2 v-model="queryParams.factoryId" clearable placeholder="全部工厂" class="w-150" @change="loadMaterialRequestsForSelector" />
        <el-button :icon="Search" type="primary" @click="loadMaterialRequestsForSelector">查询</el-button>
        <el-button :icon="RefreshLeft" @click="resetQueryParams">重置</el-button>
      </div>
    </div>
    <el-table ref="requestTable" height="460" :data="requestGrid.rows" border empty-text="暂无可选择的物料需求" row-key="id" native-scrollbar show-overflow-tooltip @selection-change="(selection: MaterialRequestDto[]) => requestGrid.select(selection)">
      <el-table-column align="center" type="selection" width="55"  fixed="left"/>
      <el-table-column label="大货订单" min-width="140" v-slot="{ row }">
        <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
      </el-table-column>
      <el-table-column label="PO号" width="120" v-slot="{ row }">
        {{ formatMaterialRequestPo(row) }}
      </el-table-column>
      <el-table-column label="订单要求出厂日" prop="bulkOrder.requiredFactoryDate" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
      <el-table-column label="订单颜色" prop="bulkOrder.color" width="80" />
      <el-table-column label="订单数量" prop="bulkOrder.totalOrderQuantity" width="90" align="right" :formatter="appGridFormatter.number(0)" />
      <el-table-column label="生产工厂" width="120" prop="factory.shortName"/>
      <el-table-column label="物料ID" prop="material.id" width="100" show-overflow-tooltip />
      <el-table-column label="开票品名" prop="material.invoiceName" min-width="150" show-overflow-tooltip />
      <el-table-column label="物料类型" prop="material.category" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)" />
      <el-table-column label="客户指定" prop="isCustomerSpecified" width="90" align="center" :formatter="appGridFormatter.boolean('客户指定', '自主开发')" />
      <el-table-column label="供应商品号" prop="material.supplierArticle" width="120" show-overflow-tooltip />
      <el-table-column label="客户品号" prop="material.customerArticle" width="120" show-overflow-tooltip />
      <el-table-column label="规格" prop="material.specification" width="100" show-overflow-tooltip />
      <el-table-column label="物料颜色" prop="material.color" width="80" show-overflow-tooltip />
      <el-table-column label="成分" prop="material.composition" min-width="100" show-overflow-tooltip />
      <el-table-column label="采购组" prop="bulkMaterial.purchasePosition.name" width="100" align="center" />
      <el-table-column label="需求量" prop="demandQty" width="100" align="right" :formatter="appGridFormatter.number(2)" />
      <el-table-column label="已采购" prop="purchaseQty" width="100" align="right" :formatter="appGridFormatter.number(2)" />
      <el-table-column label="已调拨" prop="transferQty" width="100" align="right" :formatter="appGridFormatter.number(2)" />
      <el-table-column label="待采购" prop="pendingQty" width="100" align="right" :formatter="appGridFormatter.number(2)" />
      <el-table-column label="采购数量" width="120" align="right" v-slot="{ row }" fixed="right">
        <el-input-number v-model="row.purchaseQuantity" :min="0" :precision="2" :controls="false" size="small" class="w-full" @change="handleQuantityChange(row)" />
      </el-table-column>
      <el-table-column label="价格" width="150" align="center" v-slot="{ row }" fixed="right">
        <material-price-select v-model="row.materialPriceId" :material-id="row.material?.id" :currency="props.purchaseOrder?.currency" size="small" @select="(price) => handlePriceSelect(row, price)" />
      </el-table-column>
      <el-table-column label="总金额" width="110" align="right" v-slot="{ row }" fixed="right">
        <span v-if="row.selectedPrice?.price && row.purchaseQuantity && row.purchaseQuantity > 0" class="text-green-600 font-semibold">
          {{ utils.formatter.money(row.purchaseQuantity * row.selectedPrice.price, { currency: row.selectedPrice.currency || 'CNY', digits: 2 }) }}
        </span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
    </el-table>
    <template #footer>
      <div class="flex justify-between items-center">
        <span class="text-gray-600">已选择 {{ requestGrid.selection.length }} 个物料需求</span>
        <div class="flex gap-2">
          <el-button @click="showMaterialRequestSelector = false">取消</el-button>
          <el-button :disabled="requestGrid.selection.length === 0 || !isValidSelection" :loading="submitting" type="primary" @click="handleConfirmMaterialRequestSelect">确定创建 ({{ requestGrid.selection.length }})</el-button>
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { computed, reactive, ref, useTemplateRef, watch } from 'vue';
import { Calendar, Delete, List, Plus, Refresh, RefreshLeft, Search } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import purchaseOrderApi from '@/application/api/purchaseOrderApi.ts';
import Notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import type { PurchaseScheduleDto } from '@/application/model/dto/PurchaseScheduleDto';
import type { MaterialRequestDto } from '@/application/model/dto/MaterialRequestDto';
import type { MaterialPriceDto } from '@/application/model/dto/MaterialPriceDto';
import type { CreateScheduleFromRequestCommandDto } from '@/application/model/command/CreateScheduleFromRequestCommandDto';
import type { AvailableMaterialRequestQuery } from '@/application/model/query/AvailableMaterialRequestQuery';
import { get } from '@vueuse/core';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import type { PurchaseOrderDto } from '@/application/model/dto/PurchaseOrderDto.ts';
import PurchaseOrderLink from "@/application/view/support/link/PurchaseOrderLink.vue";
import PurchasePurpose from '@/application/model/enums/PurchasePurpose.ts';
import MaterialPriceSelect from '@/application/view/domain/material/select/MaterialPriceSelect.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import utils from '@/framework/util/Utils.ts';

const props = defineProps<{
  purchaseOrder?: PurchaseOrderDto;
}>();

const emits = defineEmits(['saved']);

const loading = useLoading();
const items = ref<PurchaseScheduleDto[]>([]);
const showScheduleSelector = ref(false);
const scheduleGrid = useDataGrid<PurchaseScheduleDto>();
const scheduleTable = useTemplateRef<{ toggleRowSelection: (row: PurchaseScheduleDto) => void }>('scheduleTable');
const isPreparePurchase = computed(() => props.purchaseOrder?.purpose === PurchasePurpose.PREPARE.name);

const showMaterialRequestSelector = ref(false);
const requestGrid = useDataGrid<MaterialRequestDto>();
const requestTable = useTemplateRef<{ toggleRowSelection: (row: MaterialRequestDto) => void }>('requestTable');
const submitting = ref(false);

const queryParams = reactive<AvailableMaterialRequestQuery>({
  includePurchased: false,
  po: undefined,
  poItem: undefined,
  styleId: undefined,
  factoryId: undefined
});

const isValidSelection = computed(() => {
  return requestGrid.selection.every(row =>
    row.purchaseQuantity != null && row.purchaseQuantity > 0 && row.materialPriceId != null
  );
});

const formatPo = (row: PurchaseScheduleDto) => {
  if (!row.bulkOrder?.po) return '';
  return row.bulkOrder.poItem ? `${row.bulkOrder.po}-${row.bulkOrder.poItem}` : row.bulkOrder.po;
};

const handleAddSchedule = () => {
  if (!props.purchaseOrder?.id) {
    Notifier.messageWarning('请先保存合同');
    return;
  }
  showScheduleSelector.value = true;
};

const loadItems = async () => {
  if (!props.purchaseOrder?.id) {
    items.value = [];
    return;
  }
  try {
    const rows = await purchaseOrderApi.listSchedules(props.purchaseOrder.id);
    items.value = rows || [];
  } catch (e) {
    console.error('加载采购明细失败:', e);
    items.value = [];
  }
};

const loadSchedulesForSelector = async () => {
  if (!props.purchaseOrder?.id) {
    Notifier.messageWarning('请先保存合同');
    return;
  }
  try {
    scheduleGrid.startLoading();
    const rows = await purchaseOrderApi.queryAvailableSchedules(props.purchaseOrder.id);
    scheduleGrid.updateRows(rows || []);
  } catch (error) {
    console.error('加载物料计划失败:', error);
    Notifier.messageError('加载物料计划失败');
  } finally {
    scheduleGrid.finishLoading();
  }
};

const handleScheduleRowClick = (row: PurchaseScheduleDto) => {
  get(scheduleTable)?.toggleRowSelection(row);
};

const handleConfirmScheduleSelect = async () => {
  const selectedSchedules = scheduleGrid.selection;
  if (selectedSchedules.length === 0) {
    Notifier.messageWarning('请选择要添加的物料计划');
    return;
  }

  if (!props.purchaseOrder?.id) {
    Notifier.messageWarning('请先保存合同');
    return;
  }

  try {
    loading.startLoading();
    const scheduleIds = selectedSchedules.map(schedule => schedule.id!).filter(id => id != null);
    await purchaseOrderApi.addItemsFromSchedules(props.purchaseOrder.id, scheduleIds);
    Notifier.messageSuccess('添加成功');
    showScheduleSelector.value = false;
    await loadItems();
    emits('saved');
  } finally {
    loading.finishLoading();
  }
};

const handleDeleteItem = async (row: PurchaseScheduleDto) => {
  if (!row.id || !props.purchaseOrder?.id) {
    return;
  }
  await Notifier.messageConfirm('确认删除该合同项吗？');
  try {
    loading.startLoading();
    await purchaseOrderApi.removeItem(props.purchaseOrder.id, row.id);
    Notifier.messageSuccess('删除成功');
    await loadItems();
    emits('saved');
  } finally {
    loading.finishLoading();
  }
};

const formatMaterialRequestPo = (row: MaterialRequestDto) => {
  if (!row.bulkOrder?.po) return '';
  return row.bulkOrder.poItem ? `${row.bulkOrder.po}-${row.bulkOrder.poItem}` : row.bulkOrder.po;
};

const handleAddFromMaterialRequest = () => {
  if (!props.purchaseOrder?.id) {
    Notifier.messageWarning('请先保存合同');
    return;
  }
  showMaterialRequestSelector.value = true;
};

const loadMaterialRequestsForSelector = async () => {
  if (!props.purchaseOrder?.id) {
    Notifier.messageWarning('请先保存合同');
    return;
  }
  try {
    requestGrid.startLoading();
    const rows = await purchaseOrderApi.queryAvailableMaterialRequests(props.purchaseOrder.id, queryParams);
    requestGrid.updateRows(rows || []);
  } catch (error) {
    console.error('加载物料需求失败:', error);
    Notifier.messageError('加载物料需求失败');
  } finally {
    requestGrid.finishLoading();
  }
};

const resetQueryParams = () => {
  queryParams.includePurchased = false;
  queryParams.po = undefined;
  queryParams.poItem = undefined;
  queryParams.styleId = undefined;
  queryParams.factoryId = undefined;
  loadMaterialRequestsForSelector();
};

const handleQuantityChange = (row: MaterialRequestDto) => {
  if (!row.purchaseQuantity || row.purchaseQuantity <= 0) {
    row.purchaseQuantity = row.pendingQty || 0;
  }
};

const handlePriceSelect = (row: MaterialRequestDto, price: MaterialPriceDto | undefined) => {
  row.selectedPrice = price || undefined;
};

const handleConfirmMaterialRequestSelect = async () => {
  if (!props.purchaseOrder?.id) {
    Notifier.messageWarning('请先保存合同');
    return;
  }

  if (requestGrid.selection.length === 0) {
    Notifier.messageWarning('请选择要创建的物料需求');
    return;
  }

  if (!isValidSelection.value) {
    Notifier.messageWarning('请确保所有物料需求都填写了数量和价格');
    return;
  }

  try {
    submitting.value = true;
    const commands: CreateScheduleFromRequestCommandDto[] = requestGrid.selection.map(row => ({
      requestId: row.id!,
      materialPriceId: row.materialPriceId,
      purchaseQuantity: row.purchaseQuantity,
    }));
    await purchaseOrderApi.createSchedulesFromRequests(props.purchaseOrder.id, commands);
    Notifier.messageSuccess('创建成功');
    showMaterialRequestSelector.value = false;
    await loadItems();
    emits('saved');
  } catch (error) {
    console.error('创建采购计划失败:', error);
    Notifier.messageError('创建采购计划失败');
  } finally {
    submitting.value = false;
  }
};

watch(
  () => showScheduleSelector.value,
  show => {
    if (show) {
      loadSchedulesForSelector();
    } else {
      scheduleGrid.clear();
    }
  },
);

watch(
  () => showMaterialRequestSelector.value,
  show => {
    if (show) {
      resetQueryParams();
    } else {
      requestGrid.clear();
    }
  },
);

watch(
  () => requestGrid.selection,
  selection => {
    selection.forEach(row => {
      if (!row.purchaseQuantity) {
        row.purchaseQuantity = row.pendingQty || 0;
      }
    });
  },
  { deep: true },
);

watch(() => props.purchaseOrder?.version, loadItems, { immediate: true });

const getSummaries = (param: any) => {
  const { columns, data } = param;
  const sums: string[] = [];

  columns.forEach((column: any, index: number) => {
    // 第一列显示"合计"
    if (index === 0) {
      sums[index] = '合计';
      return;
    }

    // 数量列显示数量合计（使用 label 判断）
    if (column.label === '采购数量') {
      if (!data || data.length === 0) {
        sums[index] = '';
        return;
      }
      const values = data.map((item: PurchaseScheduleDto) => Number(item.purchaseQuantity) || 0);
      const sum = values.reduce((prev: number, curr: number) => prev + curr, 0);
      sums[index] = utils.formatter.number(sum, { digits: 2 });
    }
    // 单价列显示空（单价不应该合计）
    else if (column.label === '单价') {
      sums[index] = '';
    }
    // 金额列显示金额合计（使用 label 判断）
    else if (column.label === '金额') {
      if (!data || data.length === 0) {
        sums[index] = '';
        return;
      }
      const values = data.map((item: PurchaseScheduleDto) => Number(item.purchaseAmount) || 0);
      const sum = values.reduce((prev: number, curr: number) => prev + curr, 0);
      sums[index] = utils.formatter.money(sum, { currency: props.purchaseOrder?.currency || 'CNY' });
    }
    else {
      // 其他列显示空
      sums[index] = '';
    }
  });

  return sums;
};
</script>
