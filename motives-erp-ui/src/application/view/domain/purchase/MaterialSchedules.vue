<template>
  <app-panel :icon="List" :isLoading="panelLoading" title="采购计划">
    <template #buttons>
      <el-button :icon="Refresh" :loading="panelLoading" type="primary" @click="handleRefresh"/>
    </template>

    <div class="space-y-6">
      <div>
        <div class="text-sm font-medium text-gray-700 mb-2">采购计划列表</div>
        <el-table :data="schedules" border highlight-current-row row-key="id">
          <el-table-column label="ID" prop="id" align="center" width="60"/>
          <el-table-column label="合同" v-slot="{row}" min-width="200">
            <div class="rich-cell-box h-17">
              <purchase-contract-cell v-if="row.contract" :contract="row.contract"/>
              <div v-else class="text-gray-500">未做合同</div>
              <div class="text-xs text-orange-500">
                <span>单价：</span>
                {{ row.unitPrice ? formatMoney(row.unitPrice, row.currency) : '' }}
                {{ BizDictionary.Currency.findLabel(row.currency) || row.currency || '' }}
                /
                {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}
              </div>
              <div class="text-xs text-orange-500 ">
                <span>共计：</span>
                {{ row.totalAmount ? formatMoney(row.totalAmount, row.currency) : '' }}
                {{ BizDictionary.Currency.findLabel(row.currency) || row.currency || '' }}
              </div>
            </div>
          </el-table-column>
          <el-table-column label="物料" v-slot="{row}" min-width="300">
            <material-cell :columns="2" :material="row.material" show-main border/>
          </el-table-column>
          <el-table-column label="供应商" v-slot="{row}" min-width="150">
            <supplier-cell :supplier="row.supplier" border/>
          </el-table-column>
          <el-table-column label="收料工厂" v-slot="{row}" min-width="150">
            <factory-cell v-if="row.receiveFactory" :factory="row.receiveFactory" border/>
          </el-table-column>
          <el-table-column label="收料情况" v-slot="{row}" width="280">
            <div class="rich-cell-box">
              <div class="flex items-center space-x-1 justify-between">
                <progress-line :total="row.scheduleQty || 0" :value="getReceivedQtyInPurchaseUnit(row)" warning-if-overflow/>
              </div>
              <div class=" text-xs grid grid-cols-2">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">交期：{{ row.deliveryDate }}</span>
                </div>
                <div class="flex items-center space-x-1">
                  <template v-if="row.material?.conversionRate && row.material.conversionRate > 1">
                    <span class="text-gray-500">数量：</span>
                    <span class=" text-gray-800 font-semibold">
                        {{ utils.formatter.number((row.scheduleQty || 0) * row.material.conversionRate, {digits: 2}) }}
                        {{ BizDictionary.MaterialUnit.findLabel(row.material.baseUnit) }}
                    </span>
                  </template>
                </div>
              </div>
              <div class=" text-xs grid grid-cols-2">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">采购：</span>
                  <span class=" text-gray-800 font-semibold">
                      {{ utils.formatter.number(row.scheduleQty, {digits: 2}) || '' }}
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
          <el-table-column label="备注" prop="remark" show-overflow-tooltip class-name="rich-cell"/>
          <el-table-column label="操作" align="center" fixed="right" width="120" v-slot="{row}">
            <el-button-group>
              <el-button v-if="!isContracted(row.status) && !plan.isCompleted" :disabled="isContracted(row.status) || plan.isCompleted" :icon="Edit" type="primary" @click="handleEdit(row)"/>
              <el-button v-if="!plan.isCompleted" :disabled="plan.isCompleted" :icon="Copy" type="success" @click="handleCopy(row)"/>
              <el-button v-if="!isContracted(row.status) && !plan.isCompleted" :disabled="isContracted(row.status) || plan.isCompleted" :icon="Delete" type="danger" @click="handleDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </div>

      <div v-if="transfers.length > 0">
        <div class="text-sm font-medium text-gray-700 mb-2">调拨计划列表</div>
        <el-table :data="transfers" border highlight-current-row row-key="id">
          <el-table-column label="ID" prop="id" align="center" width="60"/>
          <el-table-column label="调拨物料" v-slot="{row}" min-width="300">
            <material-cell :columns="2" :material="row.material" show-main border/>
          </el-table-column>
          <el-table-column label="调拨原工厂" v-slot="{row}" min-width="150">
            <factory-cell v-if="row.originalFactory" :factory="row.originalFactory" border/>
            <span v-else class="text-gray-500">-</span>
          </el-table-column>
          <el-table-column label="收料工厂" v-slot="{row}" min-width="150">
            <factory-cell v-if="row.receiveFactory" :factory="row.receiveFactory" border/>
          </el-table-column>
          <el-table-column label="收料情况" v-slot="{row}" width="280">
            <div class="rich-cell-box">
              <div class="flex items-center space-x-1 justify-between">
                <progress-line :total="row.transferQty || 0" :value="getReceivedQtyInPurchaseUnit(row)"  warning-if-overflow/>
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
          <el-table-column label="备注" prop="remark" show-overflow-tooltip class-name="rich-cell"/>
          <el-table-column label="操作" align="center" fixed="right" width="80" v-slot="{row}">
            <el-button-group>
              <el-button
                v-if="!plan.isCompleted"
                :disabled="plan.isCompleted"
                :icon="Delete"
                type="danger"
                @click="handleDeleteTransfer(row)"
              />
            </el-button-group>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </app-panel>

  <material-schedule-editor :editor="scheduleEditor" :plan="plan" @saved="handleSaved"/>
</template>

<script lang="ts" setup>
import {Copy, Delete, Edit, List, Refresh} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import materialScheduleApi from "@/application/api/materialScheduleApi.ts";
import type MaterialScheduleDto from "@/application/model/dto/MaterialScheduleDto.ts";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto.ts";
import {computed, onMounted, ref, watch} from "vue";
import Notifier from "@/framework/util/Notifier.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import materialPlanApi from "@/application/api/materialPlanApi.ts";
import utils from "@/framework/util/Utils.ts";
import MaterialScheduleStatus from "@/application/model/enums/MaterialScheduleStatus.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import MaterialScheduleEditor from "@/application/view/domain/purchase/MaterialScheduleEditor.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import PurchaseContractCell from "@/application/view/support/cell/PurchaseContractCell.vue";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import materialTransferApi from "@/application/api/materialTransferApi.ts";
import type MaterialTransferDto from "@/application/model/dto/MaterialTransferDto.ts";

const props = defineProps<{
  plan: MaterialPlanDto;
}>();

const emits = defineEmits<{
  changed: [];
}>();

const isContracted = (contractStatus?: string) => {
  if (!contractStatus) {
    return false;
  }
  return contractStatus === MaterialScheduleStatus.CONTRACT_DRAFT.name || contractStatus === MaterialScheduleStatus.CONTRACT_EFFECTIVE.name;
};

const schedules = ref<MaterialScheduleDto[]>([]);
const isLoading = ref(false);
const scheduleEditor = useDataEditor<MaterialScheduleDto>();
const transfers = ref<MaterialTransferDto[]>([]);
const isTransferLoading = ref(false);
const panelLoading = computed(() => isLoading.value || isTransferLoading.value);

const formatMoney = (amount: number, currency?: string) => {
  return utils.formatter.money(amount, {currency: currency || 'CNY'});
};

const getReceivedQtyInPurchaseUnit = (row: MaterialScheduleDto) => {
  if (!row.receivedQty || !row.material?.conversionRate || row.material.conversionRate <= 0) {
    return 0;
  }
  return row.receivedQty / row.material.conversionRate;
};

const querySchedules = async () => {
  try {
    isLoading.value = true;
    schedules.value = await materialScheduleApi.listByPlanId(props.plan.id!);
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

const handleEdit = (schedule: MaterialScheduleDto) => {
  if (props.plan.isCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许编辑采购计划');
    return;
  }
  if (isContracted(schedule.status)) {
    Notifier.messageWarning('该采购计划已签订合同，不允许编辑');
    return;
  }
  scheduleEditor.edit({
    ...schedule,
    material: schedule.material,
    materialId: schedule.materialId || schedule.material?.id
  });
};

const handleCopy = (schedule: MaterialScheduleDto) => {
  if (props.plan.isCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许复制采购计划');
    return;
  }
  scheduleEditor.edit({
    planId: props.plan.id,
    materialId: schedule.materialId || schedule.material?.id,
    material: schedule.material,
    scheduleQty: props.plan.pendingQty || 0,
    deliveryDate: schedule.deliveryDate,
    remark: schedule.remark,
    currency: schedule.currency,
    receiveFactoryId: schedule.receiveFactoryId,
    receiveFactory: schedule.receiveFactory
  });
};

const handleSaved = async () => {
  await querySchedules();
  await refreshPlan();
  emits('changed');
};

const handleDelete = async (schedule: MaterialScheduleDto) => {
  if (props.plan.isCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许删除采购计划');
    return;
  }
  if (isContracted(schedule.status)) {
    Notifier.messageWarning('该采购计划已签订合同，不允许删除');
    return;
  }
  if (!schedule.id) {
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该采购计划吗？');
    isLoading.value = true;
    await materialScheduleApi.deleteSchedule(schedule.id);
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
    const updated = await materialPlanApi.getById(props.plan.id!);
    Object.assign(props.plan, updated);
  } catch (e) {
    console.error('刷新物料计划失败:', e);
  }
};

onMounted(async () => {
  await querySchedules();
  await queryTransfers();
});

watch(() => props.plan.pendingQty, async () => {
  await querySchedules();
  await queryTransfers();
});

</script>
