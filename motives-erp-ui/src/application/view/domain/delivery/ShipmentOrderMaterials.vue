<template>
  <app-panel :is-loading="loading.isLoading" :icon="List">
    <template #title>
      <span>出运物料</span>
      <span v-if="materialsList.length" class="ml-2 text-gray-500">（{{ materialsList.length }} 条）</span>
    </template>
    <template #buttons>
      <el-button-group>
        <el-button v-if="isEditing" :icon="Check" :loading="loading.isLoading" type="success" @click="handleSave">保存</el-button>
        <el-button v-if="!isEditing && canEdit" :icon="Edit" :loading="loading.isLoading" type="primary" @click="isEditing = true">编辑</el-button>
        <el-button v-if="isEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="handleCancelEdit">取消</el-button>
        <el-button v-if="canEdit" :icon="Plus" :loading="loading.isLoading" type="primary" @click="showReceiptItemSelector = true">添加物料</el-button>
        <el-button :icon="Operation" :loading="loading.isLoading" type="warning" @click="handleRecalculatePrices">价格计算</el-button>
        <el-button :icon="Refresh" :loading="loading.isLoading" @click="loadMaterials">刷新</el-button>
      </el-button-group>
    </template>
    <el-table :data="materialsList" border empty-text="暂无采购物料出运" row-key="id" show-overflow-tooltip native-scrollbar>
      <el-table-column label="出运状态" width="90" align="center">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.ShipmentProgress" :value="row.materialBatch?.shipmentProgress" />
        </template>
      </el-table-column>
      <el-table-column label="报关状态" width="90" align="center">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.CustomsProgress" :value="row.materialBatch?.customsProgress" />
        </template>
      </el-table-column>
      <el-table-column label="收料单号" width="120">
        <template #default="{ row }">{{ row.materialBatch?.materialReceiptNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="物料" min-width="140" show-overflow-tooltip>
        <template #default="{ row }">{{ row.material?.invoiceName ?? row.material?.code ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="供应商品号" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.material?.supplierArticle ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="大货订单" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.bulkOrder?.no ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="款式" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.style?.styleNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="合同" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.purchaseOrder?.no ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="供应商" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.supplier?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="往来账户" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.company?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="客户" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.customer?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="收料工厂" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.receiveFactory?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="加贸手册号" width="130" show-overflow-tooltip>
        <template #default="{ row }">{{ row.emlHead?.emlNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="送仓编号" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.warehouseNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="出运数量" prop="shipQuantity" width="110" align="right" :formatter="appGridFormatter.number(3)" />
      <el-table-column label="采购单位" prop="material.purchaseUnit" width="85" align="center" :formatter="appGridFormatter.dict(BizDictionary.MaterialUnit)" />
      <el-table-column label="品牌" width="120" show-overflow-tooltip>
        <template #default="{ row }">
          <rich-cell-editor v-model="row.brand" :is-editing="isEditing && canEdit" type="text" />
        </template>
      </el-table-column>
      <el-table-column label="境内货源地" width="140" show-overflow-tooltip>
        <template #default="{ row }">
          <rich-cell-editor v-model="row.inlandOrigin" :is-editing="isEditing && canEdit" type="text" />
        </template>
      </el-table-column>
      <el-table-column label="海关编码" width="110" show-overflow-tooltip>
        <template #default="{ row }">
          <rich-cell-editor v-model="row.hsCode" :is-editing="isEditing && canEdit" type="text" />
        </template>
      </el-table-column>
      <el-table-column label="总毛重" width="90" align="right">
        <template #default="{ row }">
          <rich-cell-editor v-model="row.totalGrossWeight" :is-editing="isEditing && canEdit" :precision="3" type="number" />
        </template>
      </el-table-column>
      <el-table-column label="总净重" width="90" align="right">
        <template #default="{ row }">
          <rich-cell-editor v-model="row.totalNetWeight" :is-editing="isEditing && canEdit" :precision="3" type="number" />
        </template>
      </el-table-column>
      <el-table-column label="总体积" width="90" align="right">
        <template #default="{ row }">
          <rich-cell-editor v-model="row.totalVolume" :is-editing="isEditing && canEdit" :precision="3" type="number" />
        </template>
      </el-table-column>
      <el-table-column label="成本单价" prop="costUnitPrice" width="95" align="right" :formatter="appGridFormatter.moneyFromRow(row => row.purchaseOrder?.currency)" />
      <el-table-column label="成本率" prop="costRate" width="80" align="right" :formatter="appGridFormatter.percent(2)" />
      <el-table-column label="美元汇率" prop="exchangeRate" width="80" align="right" :formatter="appGridFormatter.number(4)" />
      <el-table-column label="报关单价" prop="customsUnitPrice" width="95" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="清关单价" prop="clearanceUnitPrice" width="95" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="税率(%)" width="80" align="right">
        <template #default="{ row }">
          <span>{{ row.tariffRate != null ? (row.tariffRate * 100).toFixed(2) : '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="税金" prop="tariffAmount" width="95" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="合同币种" prop="currency" width="72" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
      <el-table-column label="报关总金额(USD)" prop="totalAmount" width="115" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="出运费用" prop="allocatedShippingCost" width="95" align="right" :formatter="appGridFormatter.moneyFromRow(row => row.purchaseOrder?.currency)" />
      <el-table-column label="操作" width="100" align="center" fixed="right" v-if="canEdit">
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
        <el-table-column label="报关状态" prop="customsProgress" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.CustomsProgress)" />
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
import { ref, useTemplateRef, watch } from 'vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';

import { Back, Check, Delete, Edit, List, Operation, Plus, Refresh } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import shipmentOrderApi from '@/application/api/shipmentOrderApi.ts';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import type { MaterialShipmentDto } from '@/application/model/dto/MaterialShipmentDto.ts';
import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import { get } from '@vueuse/core';
import type { TableInstance } from 'element-plus';
import { SystemConsts } from '@/application/common/SystemConsts.ts';

const props = defineProps<{
  orderId: number;
  order?: ShipmentOrderDto;
  canEdit: boolean;
}>();

const emit = defineEmits<{ (e: 'updated', dto: ShipmentOrderDto): void }>();

const loading = useLoading();
const materialsList = ref<MaterialShipmentDto[]>([]);
const isEditing = ref(false);
const showReceiptItemSelector = ref(false);
const availableReceiptItems = ref<MaterialBatchDto[]>([]);
const availableLoading = ref(false);
const selectedReceiptItems = ref<MaterialBatchDto[]>([]);
const receiptItemTable = useTemplateRef<TableInstance>('receiptItemTable');
const shipmentOrder = ref<ShipmentOrderDto | null>(null);

function materialDisplay(material: MaterialBatchDto['material']) {
  if (!material) return '-';
  const s = material.code || material.invoiceName || material.internalArticle || material.supplierArticle;
  return (s && String(s).trim()) || '-';
}

async function loadMaterials() {
  if (!props.orderId) return;
  try {
    loading.startLoading();
    materialsList.value = await shipmentOrderApi.listMaterials(props.orderId);
    shipmentOrder.value = await shipmentOrderApi.getById(props.orderId);
  } finally {
    loading.finishLoading();
  }
}

async function loadAvailableReceiptItems() {
  if (!props.orderId) return;
  availableLoading.value = true;
  try {
    availableReceiptItems.value = await shipmentOrderApi.listAvailableReceiptItems(props.orderId);
  } finally {
    availableLoading.value = false;
  }
}

async function handleSave() {
  if (!props.orderId || !materialsList.value.length) return;
  try {
    loading.startLoading();
    const saved = await shipmentOrderApi.updateMaterialShipment(props.orderId, materialsList.value);
    await loadMaterials();
    isEditing.value = false;
    notifier.messageSuccess('已保存出运数量');
    emit('updated', saved);
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? '保存失败');
  } finally {
    loading.finishLoading();
  }
}

async function handleCancelEdit() {
  try {
    await notifier.messageConfirm('确认放弃未保存的修改？');
    await loadMaterials();
    isEditing.value = false;
  } catch {
  }
}

async function handleRemove(row: MaterialShipmentDto) {
  const id = row.id;
  if (id == null || !props.orderId) return;
  try {
    await notifier.messageConfirm('确认从本委托移除该物料出运？');
    loading.startLoading();
    const saved = await shipmentOrderApi.removeMaterial(props.orderId, id);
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
    const saved = await shipmentOrderApi.addMaterials(props.orderId, ids);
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
    const saved = await shipmentOrderApi.recalculatePrices(props.orderId);
    await loadMaterials();
    notifier.messageSuccess('价格已重新计算');
    emit('updated', saved);
  } catch {
  } finally {
    loading.finishLoading();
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
