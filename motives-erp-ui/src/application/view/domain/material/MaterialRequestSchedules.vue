<template>
  <app-panel :icon="List" :isLoading="panelLoading" title="采购计划">
    <template #buttons>
      <el-button :icon="Refresh" :loading="panelLoading" type="primary" @click="handleRefresh"/>
    </template>

    <div class="space-y-6">
      <div>
        <div class="text-sm font-semibold text-gray-700 mb-2">采购计划</div>
        <el-table :data="schedules" border highlight-current-row row-key="id">
          <el-table-column label="ID" prop="id" align="center" width="60"/>
          <el-table-column label="合同" v-slot="{row}" width="200">
            <div class="rich-cell-box h-17">
              <purchase-contract-cell v-if="row.contract" :contract="row.contract"/>
              <div v-else class="flex items-center space-x-2">
                <span class="text-gray-500">未做合同</span>
                <el-button v-if="!plan.isCompleted" :icon="FileText" link size="small" type="primary" @click="handleCreateContract(row)">做合同</el-button>
              </div>
              <div class="text-xs text-orange-500">
                <span>单价</span>
                {{ row.unitPrice ? formatMoney(row.unitPrice, row.currency) : '' }}
                {{ BizDictionary.Currency.findLabel(row.currency) || row.currency || '' }}
              </div>
              <div class="text-xs text-orange-500 ">
                <span>共计</span>
                {{ formatMoney(row.purchaseAmount + row.extraAmount, row.currency) }}
              </div>
            </div>
          </el-table-column>
          <el-table-column label="采购物料" v-slot="{row}" width="300">
            <material-cell :columns="2" :material="row.material" show-main border/>
          </el-table-column>
          <el-table-column label="供应商" v-slot="{row}" width="150">
            <supplier-cell :supplier="row.supplier" border/>
          </el-table-column>
          <el-table-column label="收料工厂" v-slot="{row}" width="150">
            <factory-cell v-if="row.receiveFactory" :factory="row.receiveFactory" border/>
          </el-table-column>
          <el-table-column label="收料情况" v-slot="{row}" width="280">
            <div class="rich-cell-box">
              <div class="flex items-center space-x-1 justify-between">
                <progress-line :total="row.purchaseQuantity || 0" :value="getReceivedQtyInPurchaseUnit(row)" warning-if-overflow/>
              </div>
              <div class=" text-xs grid grid-cols-2">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">交期：{{ row.deliveryDate }}</span>
                </div>
                <div class="flex items-center space-x-1">
                  <template v-if="row.material?.conversionRate && row.material.conversionRate > 1">
                    <span class="text-gray-500">数量:</span>
                    <span class=" text-gray-800 font-semibold">
                        {{ utils.formatter.number((row.purchaseQuantity || 0) * row.material.conversionRate, {digits: 2}) }}
                        {{ BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) }}
                    </span>
                  </template>
                </div>
              </div>
              <div class=" text-xs grid grid-cols-2">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">采购:</span>
                  <span class=" text-gray-800 font-semibold">
                      {{ utils.formatter.number(row.purchaseQuantity, {digits: 2}) || '' }}
                      {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}
                  </span>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">到料：</span>
                  <span class=" text-orange-600">
                    {{ utils.formatter.number(getReceivedQtyInPurchaseUnit(row), {digits: 2}) }}
                     {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}
                  </span>
                </div>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="备注" prop="remark" show-overflow-tooltip class-name="rich-cell" width="150"/>
          <el-table-column label="操作" align="center" fixed="right" width="130" v-slot="{row}">
            <el-button-group>
              <el-button v-if="!isContracted(row.status) && !plan.isCompleted" :disabled="isContracted(row.status) || plan.isCompleted" :icon="Edit" type="primary" @click="handleEdit(row)"/>
              <el-button v-if="!plan.isCompleted" :disabled="plan.isCompleted" :icon="Copy" type="success" @click="handleCopy(row)"/>
              <el-button v-if="!isContracted(row.status) && !plan.isCompleted" :disabled="isContracted(row.status) || plan.isCompleted" :icon="Delete" type="danger" @click="handleDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </div>

      <div v-if="transfers.length > 0">
        <div class="text-sm font-semibold text-gray-700 mb-2">调拨计划</div>
        <el-table :data="transfers" border highlight-current-row row-key="id">
          <el-table-column label="ID" prop="id" align="center" width="60"/>
          <el-table-column label="单据" v-slot="{row}" width="200">
            <div class="rich-cell-box h-17">
              <div v-if="row.inventoryTransferOrderNo" class="font-semibold space-x-2">
                <inventory-transfer-order-link :transfer-id="row.inventoryTransferOrderId" :transfer-no="row.inventoryTransferOrderNo"/>
                <app-dict-render v-if="row.inventoryTransferOrderStatus" :dictionary="SysDictionary.InventoryTransferOrderStatus" :value="row.inventoryTransferOrderStatus"/>
              </div>
              <div v-else class="flex items-center space-x-2">
                <span class="text-gray-500">未做调拨</span>
                <el-button v-if="!plan.isCompleted" :icon="Switch" link size="small" type="primary" @click="handleCreateTransfer(row)">做调拨</el-button>
              </div>
              <div v-if="row.unitPrice" class="text-xs text-orange-500">
                <span>单价：</span>
                {{ formatMoney(row.unitPrice, row.currency) }}
                {{ BizDictionary.Currency.findLabel(row.currency) || row.currency || '' }}
                /
                {{ BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit) }}
              </div>
              <div v-if="row.unitPrice && row.transferQty" class="text-xs text-orange-500">
                <span>共计：</span>
                {{ formatMoney((row.unitPrice || 0) * (row.transferQty || 0), row.currency) }}
                {{ BizDictionary.Currency.findLabel(row.currency) || row.currency || '' }}
              </div>
            </div>
          </el-table-column>
          <el-table-column label="调拨物料" v-slot="{row}" width="300">
            <material-cell :columns="2" :material="row.material" show-main border/>
          </el-table-column>
          <el-table-column label="调拨位置" v-slot="{row}" width="150">
            <div v-if="row.locationType === InventoryLocationType.FACTORY.name && row.inventorySourceFactory">
              <factory-cell :factory="row.inventorySourceFactory" show-biz-type border/>
            </div>
            <div v-else-if="row.originalFactory">
              <factory-cell :factory="row.originalFactory" show-biz-type border/>
            </div>
            <span v-else class="text-gray-500">-</span>
          </el-table-column>
          <el-table-column label="收料位置" v-slot="{row}" width="150">
            <div v-if="row.targetLocationType === InventoryLocationType.FACTORY.name && row.inventoryTargetFactory">
              <factory-cell :factory="row.inventoryTargetFactory" show-biz-type border/>
            </div>
            <div v-else-if="row.receiveFactory">
              <factory-cell :factory="row.receiveFactory" show-biz-type border/>
            </div>
            <span v-else class="text-gray-500">-</span>
          </el-table-column>
          <el-table-column label="收料情况" v-slot="{row}" width="280">
            <div class="rich-cell-box">
              <div class="flex items-center space-x-1 justify-between">
                <progress-line :total="row.transferQty || 0" :value="getReceivedQtyInPurchaseUnit(row)" warning-if-overflow/>
              </div>
              <div class="text-xs grid grid-cols-2">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">交期：{{ row.deliveryDate || '-' }}</span>
                </div>
                <div class="flex items-center space-x-1">
                  <template v-if="row.material?.conversionRate && row.material.conversionRate > 1">
                    <span class="text-gray-500">数量：</span>
                    <span class="text-gray-800 font-semibold">
                      {{ utils.formatter.number((row.transferQty || 0) * row.material.conversionRate, {digits: 2}) }}
                      {{ BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) }}
                    </span>
                  </template>
                </div>
              </div>
              <div class="text-xs grid grid-cols-2">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">调拨：</span>
                  <span class="text-gray-800 font-semibold">
                    {{ utils.formatter.number(row.transferQty, {digits: 2}) || '' }}
                    {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}
                  </span>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">到料：</span>
                  <span class="text-orange-600">
                    {{ utils.formatter.number(getReceivedQtyInPurchaseUnit(row), {digits: 2}) }}
                    {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}
                  </span>
                </div>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="备注" prop="remark" show-overflow-tooltip class-name="rich-cell" width="150"/>
          <el-table-column label="操作" align="center" fixed="right" width="130" v-slot="{row}">
            <el-button-group>
              <el-button v-if="!plan.isCompleted" :disabled="plan.isCompleted" :icon="Delete" type="danger" @click="handleDeleteTransfer(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </app-panel>

  <material-schedule-editor :editor="scheduleEditor" :plan="plan" @saved="handleSaved"/>
</template>

<script lang="ts" setup>
import {Copy, Delete, Edit, FileText, List, Refresh, Switch} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import materialPurchaseScheduleApi from "@/application/api/materialPurchaseScheduleApi.ts";
import type {MaterialPurchaseScheduleDto} from "@/application/model/dto/MaterialPurchaseScheduleDto"
import type {MaterialRequestDto} from "@/application/model/dto/MaterialRequestDto"
import {computed, onMounted, ref, watch} from "vue";
import Notifier from "@/framework/util/Notifier.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import materialRequestApi from "@/application/api/materialRequestApi.ts";
import utils from "@/framework/util/Utils.ts";
import MaterialPurchaseScheduleStatus from "@/application/model/enums/MaterialPurchaseScheduleStatus.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import MaterialScheduleEditor from "@/application/view/domain/material/MaterialPurchaseScheduleEditor.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import PurchaseContractCell from "@/application/view/support/cell/MaterialPurchaseContractCell.vue";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import materialTransferApi from "@/application/api/materialTransferApi.ts";
import type {MaterialTransferDto} from "@/application/model/dto/MaterialTransferDto"
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import {putQuickActions} from "@/framework/util/QuickActions.ts";
import {SystemDefaults, SystemPages} from "@/application/common/const.ts";
import {useRouter} from "vue-router";
import InventoryTransferOrderLink from "@/application/view/support/link/InventoryTransferOrderLink.vue";
import InventoryLocationType from "@/application/model/enums/InventoryLocationType.ts";

const props = defineProps<{
  plan: MaterialRequestDto;
}>();

const emits = defineEmits<{
  changed: [];
}>();

const router = useRouter();

const isContracted = (contractStatus?: string) => {
  if (!contractStatus) {
    return false;
  }
  return contractStatus === MaterialPurchaseScheduleStatus.CONTRACT_DRAFT.name || contractStatus === MaterialPurchaseScheduleStatus.CONTRACT_EFFECTIVE.name;
};

const schedules = ref<MaterialPurchaseScheduleDto[]>([]);
const isLoading = ref(false);
const scheduleEditor = useDataEditor<MaterialPurchaseScheduleDto>();
const transfers = ref<MaterialTransferDto[]>([]);
const isTransferLoading = ref(false);
const panelLoading = computed(() => isLoading.value || isTransferLoading.value);

const formatMoney = (amount: number, currency?: string) => {
  return utils.formatter.money(amount, {currency: currency || 'CNY'});
};

const getReceivedQtyInPurchaseUnit = (row: MaterialPurchaseScheduleDto | MaterialTransferDto) => {
  if (!row.receivedQty || !row.material?.conversionRate || row.material.conversionRate <= 0) {
    return 0;
  }
  return row.receivedQty / row.material.conversionRate;
};

const querySchedules = async () => {
  try {
    isLoading.value = true;
    schedules.value = await materialPurchaseScheduleApi.listByPlanId(props.plan.id!);
  } finally {
    isLoading.value = false;
  }
};

const queryTransfers = async () => {
  if (!props.plan.id) {
    transfers.value = [];
    return;
  }
  try {
    isTransferLoading.value = true;
    transfers.value = await materialTransferApi.listByPlanId(props.plan.id);
  } finally {
    isTransferLoading.value = false;
  }
};

const handleRefresh = async () => {
  await querySchedules();
  await queryTransfers();
};

const handleEdit = (purchaseSchedule: MaterialPurchaseScheduleDto) => {
  if (props.plan.isCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许编辑采购计划');
    return;
  }
  if (isContracted(purchaseSchedule.status)) {
    Notifier.messageWarning('该采购计划已签订合同，不允许编辑');
    return;
  }
  scheduleEditor.edit({
    ...purchaseSchedule,
    material: purchaseSchedule.material,
    materialId: purchaseSchedule.materialId || purchaseSchedule.material?.id
  });
};

const handleCopy = (purchaseSchedule: MaterialPurchaseScheduleDto) => {
  if (props.plan.isCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许复制采购计划');
    return;
  }
  scheduleEditor.edit({
    requestId: props.plan.id,
    materialId: purchaseSchedule.materialId || purchaseSchedule.material?.id,
    material: purchaseSchedule.material,
    quantity: props.plan.pendingQty || 0,
    deliveryDate: purchaseSchedule.deliveryDate,
    remark: purchaseSchedule.remark,
    currency: purchaseSchedule.currency,
    receiveFactoryId: purchaseSchedule.receiveFactoryId,
    receiveFactory: purchaseSchedule.receiveFactory
  });
};

const handleSaved = async () => {
  await querySchedules();
  await refreshPlan();
  emits('changed');
};

const handleDelete = async (purchaseSchedule: MaterialPurchaseScheduleDto) => {
  if (props.plan.isCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许删除采购计划');
    return;
  }
  if (isContracted(purchaseSchedule.status)) {
    Notifier.messageWarning('该采购计划已签订合同，不允许删除');
    return;
  }
  if (!purchaseSchedule.id) {
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该采购计划吗？');
    isLoading.value = true;
    await materialPurchaseScheduleApi.deleteSchedule(purchaseSchedule.id);
    Notifier.messageSuccess('删除成功');
    await querySchedules();
    await refreshPlan();
    emits('changed');
  } finally {
    isLoading.value = false;
  }
};
const handleDeleteTransfer = async (transfer: MaterialTransferDto) => {
  if (props.plan.isCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许删除调拨计划');
    return;
  }
  if (!transfer.id) return;
  try {
    await Notifier.messageConfirm('确认删除该调拨计划吗？');
    isTransferLoading.value = true;
    await materialTransferApi.deleteTransfer(transfer.id);
    Notifier.messageSuccess('删除成功');
    await queryTransfers();
    await refreshPlan();
    emits('changed');
  } finally {
    isTransferLoading.value = false;
  }
};
const refreshPlan = async () => {
  try {
    const updated = await materialRequestApi.getById(props.plan.id!);
    Object.assign(props.plan, updated);
  } catch (e) {
    console.error('刷新物料计划失败:', e);
  }
};

const handleCreateContract = (purchaseSchedule: MaterialPurchaseScheduleDto) => {
  if (props.plan.isCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许创建合同');
    return;
  }
  putQuickActions(SystemDefaults.QUICK_ACTION_CREATE_PURCHASE_CONTRACT, {
    supplierId: purchaseSchedule.supplierId,
    customerId: purchaseSchedule.customer?.id,
    currency: purchaseSchedule.currency,
    purpose: purchaseSchedule.purpose,
    materialCategory: purchaseSchedule.material?.category,
    isCustomerSpecified: purchaseSchedule.isCustomerSpecified,
    scheduleId: purchaseSchedule.id
  });
  router.push({name: SystemPages.purchase_contract_mgr});
};

const handleCreateTransfer = (row: MaterialTransferDto) => {
  if (props.plan.isCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许创建调拨');
    return;
  }
  const targetFactoryId = row.receiveFactoryId;
  // 获取调出工厂ID：优先使用 inventorySourceFactory，否则使用 originalFactory
  const sourceFactoryId = row.inventorySourceFactory?.id || row.originalFactory?.id;

  const quickActionData: any = {};
  if (targetFactoryId) {
    quickActionData.targetFactoryId = targetFactoryId;
  }
  if (sourceFactoryId) {
    quickActionData.sourceFactoryId = sourceFactoryId;
  }

  if (Object.keys(quickActionData).length > 0) {
    putQuickActions(SystemDefaults.QUICK_ACTION_CREATE_INVENTORY_TRANSFER_ORDER, quickActionData);
  }
  router.push({name: SystemPages.inventory_transfer_order});
};

onMounted(async () => {
  await querySchedules();
  await queryTransfers();
});

watch(() => props.plan.version, async () => {
  await querySchedules();
  await queryTransfers();
});

</script>
