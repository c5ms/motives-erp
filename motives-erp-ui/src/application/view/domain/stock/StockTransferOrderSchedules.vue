<template>
  <app-panel :icon="List" title="调拨明细">
    <template #buttons>
      <el-button :disabled="!canAdd()" :icon="Plus" :loading="loading.isLoading" type="primary" @click="handleAdd">添加调拨计划</el-button>
    </template>
    <el-table :data="items" border empty-text="暂无调拨明细" row-key="id" show-overflow-tooltip>
      <el-table-column label="ID" prop="id" align="center" width="70" />
      <el-table-column label="状态" prop="transferStatus" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialTransferScheduleStatus)" />
      <el-table-column label="客户" prop="customer.shortName" min-width="100" />
      <el-table-column label="大货订单" min-width="140" v-slot="{ row }">
        <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
      </el-table-column>
      <el-table-column label="供应商" prop="supplier.shortName" min-width="120" />
      <el-table-column label="开票品名" prop="material.invoiceName" min-width="150" />
      <el-table-column label="供应商品号" prop="material.supplierArticle" width="120" />
      <el-table-column label="客户品号" prop="material.customerArticle" width="120" />
      <el-table-column label="规格" prop="material.specification" width="100" />
      <el-table-column label="颜色" prop="material.color" width="80" />
      <el-table-column label="成分" prop="material.composition" min-width="100" />
      <el-table-column label="调出工厂" prop="originalFactory.shortName" width="100" />
      <el-table-column label="调入工厂" prop="receiveFactory.shortName" width="100" />
      <el-table-column label="产线" width="80" align="center" v-slot="{ row }">
        <span v-if="row.productionMaterialRequest">{{ row.productionMaterialRequest.factory?.shortName ?? '-' }}</span>
        <span v-else class="text-orange-500">未分配</span>
      </el-table-column>
      <el-table-column label="生产需求" width="140" align="right" v-slot="{ row }">
        <span v-if="row.productionMaterialRequest">{{ formatDualUnitQty(row.productionMaterialRequest.productionDemandQty, row.material, true) }}</span>
        <span v-else>-</span>
      </el-table-column>
      <el-table-column label="采购需求" width="140" align="right" v-slot="{ row }">
        <span v-if="row.productionMaterialRequest">{{ formatDualUnitQty(row.productionMaterialRequest.purchaseDemandQty, row.material, true) }}</span>
        <span v-else>-</span>
      </el-table-column>
      <el-table-column label="已收数量" width="140" align="right" v-slot="{ row }">
        <span v-if="row.productionMaterialRequest">{{ formatDualUnitQty(row.productionMaterialRequest.receivedQty, row.material, true) }}</span>
        <span v-else>-</span>
      </el-table-column>
      <el-table-column label="待收数量" width="140" align="right" v-slot="{ row }">
        <span v-if="row.productionMaterialRequest">{{ formatDualUnitQty((row.productionMaterialRequest.purchaseDemandQty ?? 0) - (row.productionMaterialRequest.receivedQty ?? 0), row.material, true) }}</span>
        <span v-else>-</span>
      </el-table-column>
      <el-table-column label="调拨数量" width="140" align="right" v-slot="{ row }">
        <span>{{ formatDualUnitQty(row.transferQty, row.material, false) }}</span>
      </el-table-column>
      <el-table-column label="单价" width="100" align="right" v-slot="{ row }">
        {{ row.unitPrice ?? '-' }} {{ row.currency ?? '' }}
      </el-table-column>
      <el-table-column label="备注" prop="remark" min-width="120" />
      <el-table-column v-if="canOperate()" align="center" fixed="right" label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="handleAllocate(row)">
            {{ row.productionMaterialRequest ? '修改产线' : '分配产线' }}
          </el-button>
          <el-button size="small" type="danger" @click="handleRemove(row)">移除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showSelector" :close-on-click-modal="false" title="选择可调拨计划" width="1400px" align-center>
      <div class="mb-2">
        <el-button :icon="Refresh" :loading="availableGrid.isLoading" type="primary" @click="loadAvailable">刷新</el-button>
      </div>
      <el-table :data="availableGrid.rows" border empty-text="暂无可添加的调拨计划（未关联调拨单的、带 stockId 的计划）" highlight-current-row row-key="id" height="400" show-overflow-tooltip @selection-change="(selection: MaterialTransferScheduleDto[]) => availableGrid.select(selection)">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="ID" prop="id" width="70" align="center" />
        <el-table-column label="状态" prop="transferStatus" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialTransferScheduleStatus)" />
        <el-table-column label="客户" prop="customer.shortName" min-width="100" />
        <el-table-column label="大货订单" min-width="140" v-slot="{ row }">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
        </el-table-column>
        <el-table-column label="供应商" prop="supplier.shortName" min-width="120" />
        <el-table-column label="开票品名" prop="material.invoiceName" min-width="150" />
        <el-table-column label="供应商品号" prop="material.supplierArticle" width="120" />
        <el-table-column label="客户品号" prop="material.customerArticle" width="120" />
        <el-table-column label="规格" prop="material.specification" width="100" />
        <el-table-column label="颜色" prop="material.color" width="80" />
        <el-table-column label="成分" prop="material.composition" min-width="100" />
        <el-table-column label="调出工厂" prop="originalFactory.shortName" width="100" />
        <el-table-column label="调入工厂" prop="receiveFactory.shortName" width="100" />
        <el-table-column label="调拨数量" width="140" align="right" v-slot="{ row }">
        <span>{{ formatDualUnitQty(row.transferQty, row.material, false) }}</span>
      </el-table-column>
        <el-table-column label="单价" width="100" align="right" v-slot="{ row }">
          {{ row.unitPrice ?? '-' }} {{ row.currency ?? '' }}
        </el-table-column>
        <el-table-column label="备注" prop="remark" min-width="120" />
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选 {{ availableGrid.selection.length }} 条</span>
          <div class="flex gap-2">
            <el-button @click="showSelector = false">取消</el-button>
            <el-button :disabled="availableGrid.selection.length === 0" type="primary" @click="handleConfirmSelect">确定</el-button>
          </div>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="showPmrSelector" :close-on-click-modal="false" title="选择产线物料需求" width="1000px" align-center>
      <div v-if="currentSchedule" class="mb-2 text-gray-600">
        调拨计划 #{{ currentSchedule.id }} - {{ currentSchedule.material?.invoiceName ?? '-' }}
        <span class="ml-2">（需求范围：BOM物料 + 大货订单）</span>
      </div>
      <el-table :data="pmrList" border empty-text="暂无可选的产线物料需求" highlight-current-row height="300" show-overflow-tooltip
        :loading="pmrLoading" @current-change="handlePmrSelect">
<el-table-column label="工厂" prop="factory.shortName" width="80" />
      <el-table-column label="大货订单" prop="bulkOrder.no" width="120" />
      <el-table-column label="生产需求" width="140" align="right" v-slot="{ row }">
        <span>{{ formatDualUnitQty(row.productionDemandQty, currentSchedule?.material, true) }}</span>
      </el-table-column>
      <el-table-column label="采购需求" width="140" align="right" v-slot="{ row }">
        <span>{{ formatDualUnitQty(row.purchaseDemandQty, currentSchedule?.material, true) }}</span>
      </el-table-column>
      <el-table-column label="已收数量" width="140" align="right" v-slot="{ row }">
        <span>{{ formatDualUnitQty(row.receivedQty, currentSchedule?.material, true) }}</span>
      </el-table-column>
      <el-table-column label="待收数量" width="140" align="right" v-slot="{ row }">
        <span>{{ formatDualUnitQty((row.purchaseDemandQty ?? 0) - (row.receivedQty ?? 0), currentSchedule?.material, true) }}</span>
      </el-table-column>
      </el-table>
      <template #footer>
        <div class="flex gap-2">
          <el-button @click="showPmrSelector = false">取消</el-button>
          <el-button :disabled="!selectedPmr" type="primary" :loading="loading.isLoading" @click="handleConfirmPmr">确认分配</el-button>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import {ref, watch} from 'vue';
import {List, Plus, Refresh} from '@element-plus/icons-vue';
import stockTransferOrderApi from '@/application/api/stockTransferOrderApi.ts';
import materialTransferScheduleApi from '@/application/api/materialTransferScheduleApi.ts';
import type {MaterialTransferScheduleDto} from '@/application/model/dto/MaterialTransferScheduleDto.ts';
import type {ProductionMaterialRequestDto} from '@/application/model/dto/ProductionMaterialRequestDto.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import {useLoading} from '@/framework/util/UseLoading.ts';
import Notifier from '@/framework/util/Notifier.ts';
import AppPanel from '@/framework/component/AppPanel.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import {formatDualUnitQty} from '@/application/util/MaterialQtyFormatter.ts';

const props = defineProps<{
  orderId: number;
  orderStatus?: string;
}>();

const emits = defineEmits<{ saved: [] }>();

const DRAFT = 'DRAFT';
const canAdd = () => props.orderStatus === DRAFT && !!props.orderId;
const canRemove = () => props.orderStatus === DRAFT && !!props.orderId;
const canOperate = () => props.orderStatus === DRAFT && !!props.orderId;

const loading = useLoading();
const items = ref<MaterialTransferScheduleDto[]>([]);
const showSelector = ref(false);
const availableGrid = useDataGrid<MaterialTransferScheduleDto>();

const showPmrSelector = ref(false);
const pmrList = ref<ProductionMaterialRequestDto[]>([]);
const pmrLoading = ref(false);
const currentSchedule = ref<MaterialTransferScheduleDto | null>(null);
const selectedPmr = ref<ProductionMaterialRequestDto | null>(null);

const loadItems = async () => {
  if (!props.orderId) {
    items.value = [];
    return;
  }
  try {
    items.value = (await stockTransferOrderApi.listSchedules(props.orderId)) ?? [];
  } catch {
    items.value = [];
  }
};

const loadAvailable = async () => {
  if (!props.orderId) return;
  try {
    availableGrid.startLoading();
    const rows = await stockTransferOrderApi.queryAvailableSchedules(props.orderId);
    availableGrid.updateRows(rows ?? []);
  } catch {
    availableGrid.clear();
  } finally {
    availableGrid.finishLoading();
  }
};

const handleAdd = () => {
  showSelector.value = true;
};

const handleConfirmSelect = async () => {
  const selection = availableGrid.selection;
  if (selection.length === 0) return;
  try {
    loading.startLoading();
    await stockTransferOrderApi.addItemsFromSchedules(props.orderId, selection.map(r => r.id!).filter(Boolean));
    Notifier.messageSuccess('已添加');
    showSelector.value = false;
    await loadItems();
    emits('saved');
  } finally {
    loading.finishLoading();
  }
};

const handleRemove = async (row: MaterialTransferScheduleDto) => {
  if (!row.id || !canRemove()) return;
  await Notifier.messageConfirm('确认从本单移除该调拨计划？');
  try {
    loading.startLoading();
    await stockTransferOrderApi.removeItem(props.orderId, row.id);
    Notifier.messageSuccess('已移除');
    await loadItems();
    emits('saved');
  } finally {
    loading.finishLoading();
  }
};

const handleAllocate = async (row: MaterialTransferScheduleDto) => {
  if (!row.id) return;
  currentSchedule.value = row;
  selectedPmr.value = null;
  pmrList.value = [];
  showPmrSelector.value = true;

  try {
    pmrLoading.value = true;
    pmrList.value = await materialTransferScheduleApi.queryAvailableForAllocation(row.id) ?? [];
  } catch {
    pmrList.value = [];
  } finally {
    pmrLoading.value = false;
  }
};

const handlePmrSelect = (pmr: ProductionMaterialRequestDto | null) => {
  selectedPmr.value = pmr;
};

const handleConfirmPmr = async () => {
  if (!currentSchedule.value?.id || !selectedPmr.value?.id) return;
  try {
    loading.startLoading();
    const updated = await materialTransferScheduleApi.updateProductionMaterialRequest(
      currentSchedule.value.id,
      selectedPmr.value.id
    );
    const idx = items.value.findIndex(i => i.id === updated.id);
    if (idx >= 0) {
      items.value[idx] = updated;
    }
    Notifier.messageSuccess('已分配产线');
    showPmrSelector.value = false;
    emits('saved');
  } finally {
    loading.finishLoading();
  }
};

watch(() => props.orderId, loadItems, { immediate: true });
watch(showSelector, v => {
  if (v) loadAvailable();
  else availableGrid.clear();
});
</script>
