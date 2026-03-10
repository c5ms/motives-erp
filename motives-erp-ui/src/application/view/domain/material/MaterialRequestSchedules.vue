<template>
  <app-panel :icon="List" :isLoading="panelLoading" title="已做计划">
    <template #buttons>
      <el-button :icon="Refresh" :loading="panelLoading" type="primary" @click="handleRefresh"/>
    </template>

    <div class="space-y-4">
      <div>
        <div class="text-sm font-semibold text-gray-700 mb-2">采购计划</div>
        <el-table :data="schedules" border highlight-current-row row-key="id">
          <el-table-column label="ID" prop="id" align="center" width="60"/>
          <el-table-column label="合同" v-slot="{row}" width="220">
            <div class="rich-cell-box h-17">
              <purchase-contract-cell v-if="row.contract" :contract="row.contract"/>
              <div v-else class="flex items-center space-x-2">
                <span class="text-gray-500">未做合同</span>
                <el-button v-if="!request.isCompleted" :icon="Document" link size="small" type="primary" @click="handleCreateContract(row)">做合同</el-button>
              </div>
              <div v-if="row.unitPrice" class="text-xs text-orange-500">
                <span>单价</span>
                {{ row.unitPrice ? formatMoney(row.unitPrice, row.currency) : '' }}
                {{ BizDictionary.Currency.findLabel(row.currency) || row.currency || '' }}
              </div>
              <div v-if="row.unitPrice" class="text-xs text-orange-500">
                <span>共计</span>
                {{ formatMoney(row.purchaseAmount + row.extraAmount, row.currency) }}
              </div>
            </div>
          </el-table-column>
          <el-table-column label="采购物料" v-slot="{row}" min-width="250">
            <material-cell :columns="2" :material="row.material" show-main border/>
          </el-table-column>
          <el-table-column label="供应商" v-slot="{row}" width="150">
            <supplier-cell :supplier="row.supplier" border/>
          </el-table-column>
          <el-table-column label="收料工厂" v-slot="{row}" width="150">
            <factory-cell v-if="row.receiveFactory" :factory="row.receiveFactory" border/>
          </el-table-column>
          <el-table-column label="到料情况" v-slot="{row}" width="260">
            <div class="rich-cell-box">
              <div class="flex items-center space-x-1 justify-between">
                <progress-line :total="row.purchaseQuantity || 0" :value="getReceivedQtyInPurchaseUnit(row)" warning-if-overflow/>
              </div>
              <div class="text-xs grid grid-cols-2">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">交期：</span>
                  <span>{{ row.deliveryDate || '-' }}</span>
                </div>
                <div class="flex items-center space-x-1">
                  <template v-if="row.material?.conversionRate && row.material.conversionRate > 1">
                    <span class="text-gray-500">数量:</span>
                    <span class="text-gray-800 font-semibold">
                        {{ utils.formatter.number((row.purchaseQuantity || 0) * row.material.conversionRate, {digits: 2}) }}
                        {{ BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) }}
                    </span>
                  </template>
                </div>
              </div>
              <div class="text-xs grid grid-cols-2">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">采购:</span>
                  <span class="text-gray-800 font-semibold">
                      {{ utils.formatter.number(row.purchaseQuantity, {digits: 2}) || '' }}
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
        </el-table>
      </div>

      <div v-if="transfers.length > 0">
        <div class="text-sm font-semibold text-gray-700 mb-2">调拨计划</div>
        <el-table :data="transfers" border highlight-current-row row-key="id">
          <el-table-column label="ID" prop="id" align="center" width="60"/>
          <el-table-column label="单据" v-slot="{row}" width="220">
            <div class="rich-cell-box h-17">
              <div v-if="row.inventoryTransferOrderNo" class="font-semibold space-x-2">
                <inventory-transfer-order-link :transfer-id="row.inventoryTransferOrderId" :transfer-no="row.inventoryTransferOrderNo"/>
                <app-dict-render v-if="row.inventoryTransferOrderStatus" :dictionary="SysDictionary.InventoryTransferOrderStatus" :value="row.inventoryTransferOrderStatus"/>
              </div>
              <div v-else class="flex items-center space-x-2">
                <span class="text-gray-500">未做调拨</span>
                <el-button v-if="!request.isCompleted" :icon="Sort" link size="small" type="primary" @click="handleCreateTransfer(row)">做调拨</el-button>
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
          <el-table-column label="调拨物料" v-slot="{row}" min-width="250">
            <material-cell :columns="2" :material="row.material" show-main border/>
          </el-table-column>
          <el-table-column label="调出位置" v-slot="{row}" width="150">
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
          <el-table-column label="到料情况" v-slot="{row}" width="260">
            <div class="rich-cell-box">
              <div class="flex items-center space-x-1 justify-between">
                <progress-line :total="row.transferQty || 0" :value="getReceivedQtyInPurchaseUnit(row)" warning-if-overflow/>
              </div>
              <div class="text-xs grid grid-cols-2">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">交期：</span>
                  <span>{{ row.deliveryDate || '-' }}</span>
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
        </el-table>
      </div>
    </div>
  </app-panel>

</template>

<script lang="ts" setup>
import {Document, List, Refresh, Sort} from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import materialPurchaseScheduleApi from "@/application/api/materialPurchaseScheduleApi.ts";
import type {MaterialPurchaseScheduleDto} from "@/application/model/dto/MaterialPurchaseScheduleDto"
import type {MaterialRequestDto} from "@/application/model/dto/MaterialRequestDto"
import {computed, onMounted, ref, watch} from "vue";
import Notifier from "@/framework/util/Notifier.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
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
  request: MaterialRequestDto;
}>();

const emits = defineEmits<{
  changed: [];
}>();

const router = useRouter();

const schedules = ref<MaterialPurchaseScheduleDto[]>([]);
const isLoading = ref(false);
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
    schedules.value = await materialPurchaseScheduleApi.listByPlanId(props.request.id!);
  } finally {
    isLoading.value = false;
  }
};

const queryTransfers = async () => {
  if (!props.request.id) {
    transfers.value = [];
    return;
  }
  try {
    isTransferLoading.value = true;
    transfers.value = await materialTransferApi.listByPlanId(props.request.id);
  } finally {
    isTransferLoading.value = false;
  }
};

const handleRefresh = async () => {
  await querySchedules();
  await queryTransfers();
};

const handleCreateContract = (purchaseSchedule: MaterialPurchaseScheduleDto) => {
  if (props.request.isCompleted) {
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
  if (props.request.isCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许创建调拨');
    return;
  }
  const targetFactoryId = row.receiveFactoryId;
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

watch(() => props.request.version, async () => {
  await querySchedules();
  await queryTransfers();
});

</script>
