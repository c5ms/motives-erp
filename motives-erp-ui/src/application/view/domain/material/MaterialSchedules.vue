<template>
  <app-panel title="采购计划" :icon="List" :isLoading="isLoading">
    <template #buttons>
      <!--      <el-button :icon="Plus" @click="handleCreate" :disabled="plan.purchaseCompleted" type="primary" v-if="!plan.purchaseCompleted">新增</el-button>-->
      <el-button :icon="Refresh" :loading="isLoading" @click="querySchedules()" type="primary"/>
    </template>
    <el-table row-key="id" border :data="schedules" highlight-current-row show-overflow-tooltip native-scrollbar cell-class-name="app-rich-cell">
      <el-table-column label="#" prop="id" width="60" align="center"/>
      <el-table-column label="供应商" min-width="200" prop="supplier" v-slot="{row}">
        <supplier-cell v-if="row.supplier" :supplier="row.supplier"/>
      </el-table-column>
      <el-table-column label="物料" min-width="200" prop="material" v-slot="{row}">
        <material-cell v-if="row.material" :material="row.material"/>
      </el-table-column>
      <el-table-column label="收料厂" min-width="200" prop="receiveFactory" v-slot="{row}">
        <factory-cell v-if="row.receiveFactory" :factory="row.receiveFactory"/>
        <span class="text-xs text-gray-500">{{ row.deliveryDate }}</span>
      </el-table-column>
<!--      <el-table-column label="交期" width="100" prop="deliveryDate"/>-->
      <el-table-column label="数量/价格" width="180" v-slot="{row}">
        <div>
          <div class="font-semibold">
            {{ utils.formatter.number(row.quantity, {digits: 2}) || '' }}
            {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}
          </div>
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
      <el-table-column label="状态" width="100" align="center" prop="status" v-slot="{row}">
        <app-dict-render :dictionary="SysDictionary.MaterialScheduleStatus" :value="row.status"/>
      </el-table-column>
      <el-table-column label="合同编号" prop="contract.no" width="140" v-slot="{row}">
        <purchase-contract-link v-if="row.contractId" :contract-id="row.contractId" :contract-no="row.contract?.no"/>
      </el-table-column>
      <el-table-column label="备注" min-width="150" align="left" prop="remark" v-slot="{row}">
        <span class="text-gray-600">{{ row.remark || '-' }}</span>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center" fixed="right">
        <template #default="{row}">
          <el-button-group>
            <el-button type="primary" :icon="Edit" @click="handleEdit(row)" :disabled="isContracted(row.status) || plan.purchaseCompleted" v-if="!isContracted(row.status) && !plan.purchaseCompleted"/>
            <el-button type="success" :icon="Copy" @click="handleCopy(row)" :disabled="plan.purchaseCompleted" v-if="!plan.purchaseCompleted"/>
            <el-button type="danger" :icon="Delete" @click="handleDelete(row)" :disabled="isContracted(row.status) || plan.purchaseCompleted" v-if="!isContracted(row.status) && !plan.purchaseCompleted"/>
          </el-button-group>
        </template>
      </el-table-column>
    </el-table>
  </app-panel>

  <material-schedule-editor :plan="plan" :editor="scheduleEditor" @saved="handleSaved"/>
</template>

<script setup lang="ts">
import {Copy, Delete, Edit, List, Refresh} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import materialScheduleApi from "@/application/api/materialScheduleApi.ts";
import type MaterialScheduleDto from "@/application/model/dto/MaterialScheduleDto.ts";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto.ts";
import {onMounted, ref, watch} from "vue";
import Notifier from "@/framework/util/Notifier.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import materialPlanApi from "@/application/api/materialPlanApi.ts";
import utils from "@/framework/util/Utils.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import PurchaseContractLink from "@/application/view/support/link/PurchaseContractLink.vue";
import MaterialScheduleStatus from "@/application/model/enums/MaterialScheduleStatus.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import MaterialScheduleEditor from "@/application/view/domain/material/MaterialScheduleEditor.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";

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

const formatMoney = (amount: number, currency?: string) => {
  return utils.formatter.money(amount, {currency: currency || 'CNY'});
};

const querySchedules = async () => {
  try {
    isLoading.value = true;
    schedules.value = await materialScheduleApi.listByPlanId(props.plan.id!);
  } finally {
    isLoading.value = false;
  }
};

const handleCreate = () => {
  if (props.plan.purchaseCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许新增采购计划');
    return;
  }
  scheduleEditor.edit({
    planId: props.plan.id,
    materialId: props.plan.material?.id,
    material: props.plan.material,
    quantity: props.plan.pendingQty || 0,
    deliveryDate: undefined,
    remark: undefined,
    receiveFactoryId: undefined
  });
};

const handleEdit = (schedule: MaterialScheduleDto) => {
  if (props.plan.purchaseCompleted) {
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
  if (props.plan.purchaseCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许复制采购计划');
    return;
  }
  scheduleEditor.edit({
    planId: props.plan.id,
    materialId: schedule.materialId || schedule.material?.id,
    material: schedule.material,
    quantity: props.plan.pendingQty || 0,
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
  if (props.plan.purchaseCompleted) {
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
});

watch(() => props.plan.purchaseQty, async () => {
  await querySchedules();
});

</script>
