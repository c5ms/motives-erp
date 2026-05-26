<template>
  <app-panel :is-loading="loading.isLoading" :icon="List">
    <template #title>
      <span>出口物料</span>
      <span v-if="editableItems.length" class="ml-2 text-gray-500">（{{ editableItems.length }} 条）</span>
    </template>
    <template #buttons>
      <el-button-group>
        <template v-if="!isAnyEditing">
          <el-button v-if="canEdit" :icon="Plus" :loading="loading.isLoading" type="primary" @click="showReceiptItemSelector = true">添加物料</el-button>
          <el-button v-if="canEdit" :icon="Edit" :loading="loading.isLoading" type="success" @click="startEditAll()">编辑</el-button>
          <el-button v-if="canAllocateFees" :icon="Coin" :loading="isAllocating" type="warning" @click="handleAllocateFees">费用分摊</el-button>
          <el-button :icon="Operation" :loading="loading.isLoading" type="warning" @click="handleRecalculatePrices">价格计算</el-button>
          <el-button :icon="Refresh" :loading="loading.isLoading" @click="loadMaterials">刷新</el-button>
        </template>
        <template v-else>
          <el-button :icon="Check" :loading="loading.isLoading" type="primary" @click="handleSave">保存</el-button>
          <el-button :icon="Close" :loading="loading.isLoading" @click="cancelEdit()">取消</el-button>
        </template>
      </el-button-group>
    </template>
    <el-table :data="editableItems" border empty-text="暂无出口物料" row-key="item.id" show-overflow-tooltip native-scrollbar>
      <el-table-column label="批次号" prop="item.materialBatch.id" width="60" />
      <el-table-column label="出运状态" width="90" align="center">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.ShipmentProgress" :value="row.item.materialBatch?.shipmentProgress" />
        </template>
      </el-table-column>
      <el-table-column label="报关状态" width="90" align="center">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.ExportProgress" :value="row.item.materialBatch?.exportProgress" />
        </template>
      </el-table-column>
      <el-table-column label="收料单号" width="120">
        <template #default="{ row }">{{ row.item.materialBatch?.materialReceiptNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="物料" min-width="140" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.material?.invoiceName ?? row.item.material?.code ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="供应商品号" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.material?.supplierArticle ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="大货订单" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.bulkOrder?.no ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="款式" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.style?.styleNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="合同" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.purchaseOrder?.no ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="供应商" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.supplier?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="往来账户" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.company?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="客户" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.customer?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="收料工厂" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.receiveFactory?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="加贸手册号" width="130" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.emlHead?.emlNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="出口数量" prop="item.exportQuantity" width="110" align="right">
        <template #default="{ row }">
          <rich-cell-editor v-model="row.item.exportQuantity" :is-editing="row.isEditing && canEdit" :precision="3" type="number" @change="markChanged(row)" />
        </template>
      </el-table-column>
      <el-table-column label="品牌" prop="item.brand" width="120" show-overflow-tooltip>
        <template #default="{ row }">
          <rich-cell-editor v-model="row.item.brand" :is-editing="row.isEditing && canEdit" type="text" @change="markChanged(row)" />
        </template>
      </el-table-column>
      <el-table-column label="境内货源地" prop="item.inlandOrigin" width="140" show-overflow-tooltip>
        <template #default="{ row }">
          <rich-cell-editor v-model="row.item.inlandOrigin" :is-editing="row.isEditing && canEdit" type="text" @change="markChanged(row)" />
        </template>
      </el-table-column>
      <el-table-column label="海关编码" prop="item.hsCode" width="110" show-overflow-tooltip>
        <template #default="{ row }">
          <rich-cell-editor v-model="row.item.hsCode" :is-editing="row.isEditing && canEdit" type="text" @change="markChanged(row)" />
        </template>
      </el-table-column>
      <el-table-column label="总毛重" prop="item.totalGrossWeight" width="90" align="right">
        <template #default="{ row }">
          <rich-cell-editor v-model="row.item.totalGrossWeight" :is-editing="row.isEditing && canEdit" :precision="3" type="number" @change="markChanged(row)" />
        </template>
      </el-table-column>
      <el-table-column label="总净重" prop="item.totalNetWeight" width="90" align="right">
        <template #default="{ row }">
          <rich-cell-editor v-model="row.item.totalNetWeight" :is-editing="row.isEditing && canEdit" :precision="3" type="number" @change="markChanged(row)" />
        </template>
      </el-table-column>
      <el-table-column label="总体积" prop="item.totalVolume" width="90" align="right">
        <template #default="{ row }">
          <rich-cell-editor v-model="row.item.totalVolume" :is-editing="row.isEditing && canEdit" :precision="3" type="number" @change="markChanged(row)" />
        </template>
      </el-table-column>
      <el-table-column label="总件数" prop="item.totalPackages" width="80" align="right">
        <template #default="{ row }">
          <rich-cell-editor v-model="row.item.totalPackages" :is-editing="row.isEditing && canEdit" :precision="0" type="number" @change="markChanged(row)" />
        </template>
      </el-table-column>
      <el-table-column label="包装方式" prop="item.packagingMethod" width="100" show-overflow-tooltip>
        <template #default="{ row }">
          <rich-cell-editor v-model="row.item.packagingMethod" :is-editing="row.isEditing && canEdit" type="text" @change="markChanged(row)" />
        </template>
      </el-table-column>
      <el-table-column label="采购单位" prop="item.material.purchaseUnit" width="85" align="center" :formatter="appGridFormatter.dict(BizDictionary.MaterialUnit)" />
      <el-table-column label="采购币种" prop="item.purchaseCurrency" width="72" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
      <el-table-column label="成本单价" prop="item.costUnitPrice" width="95" align="right" :formatter="appGridFormatter.moneyFromRow(row => row.item.purchaseOrder?.currency)" />
      <el-table-column label="成本率" prop="item.costRate" width="80" align="right" :formatter="appGridFormatter.percent(2)" />
      <el-table-column label="美元汇率" prop="item.exchangeRate" width="80" align="right" :formatter="appGridFormatter.number(4)" />
      <el-table-column label="报关单价" prop="item.customsUnitPrice" width="95" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="清关单价" prop="item.clearanceUnitPrice" width="95" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="税率(%)" width="80" align="right">
        <template #default="{ row }">
          <span>{{ row.item.tariffRate != null ? (row.item.tariffRate * 100).toFixed(2) : '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="税金" prop="item.tariffAmount" width="95" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="报关总金额(USD)" prop="item.totalAmount" width="115" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="出运费用" prop="item.allocatedShippingCost" width="95" align="right" :formatter="appGridFormatter.moneyFromRow(row => row.item.purchaseOrder?.currency)" />
      <el-table-column label="操作" width="100" align="center" fixed="right" v-if="canEdit && !isAnyEditing">
        <template #default="{ row }">
          <el-button :icon="Delete" link type="danger" @click="handleRemove(row)">移除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showReceiptItemSelector" :close-on-click-modal="false" title="选择可添加的收料条目" width="1360px">
      <p class="mb-3 text-gray-600">仅展示<strong>已生效</strong>、出运或报关待处理、往来账户和客户与委托匹配的收料条目。</p>
      <el-button :icon="Refresh" :loading="availableLoading" class="mb-2" @click="loadAvailableReceiptItems">刷新</el-button>
      <el-table ref="receiptItemTable" :data="availableReceiptItems" border empty-text="暂无可添加的收料条目" row-key="id" native-scrollbar show-overflow-tooltip @row-click="handleReceiptItemRowClick" @selection-change="(rows: MaterialBatchDto[]) => selectedReceiptItems = rows">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="出运状态" prop="shipmentProgress" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.ShipmentProgress)" />
        <el-table-column label="报关状态" prop="exportProgress" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.ExportProgress)" />
        <el-table-column label="收料单号" width="120">
          <template #default="{ row }">{{ row.materialReceiptNo ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="物料" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ materialDisplay(row.material) }}</template>
        </el-table-column>
        <el-table-column label="供应商品号" width="120" show-overflow-tooltip>
          <template #default="{ row }">{{ row.material?.supplierArticle ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="客户品号" width="120" show-overflow-tooltip>
          <template #default="{ row }">{{ row.material?.customerArticle ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="预计发料" prop="expectedQty" width="100" align="right" :formatter="appGridFormatter.number(2)" />
        <el-table-column label="大货订单" width="100" show-overflow-tooltip>
          <template #default="{ row }">{{ row.bulkOrder?.no ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="款式编号" width="100" show-overflow-tooltip>
          <template #default="{ row }">{{ row.style?.styleNo ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="采购单号" width="120" show-overflow-tooltip>
          <template #default="{ row }">{{ row.purchaseOrder?.no ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="供应商" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">{{ row.supplier?.shortName }}</template>
        </el-table-column>
        <el-table-column label="收料工厂" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">{{ row.receiveFactory?.name ?? '-' }}</template>
        </el-table-column>
      </el-table>
      <template #footer>
        <div class="flex justify-end gap-2">
          <el-button @click="showReceiptItemSelector = false">取消</el-button>
          <el-button :disabled="selectedReceiptItems.length === 0" type="primary" @click="confirmAddMaterials">确定添加 ({{ selectedReceiptItems.length }})</el-button>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, useTemplateRef, watch, computed } from 'vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';

import { Check, Close, Coin, Delete, Edit, List, Operation, Plus, Refresh } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import { useArrayEditor } from '@/framework/util/useArrayEditor.ts';
import exportOrderApi from '@/application/api/exportOrderApi.ts';
import type { ExportOrderDto } from '@/application/model/dto/ExportOrderDto';
import type { MaterialShipmentDto } from '@/application/model/dto/MaterialShipmentDto.ts';
import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import ExportOrderStatus from '@/application/model/enums/ExportOrderStatus.ts';
import notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import { get } from '@vueuse/core';
import type { TableInstance } from 'element-plus';
import { SystemConsts } from '@/application/common/SystemConsts.ts';

const props = defineProps<{
  orderId: number;
  order?: ExportOrderDto;
  canEdit: boolean;
}>();

const emit = defineEmits<{ (e: 'updated', dto: ExportOrderDto): void }>();

const loading = useLoading();
const materialsList = ref<MaterialShipmentDto[]>([]);
const { editableItems, isAnyEditing, initial, startEditAll, markChanged, restore, merge } = useArrayEditor<MaterialShipmentDto>(materialsList);
const showReceiptItemSelector = ref(false);
const availableReceiptItems = ref<MaterialBatchDto[]>([]);
const availableLoading = ref(false);
const selectedReceiptItems = ref<MaterialBatchDto[]>([]);
const receiptItemTable = useTemplateRef<TableInstance>('receiptItemTable');
const isAllocating = ref(false);

const canAllocateFees = computed(() => props.order?.shipmentOrderVo?.id && props.order?.status === ExportOrderStatus.DRAFT.name);

function materialDisplay(material: MaterialBatchDto['material']) {
  if (!material) return '-';
  const s = material.code || material.invoiceName || material.internalArticle || material.supplierArticle;
  return (s && String(s).trim()) || '-';
}

async function loadMaterials() {
  if (!props.orderId) return;
  try {
    loading.startLoading();
    const data = await exportOrderApi.listMaterials(props.orderId);
    initial(data || []);
  } finally {
    loading.finishLoading();
  }
}

async function loadAvailableReceiptItems() {
  if (!props.orderId) return;
  availableLoading.value = true;
  try {
    availableReceiptItems.value = await exportOrderApi.listAvailableReceiptItems(props.orderId);
  } finally {
    availableLoading.value = false;
  }
}

async function handleRemove(row: { item: MaterialShipmentDto }) {
  const id = row.item.id;
  if (id == null || !props.orderId) return;
  try {
    await notifier.messageConfirm('确认从本委托移除该物料出运？');
    loading.startLoading();
    const saved = await exportOrderApi.removeMaterial(props.orderId, id);
    notifier.messageSuccess('已移除');
    await loadMaterials();
    emit('updated', saved);
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? '移除失败');
  } finally {
    loading.finishLoading();
  }
}

async function confirmAddMaterials() {
  const ids = selectedReceiptItems.value.filter((s) => s.id != null).map((s) => s.id!);
  if (!ids.length || !props.orderId) return;
  try {
    loading.startLoading();
    const saved = await exportOrderApi.addMaterials(props.orderId, ids);
    showReceiptItemSelector.value = false;
    selectedReceiptItems.value = [];
    notifier.messageSuccess('已添加');
    await loadMaterials();
    emit('updated', saved);
  } catch (e) {
  } finally {
    loading.finishLoading();
  }
}

const handleReceiptItemRowClick = (row: MaterialBatchDto) => {
  get(receiptItemTable)?.toggleRowSelection(row);
};

async function handleRecalculatePrices() {
  if (!props.orderId) return;
  try {
    await notifier.messageConfirm('确认重新计算所有物料的价格（成本单价、报关单价、清关单价、税率、税金）？');
    loading.startLoading();
    const saved = await exportOrderApi.recalculatePrices(props.orderId);
    await loadMaterials();
    notifier.messageSuccess('价格已重新计算');
    emit('updated', saved);
  } catch {
  } finally {
    loading.finishLoading();
  }
}

async function handleSave() {
  if (!props.orderId) return;
  try {
    loading.startLoading();
    const commands = editableItems.map((row) => ({
      id: row.item.id!,
      exportQuantity: row.item.exportQuantity,
      brand: row.item.brand,
      inlandOrigin: row.item.inlandOrigin,
      hsCode: row.item.hsCode,
      totalGrossWeight: row.item.totalGrossWeight,
      totalNetWeight: row.item.totalNetWeight,
      totalVolume: row.item.totalVolume,
      totalPackages: row.item.totalPackages,
      packagingMethod: row.item.packagingMethod,
    }));
    await exportOrderApi.updateMaterialShipments(props.orderId, commands);
    merge();
    notifier.messageSuccess('保存成功');
    await loadMaterials();
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? '保存失败');
  } finally {
    loading.finishLoading();
  }
}

function cancelEdit() {
  restore();
}

async function handleAllocateFees() {
  if (!props.orderId || !canAllocateFees.value) return;
  try {
    await notifier.messageConfirm('确认分摊出货单费用？将根据分摊方式计算各出运明细的运输成本。');
    isAllocating.value = true;
    await exportOrderApi.allocateFees(props.orderId);
    notifier.messageSuccess('费用分摊完成');
    await loadMaterials();
  } catch (e) {
    notifier.messageError((e as Error)?.message || '费用分摊失败');
  } finally {
    isAllocating.value = false;
  }
}

watch(() => props.orderId, (id) => {
  if (id) loadMaterials();
}, { immediate: true });

watch(() => props.order?.version, () => {
  if (props.orderId) loadMaterials();
});

watch(showReceiptItemSelector, (visible) => {
  if (visible) loadAvailableReceiptItems();
});
</script>
