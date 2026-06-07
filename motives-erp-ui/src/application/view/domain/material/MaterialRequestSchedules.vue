<template>
  <app-panel :icon="List" :isLoading="panelLoading" title="已做计划">
    <template #buttons>
      <el-button v-if="!props.purchaseReadOnly" :icon="ShoppingCart" type="primary" @click="handleOpenPurchaseDialog">采购</el-button>
      <el-button :icon="Operation" type="warning" @click="handleOpenTransferDialog">调拨</el-button>
      <el-button :icon="Refresh" :loading="panelLoading" type="primary" @click="handleRefresh" />
    </template>

    <el-table :data="mergedRows" border highlight-current-row row-key="key" show-overflow-tooltip>
      <el-table-column label="计划类型" width="80" align="center">
        <template #default="{ row }">
          <app-tag :type="row.type === 'purchase' ? 'primary' : 'warning'" size="small">
            {{ row.type === 'purchase' ? '采购' : '调拨' }}
          </app-tag>
        </template>
      </el-table-column>
      <el-table-column label="供应商" width="120">
        <template #default="{ row }">
          <template v-if="row.type === 'purchase' && row.originalData.supplier">
            <span>{{ row.originalData.supplier.shortName || row.originalData.supplier.name || '-' }}</span>
          </template>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="ID" prop="id" align="center" width="60" />
      <el-table-column label="合同状态" width="100" align="center">
        <template #default="{ row }">
          <app-dict-render 
            :dictionary="row.type === 'purchase' ? SysDictionary.PurchaseScheduleStatus : SysDictionary.MaterialTransferScheduleStatus" 
            :value="row.status" 
          />
        </template>
      </el-table-column>
      <el-table-column label="关联合同" width="180">
        <template #default="{ row }">
          <template v-if="row.type === 'purchase'">
            <purchase-order-cell v-if="row.document" :contract="row.document" />
            <template v-else>
              <span class="text-gray-400">未做合同</span>
              <el-button v-if="!props.purchaseReadOnly" :icon="Document" link size="small" type="primary" @click="handleCreateContract(row.originalData)">做合同</el-button>
            </template>
          </template>
          <template v-else>
            <stock-transfer-order-cell v-if="row.document" :order="row.document" />
            <template v-else>
              <span class="text-gray-400">未做调拨单</span>
              <el-button :icon="Document" link size="small" type="primary" @click="handleCreateTransferOrder(row.originalData)">做调拨单</el-button>
            </template>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="计划数量" width="100" align="right">
        <template #default="{ row }">
          {{ utils.formatter.number(row.quantity, { digits: 2 }) }}
          {{ BizDictionary.MaterialUnit.findLabel(row.unit) }}
        </template>
      </el-table-column>
      <el-table-column label="需求占比" width="70" align="right">
        <template #default="{ row }">
          <span class="text-xs text-gray-500">{{ getQuantityPercent(row) }}%</span>
        </template>
      </el-table-column>
      <el-table-column label="单价" width="100" align="right">
        <template #default="{ row }">
          <span v-if="row.unitPrice">{{ formatMoney(row.unitPrice, row.currency) }}/{{ BizDictionary.MaterialUnit.findLabel(row.unit) }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="币种" width="80" align="center">
        <template #default="{ row }">
          <span v-if="row.currency">{{ BizDictionary.Currency.findLabel(row.currency) }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="金额" width="100" align="right">
        <template #default="{ row }">
          <span v-if="row.amount">{{ formatMoney(row.amount, row.currency) }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="调拨路线" width="140">
        <template #default="{ row }">
          <span v-if="row.location">{{ row.location }}</span>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="产线进度" width="200">
        <template #default="{ row }">
          <template v-if="row.productionLine">
            <span>{{ row.productionLine.factory?.shortName || '-' }}</span>
            <span class="mx-1">/</span>
            <span>{{ row.productionLine.bulkOrder?.no || '-' }}</span>
            <span class="mx-2 text-gray-400">|</span>
            <span class="text-gray-500">
              到料{{ row.productionLine.receivedQty ?? 0 }}/需求{{ row.productionLine.demandQty ?? 0 }}
            </span>
          </template>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" prop="remark" show-overflow-tooltip width="120" />
      <el-table-column label="操作" width="120" align="center" fixed="right">
        <template #default="{ row }">
          <template v-if="row.type === 'purchase'">
            <template v-if="!props.purchaseReadOnly">
              <el-tooltip v-if="isPurchaseLocked(row.originalData)" content="已关联合同，不可修改" placement="top">
                <el-button :disabled="true" :icon="Edit" link size="small" type="primary">编辑</el-button>
              </el-tooltip>
              <el-button v-else :icon="Edit" link size="small" type="primary" @click="handleEditPurchase(row.originalData)">编辑</el-button>
              
              <el-tooltip v-if="isPurchaseLocked(row.originalData)" content="已关联合同，不可删除" placement="top">
                <el-button :disabled="true" :icon="Delete" link size="small" type="danger">删除</el-button>
              </el-tooltip>
              <el-button v-else :icon="Delete" link size="small" type="danger" @click="handleDeletePurchase(row.originalData)">删除</el-button>
            </template>
          </template>
          <template v-else>
            <el-button :icon="Edit" link size="small" type="primary" @click="handleEditTransfer(row.originalData)">编辑</el-button>
            <el-button :icon="Delete" link size="small" type="danger" @click="handleDeleteTransfer(row.originalData)">删除</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="purchaseDialogVisible" :title="purchaseFormData.id ? `编辑采购计划 #${purchaseFormData.id}` : '新增采购计划'" width="500px" destroy-on-close append-to-body>
      <el-form :model="purchaseFormData" :disabled="isPurchaseLocked(purchaseFormData)" label-width="6em">
        <el-form-item label="采购物料" required>
          <div class="space-y-1 w-full">
            <material-select-v2 v-model="purchaseFormData.materialId" @select="handleMaterialSelect" />
            <material-cell v-if="selectedMaterial" :material="selectedMaterial" :columns="1" border show-main />
          </div>
        </el-form-item>
        <el-form-item label="物料价格" required>
          <material-price-select
            v-model="purchaseFormData.materialPriceId"
            :material-id="purchaseFormData.materialId"
            :disabled="!purchaseFormData.materialId || isPurchaseLocked(purchaseFormData)"
            @select="price => (selectedMaterialPrice = price || null)"
          />
        </el-form-item>
        <el-form-item v-if="selectedMaterialPrice" label="价格详情">
          <div class="bg-gray-50 rounded p-2 space-y-1">
            <div v-if="selectedMaterialPrice?.disabled === true" class="text-xs text-orange-500 mb-1">
              ⚠️ 当前价格已禁用，仅可修改数量。如需更换价格请选择启用的价格。
            </div>
            <div class="text-sm">
              <span class="text-gray-500">类型：</span>
              <span class="font-semibold">{{ getPriceTypeLabel(selectedMaterialPrice?.priceType!) }}</span>
              <span v-if="selectedMaterialPrice?.priceType === 'EXCLUSIVE' && selectedMaterialPrice?.customer?.shortName" class="text-gray-500 ml-1">(客户: {{ selectedMaterialPrice?.customer?.shortName }})</span>
              <el-tag v-if="selectedMaterialPrice?.disabled === true" type="warning" size="small" class="ml-1">已禁用</el-tag>
            </div>
            <div class="text-sm">
              <span class="text-gray-500">金额：</span>
              <span :class="selectedMaterialPrice?.disabled === true ? 'text-gray-400' : 'text-green-600'" class="font-semibold">{{ selectedMaterialPrice?.price }} {{ BizDictionary.Currency.findLabel(selectedMaterialPrice?.currency!) }}</span>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="采购数量" required>
          <el-input v-model="purchaseFormData.purchaseQuantity" :min="0" :precision="2" placeholder="采购数量" type="number">
            <template #suffix>
              {{ BizDictionary.MaterialUnit.findLabel(selectedMaterial?.purchaseUnit!) }}
            </template>
          </el-input>
          <div class="mt-2">
            <el-button type="primary" link @click="handleAutoAdjustPurchaseQuantity">
              一键填充剩余需求量
            </el-button>
          </div>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model.trim="purchaseFormData.remark" :rows="2" maxlength="200" placeholder="备注" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="purchaseDialogVisible = false">取消</el-button>
        <el-button v-if="purchaseFormData.id" type="primary" @click="handleNewPurchase">新建</el-button>
        <el-button v-if="purchaseFormData.id" type="danger" @click="handleDeletePurchase(purchaseFormData)">删除</el-button>
        <el-button :disabled="isPurchaseLocked(purchaseFormData)" :loading="purchaseSaving" type="primary" @click="handleSavePurchase">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="transferDialogVisible" :title="transferFormData.id ? `编辑调拨计划 #${transferFormData.id}` : '新增调拨计划'" width="500px" destroy-on-close append-to-body>
      <el-form :model="transferFormData" label-width="6em">
        <el-form-item label="库存物料" required>
          <div class="space-y-1 w-full">
            <stock-select-v2 v-model="transferFormData.stockId" @select="stock => (selectedStock = stock)" />
            <material-cell v-if="selectedStock?.material" :material="selectedStock.material" :columns="1" border show-main />
          </div>
        </el-form-item>
        <el-form-item label="调拨数量" required>
          <el-input v-model="transferFormData.transferQty" :min="0" :precision="2" placeholder="调拨数量" type="number">
            <template #suffix>
              {{ BizDictionary.MaterialUnit.findLabel(props.materialRequest.material?.purchaseUnit!) }}
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="收料工厂">
          <el-select v-model="transferFormData.receiveFactoryId" placeholder="请选择收料工厂" clearable>
            <el-option v-for="factory in receivableFactories" :key="factory.id" :label="factory.shortName" :value="factory.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model.trim="transferFormData.remark" :rows="2" maxlength="200" placeholder="备注" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="transferDialogVisible = false">取消</el-button>
        <el-button v-if="transferFormData.id" type="primary" @click="handleNewTransfer">新建</el-button>
        <el-button v-if="transferFormData.id" type="danger" @click="handleDeleteTransfer(transferFormData)">删除</el-button>
        <el-button :loading="transferSaving" type="primary" @click="handleSaveTransfer">保存</el-button>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import { Delete, Document, Edit, List, Operation, Refresh, ShoppingCart } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import purchaseScheduleApi from '@/application/api/purchaseScheduleApi.ts';
import type { PurchaseScheduleDto } from '@/application/model/dto/PurchaseScheduleDto';
import type { MaterialRequestDto } from '@/application/model/dto/MaterialRequestDto';
import type { MaterialTransferScheduleDto } from '@/application/model/dto/MaterialTransferScheduleDto';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { StockDto } from '@/application/model/dto/StockDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import { computed, onMounted, ref, watch } from 'vue';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import PurchaseOrderCell from '@/application/view/support/cell/PurchaseOrderCell.vue';
import StockTransferOrderCell from '@/application/view/support/cell/StockTransferOrderCell.vue';
import materialTransferScheduleApi from '@/application/api/materialTransferScheduleApi.ts';
import materialRequestApi from '@/application/api/materialRequestApi.ts';
import factoryApi from '@/application/api/factoryApi.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import { useRouter } from 'vue-router';
import { putQuickActions } from '@/framework/util/QuickActions.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import { SystemPages } from '@/application/common/SystemPages';
import Notifier from '@/framework/util/Notifier.ts';
import PurchaseOrderStatus from '@/application/model/enums/PurchaseOrderStatus.ts';
import MaterialSelectV2 from '@/application/view/domain/material/select/MaterialSelectV2.vue';
import MaterialPriceSelect from '@/application/view/domain/material/select/MaterialPriceSelect.vue';
import StockSelectV2 from '@/application/view/domain/stock/select/StockSelectV2.vue';
import MaterialCell from '@/application/view/support/cell/MaterialCell.vue';
import XEUtils from 'xe-utils/ctor';
import type { MaterialPriceDto } from '@/application/model/dto/MaterialPriceDto';
import { MaterialPriceTypeLabels } from '@/application/model/enums/MaterialPriceType';
import AppTag from '@/framework/component/AppTag.vue';

interface UnifiedScheduleRow {
  key: string;
  type: 'purchase' | 'transfer';
  id: number;
  status: string;
  document: any;
  quantity: number;
  unit: string;
  unitPrice?: number;
  amount?: number;
  currency?: string;
  location?: string;
  productionLine?: any;
  remark?: string;
  originalData: PurchaseScheduleDto | MaterialTransferScheduleDto;
}

const props = defineProps<{
  materialRequest: MaterialRequestDto;
  purchaseReadOnly?: boolean;
}>();

const emits = defineEmits<{
  changed: [];
}>();

const router = useRouter();

const schedules = ref<PurchaseScheduleDto[]>([]);
const isLoading = ref(false);
const transfers = ref<MaterialTransferScheduleDto[]>([]);
const isTransferLoading = ref(false);
const panelLoading = computed(() => isLoading.value || isTransferLoading.value);

const receivableFactories = ref<FactoryDto[]>([]);
const purchaseDialogVisible = ref(false);
const purchaseSaving = ref(false);
const purchaseFormData = ref<Partial<PurchaseScheduleDto>>({});
const selectedMaterial = ref<MaterialDto | null>(null);
const selectedMaterialPrice = ref<MaterialPriceDto | null>(null);
const transferDialogVisible = ref(false);
const transferSaving = ref(false);
const transferFormData = ref<Partial<MaterialTransferScheduleDto>>({});
const selectedStock = ref<StockDto | null>(null);

const formatMoney = (amount: number, currency?: string) => {
  return utils.formatter.money(amount, { currency: currency || 'CNY' });
};

const getPriceTypeLabel = (type: string) => {
  return MaterialPriceTypeLabels[type as keyof typeof MaterialPriceTypeLabels] || type;
};

const getQuantityPercent = (row: UnifiedScheduleRow) => {
  const demand = props.materialRequest.demandQty || 0;
  if (demand === 0) return 0;
  const conversionRate = row.originalData.material?.conversionRate || 1;
  const qtyInBasicUnit = row.quantity * conversionRate;
  return Math.round(qtyInBasicUnit / demand * 100);
};

const mergedRows = computed<UnifiedScheduleRow[]>(() => {
  const purchaseRows: UnifiedScheduleRow[] = schedules.value.map(s => ({
    key: `purchase-${s.id}`,
    type: 'purchase',
    id: s.id!,
    status: s.status!,
    document: s.contract,
    quantity: s.purchaseQuantity || 0,
    unit: s.material?.purchaseUnit || '',
    unitPrice: s.unitPrice,
    amount: s.purchaseAmount,
    currency: s.currency,
    location: undefined,
    productionLine: undefined,
    remark: s.remark,
    originalData: s,
  }));

  const transferRows: UnifiedScheduleRow[] = transfers.value.map(t => ({
    key: `transfer-${t.id}`,
    type: 'transfer',
    id: t.id!,
    status: t.transferStatus!,
    document: t.stockTransferOrder,
    quantity: t.transferQty || 0,
    unit: t.material?.purchaseUnit || '',
    unitPrice: t.unitPrice,
    amount: t.unitPrice && t.transferQty ? t.unitPrice * t.transferQty : undefined,
    currency: t.currency,
    location: t.originalFactory && t.receiveFactory 
      ? `${t.originalFactory.shortName || t.originalFactory.name || '-'} → ${t.receiveFactory.shortName || t.receiveFactory.name || '-'}` 
      : undefined,
    productionLine: t.productionMaterialRequest,
    remark: t.remark,
    originalData: t,
  }));

  return [...purchaseRows, ...transferRows];
});

const querySchedules = async () => {
  try {
    isLoading.value = true;
    schedules.value = await purchaseScheduleApi.listByPlanId(props.materialRequest.id!);
  } finally {
    isLoading.value = false;
  }
};

const queryTransfers = async () => {
  if (!props.materialRequest.id) {
    transfers.value = [];
    return;
  }
  try {
    isTransferLoading.value = true;
    transfers.value = await materialTransferScheduleApi.listByPlanId(props.materialRequest.id);
  } finally {
    isTransferLoading.value = false;
  }
};

const handleRefresh = async () => {
  await querySchedules();
  await queryTransfers();
};

const handleCreateContract = (purchaseSchedule: PurchaseScheduleDto) => {
  putQuickActions(SystemConsts.quick_action_create_purchase_order, {
    supplierId: purchaseSchedule.supplierId ?? purchaseSchedule.supplier?.id,
    customerId: purchaseSchedule.customer?.id,
    currency: purchaseSchedule.currency,
    purpose: purchaseSchedule.purpose,
    materialCategory: purchaseSchedule.material?.category,
    isCustomerSpecified: purchaseSchedule.isCustomerSpecified,
    scheduleId: purchaseSchedule.id,
  });
  router.push({ name: SystemPages.PurchaseOrderMgr });
};

const handleCreateTransferOrder = (transferSchedule: MaterialTransferScheduleDto) => {
  putQuickActions(SystemConsts.quick_action_create_transfer_order, {
    originalFactoryId: transferSchedule.originalFactoryId ?? transferSchedule.originalFactory?.id,
    receiveFactoryId: transferSchedule.receiveFactoryId ?? transferSchedule.receiveFactory?.id,
    scheduleId: transferSchedule.id,
  });
  router.push({ name: SystemPages.StockTransferOrderMgr });
};

const isPurchaseLocked = (schedule: PurchaseScheduleDto) => {
  if (!schedule.contract?.status) return false;
  const draftStatuses = [
    PurchaseOrderStatus.DRAFT.name,
    PurchaseOrderStatus.REVIEWING.name,
    PurchaseOrderStatus.REVOKED.name,
    PurchaseOrderStatus.REFUSED.name,
    PurchaseOrderStatus.INVALID.name,
  ];
  if (draftStatuses.includes(schedule.contract.status)) return true;
  return schedule.contract.status === PurchaseOrderStatus.EFFECTIVE.name;
};

const loadReceivableFactories = async () => {
  receivableFactories.value = [];
  if (!props.materialRequest.id) return;
  try {
    if (props.materialRequest.bulkOrder?.id) {
      receivableFactories.value = await materialRequestApi.getReceiveFactories(props.materialRequest.id);
    } else {
      receivableFactories.value = await factoryApi.list({});
    }
  } catch (e) {
    console.error('加载收料工厂失败:', e);
  }
};

const handleOpenPurchaseDialog = () => {
  purchaseFormData.value = {
    materialId: props.materialRequest.material?.id,
    material: props.materialRequest.material,
    materialPriceId: undefined,
    purchaseQuantity: XEUtils.divide(props.materialRequest.pendingQty || 0, props.materialRequest.material?.conversionRate || 1),
    remark: undefined,
  };
  selectedMaterial.value = props.materialRequest.material || null;
  selectedMaterialPrice.value = null;
  purchaseDialogVisible.value = true;
};

const handleMaterialSelect = (material: MaterialDto | null) => {
  selectedMaterial.value = material;
  purchaseFormData.value.materialId = material?.id;
  purchaseFormData.value.materialPriceId = undefined;
  selectedMaterialPrice.value = null;
};

const handleOpenTransferDialog = async () => {
  await loadReceivableFactories();
  transferFormData.value = {
    stockId: undefined,
    transferQty: undefined,
    receiveFactoryId: receivableFactories.value.length === 1 ? receivableFactories.value[0].id : undefined,
    remark: undefined,
  };
  selectedStock.value = null;
  transferDialogVisible.value = true;
};

const handleEditPurchase = (schedule: PurchaseScheduleDto) => {
  purchaseFormData.value = { ...schedule };
  selectedMaterial.value = schedule.material || null;
  selectedMaterialPrice.value = schedule.materialPrice || null;
  purchaseDialogVisible.value = true;
};

const handleEditTransfer = (schedule: MaterialTransferScheduleDto) => {
  transferFormData.value = { ...schedule };
  selectedStock.value = schedule.stockId ? ({ id: schedule.stockId, material: schedule.material, availableQty: undefined, unitPrice: schedule.unitPrice } as StockDto) : null;
  transferDialogVisible.value = true;
};

const handleNewPurchase = () => {
  handleOpenPurchaseDialog();
};

const handleNewTransfer = () => {
  handleOpenTransferDialog();
};

const handleSavePurchase = async () => {
  if (!purchaseFormData.value.materialId) {
    Notifier.messageWarning('请选择采购物料');
    return;
  }
  if (!purchaseFormData.value.materialPriceId) {
    Notifier.messageWarning('请选择物料价格');
    return;
  }
  if (isPurchaseLocked(purchaseFormData.value as PurchaseScheduleDto)) {
    Notifier.messageWarning('该采购计划已关联生效合同，无法保存');
    return;
  }
  if (!purchaseFormData.value.id && (!purchaseFormData.value.purchaseQuantity || purchaseFormData.value.purchaseQuantity <= 0)) {
    Notifier.messageWarning('请填写采购数量');
    return;
  }

  if (purchaseFormData.value.id) {
    const currentSchedule = schedules.value.find(s => s.id === purchaseFormData.value.id);
    const originalPriceId = currentSchedule?.materialPriceId;
    if (purchaseFormData.value.materialPriceId !== originalPriceId && selectedMaterialPrice.value?.disabled === true) {
      Notifier.messageWarning('不能选择已禁用的价格，请选择其他启用的价格');
      return;
    }
  } else if (selectedMaterialPrice.value?.disabled === true) {
    Notifier.messageWarning('不能选择已禁用的价格，请选择其他启用的价格');
    return;
  }

  const conversionRate = selectedMaterial.value?.conversionRate || 1;
  const newPurchaseQtyBasicUnit = (purchaseFormData.value.purchaseQuantity || 0) * conversionRate;
  const totalTransferQty = transfers.value.reduce((sum, t) => sum + (t.transferQty || 0), 0);

  let willExceed = false;
  if (!purchaseFormData.value.id) {
    const totalPurchaseQty = schedules.value.reduce((sum, s) => sum + (s.purchaseQuantity || 0), 0);
    const totalAfterSave = totalPurchaseQty + totalTransferQty + newPurchaseQtyBasicUnit;
    willExceed = totalAfterSave > props.materialRequest.demandQty!;
  } else {
    const currentSchedule = schedules.value.find(s => s.id === purchaseFormData.value.id);
    if (currentSchedule) {
      const oldPurchaseQtyBasicUnit = (currentSchedule.purchaseQuantity || 0) * conversionRate;
      const totalPurchaseQty = schedules.value.reduce((sum, s) => sum + (s.purchaseQuantity || 0), 0);
      const totalAfterSave = totalPurchaseQty - oldPurchaseQtyBasicUnit + totalTransferQty + newPurchaseQtyBasicUnit;
      willExceed = totalAfterSave > props.materialRequest.demandQty! && newPurchaseQtyBasicUnit > oldPurchaseQtyBasicUnit;
    }
  }

  if (willExceed) {
    const totalPurchaseQty = schedules.value.reduce((sum, s) => sum + (s.purchaseQuantity || 0), 0);
    const totalAfterSave = totalPurchaseQty + totalTransferQty + newPurchaseQtyBasicUnit;
    const overPurchaseQty = totalAfterSave - props.materialRequest.demandQty!;
    await Notifier.messageConfirm(
      `当前处于超采状态：需求 ${props.materialRequest.demandQty}，已规划 ${utils.formatter.number(totalPurchaseQty + totalTransferQty, { digits: 2 })}，新采购 ${utils.formatter.number(newPurchaseQtyBasicUnit, { digits: 2 })}，超采 ${utils.formatter.number(overPurchaseQty, { digits: 2 })}。是否确认保存？`,
    );
  }

  try {
    purchaseSaving.value = true;
    const updated = await purchaseScheduleApi.saveSchedule(props.materialRequest.id!, purchaseFormData.value);
    Notifier.messageSuccess('保存成功');
    purchaseDialogVisible.value = false;
    await handleRefresh();
    emits('changed');
  } catch (error) {
    Notifier.messageError((error as Error).message || '保存失败');
  } finally {
    purchaseSaving.value = false;
  }
};

const handleAutoAdjustPurchaseQuantity = () => {
  if (!purchaseFormData.value.materialId) {
    Notifier.messageWarning('请先选择采购物料');
    return;
  }
  const demandQty = props.materialRequest.demandQty || 0;
  const conversionRate = selectedMaterial.value?.conversionRate || 1;
  const otherPurchaseQty = schedules.value.filter(s => s.id !== purchaseFormData.value.id).reduce((sum, s) => sum + (s.purchaseQuantity || 0), 0);
  const totalTransferQty = transfers.value.reduce((sum, t) => sum + (t.transferQty || 0), 0);
  const totalPurchaseNeeded = demandQty - totalTransferQty;
  const remainingQty = totalPurchaseNeeded - otherPurchaseQty * conversionRate;
  if (remainingQty <= 0) {
    Notifier.messageWarning('其他采购计划和调拨已满足需求，无需再采购');
    purchaseFormData.value.purchaseQuantity = 0;
    return;
  }
  const adjustedQuantity = XEUtils.divide(remainingQty, conversionRate);
  purchaseFormData.value.purchaseQuantity = adjustedQuantity;
  const action = purchaseFormData.value.id ? '调整' : '填充';
  Notifier.messageSuccess(`已自动${action}为 ${utils.formatter.number(adjustedQuantity, { digits: 2 })} ${BizDictionary.MaterialUnit.findLabel(selectedMaterial.value?.purchaseUnit!)}`);
};

const handleDeletePurchase = async (schedule: PurchaseScheduleDto) => {
  if (!schedule?.id) {
    Notifier.messageWarning('请先选择要删除的采购计划');
    return;
  }
  if (isPurchaseLocked(schedule)) {
    Notifier.messageWarning('该采购计划已关联生效合同，不能删除');
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该采购计划吗？');
    isLoading.value = true;
    await purchaseScheduleApi.deleteSchedule(schedule.id);
    Notifier.messageSuccess('删除成功');
    purchaseDialogVisible.value = false;
    await handleRefresh();
    emits('changed');
  } finally {
    isLoading.value = false;
  }
};

const handleSaveTransfer = async () => {
  if (!transferFormData.value.stockId) {
    Notifier.messageWarning('请选择库存物料');
    return;
  }
  if (!transferFormData.value.transferQty || transferFormData.value.transferQty <= 0) {
    Notifier.messageWarning('请输入调拨数量');
    return;
  }
  try {
    transferSaving.value = true;
    const transferDto: MaterialTransferScheduleDto = {
      id: transferFormData.value.id,
      requestId: props.materialRequest.id,
      materialId: selectedStock.value?.material?.id || undefined,
      stockId: transferFormData.value.stockId || undefined,
      transferQty: transferFormData.value.transferQty || undefined,
      receiveFactoryId: transferFormData.value.receiveFactoryId || undefined,
      remark: transferFormData.value.remark || undefined,
    };
    const updated = await materialTransferScheduleApi.saveSchedule(props.materialRequest.id!, transferDto);
    Notifier.messageSuccess('调拨计划保存成功');
    transferDialogVisible.value = false;
    await handleRefresh();
    emits('changed');
  } catch (error) {
    Notifier.messageError((error as Error).message || '保存失败');
  } finally {
    transferSaving.value = false;
  }
};

const handleDeleteTransfer = async (schedule: MaterialTransferScheduleDto) => {
  if (!schedule?.id) {
    Notifier.messageWarning('请先选择要删除的调拨计划');
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该调拨计划吗？');
    isTransferLoading.value = true;
    await materialTransferScheduleApi.deleteSchedule(schedule.id);
    Notifier.messageSuccess('删除成功');
    transferDialogVisible.value = false;
    await handleRefresh();
    emits('changed');
  } finally {
    isTransferLoading.value = false;
  }
};

onMounted(async () => {
  await querySchedules();
  await queryTransfers();
});

watch(
  () => props.materialRequest.version,
  async () => {
    await querySchedules();
    await queryTransfers();
  },
);
</script>
