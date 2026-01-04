<template>
  <app-panel title="采购计划" :icon="List" :isLoading="isLoading" >
    <template #buttons>
      <el-button  :icon="Refresh"  :loading="isLoading" @click="querySchedules()" link/>
    </template>
    <el-table  row-key="id" border :data="editableSchedules" highlight-current-row show-overflow-tooltip native-scrollbar @row-dblclick="handleEdit">
      <el-table-column label="#" prop="item.id" width="60" align="center" v-slot="{row}">
        <span>{{ row.item.id }}</span>
      </el-table-column>
      <el-table-column label="采购交期" width="140" v-slot="{row}">
        <el-date-picker v-if="row.isEditing && !isContracted(row.item.status) && !plan.purchaseCompleted" v-model="row.item.deliveryDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择交期"/>
        <span v-else>{{ row.item.deliveryDate || '-' }}</span>
      </el-table-column>
      <el-table-column label="采购币种" width="80" align="center" v-slot="{row}">
        <app-dict-render :dictionary="bizDictionary.Currency" :value="row.item.currency"/>
      </el-table-column>
      <el-table-column label="采购数量" width="130" align="right" v-slot="{row}">
        <span class="font-semibold text-orange-600">{{ utils.formatter.number(row.item.quantity) || 0 }}</span>
      </el-table-column>
      <el-table-column label="采购单价" width="100" align="right" v-slot="{row}">
        <span class="font-semibold text-orange-600">{{ row.item.unitPrice ? formatMoney(row.item.unitPrice, row.item.currency) : '-' }}</span>
      </el-table-column>
      <el-table-column label="采购金额" width="100" align="right" v-slot="{row}">
        <span class="font-bold text-orange-600">{{ row.item.totalAmount ? formatMoney(row.item.totalAmount, row.item.currency) : '-' }}</span>
      </el-table-column>
      <el-table-column label="状态" width="100" align="center" v-slot="{row}">
        <app-dict-render :dictionary="SysDictionary.MaterialScheduleStatus" :value="row.item.status"/>
      </el-table-column>
      <el-table-column label="合同编号" prop="item.contract.no" width="140" v-slot="{row}">
        <purchase-contract-link v-if="row.item.contractId" :contract-id="row.item.contractId" :contract-no="row.item.contract?.no"/>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="备注" min-width="150" align="left" v-slot="{row}">
        <el-input v-if="row.isEditing && !isContracted(row.item.status) && !plan.purchaseCompleted" v-model.trim="row.item.remark" placeholder="请输入备注" maxlength="500" show-word-limit/>
        <span v-else class="text-gray-600">{{ row.item.remark || '-' }}</span>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
        <el-button-group>
          <el-button type="primary" :icon="Edit" @click="handleEdit(row)" :disabled="row.isEditing || isContracted(row.item.status) || plan.purchaseCompleted"  v-if="!row.isEditing && !isContracted(row.item.status) && !plan.purchaseCompleted"></el-button>
          <el-button type="success" :icon="Check" @click="handleSave(row)"  :disabled="!row.isEditing || isContracted(row.item.status) || plan.purchaseCompleted"  v-if="row.isEditing" :loading="savingScheduleId === row.id"/>
          <el-button type="warning" :icon="Close" @click="handleCancel(row)" :disabled="savingScheduleId === row.item.id"  v-if="row.isEditing"></el-button>
          <el-button type="danger" :icon="Delete" @click="handleDelete(row.item)" :disabled="isContracted(row.item.status) || row.isEditing || plan.purchaseCompleted"  v-if="!row.isEditing && !isContracted(row.item.status) && !plan.purchaseCompleted"></el-button>
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {Check, Close, Delete, Edit, List, Refresh} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import materialScheduleApi from "@/application/api/materialScheduleApi.ts";
import type MaterialScheduleDto from "@/application/model/dto/MaterialScheduleDto.ts";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto.ts";
import {onMounted, ref, watch} from "vue";
import Notifier from "@/framework/util/Notifier.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import materialPlanApi from "@/application/api/materialPlanApi.ts";
import utils from "@/framework/util/Utils.ts";
import XEUtils from "xe-utils/ctor";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import PurchaseContractLink from "@/application/view/support/link/PurchaseContractLink.vue";
import MaterialScheduleStatus from "@/application/model/enums/MaterialScheduleStatus.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";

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

interface EditableSchedule {
  id?: number;
  item: MaterialScheduleDto;
  isEditing: boolean;
  originalItem?: MaterialScheduleDto;
}

const schedules = ref<MaterialScheduleDto[]>([]);
const editableSchedules = ref<EditableSchedule[]>([]);
const isLoading = ref(false);
const savingScheduleId = ref<number | undefined>();

const formatMoney = (amount: number, currency?: string) => {
  return utils.formatter.money(amount, {currency: currency || 'CNY'});
};

const querySchedules = async () => {
  try {
    isLoading.value = true;
    schedules.value = await materialScheduleApi.listByPlanId(props.plan.id!);
    editableSchedules.value = schedules.value.map(schedule => ({
      id: schedule.id,
      item: {...schedule},
      isEditing: false
    }));
  } finally {
    isLoading.value = false;
  }
};

const handleEdit = (row: EditableSchedule) => {
  if (props.plan.purchaseCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许编辑采购计划');
    return;
  }
  row.originalItem = {...row.item};
  row.isEditing = true;
  row.item = XEUtils.clone(row.item, true)
};

const handleCancel = (row: EditableSchedule) => {
  if (row.originalItem) {
    row.item = {...row.originalItem};
  }
  row.isEditing = false;
  row.originalItem = undefined;
};

const handleSave = async (row: EditableSchedule) => {
  if (props.plan.purchaseCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许保存采购计划');
    return;
  }
  if (!row.item.id) {
    Notifier.messageWarning('只能编辑已存在的采购计划');
    return;
  }
  if (!row.item.deliveryDate) {
    Notifier.messageWarning('请选择交期');
    return;
  }
  if (!props.plan?.id) {
    Notifier.messageError('物料需求计划ID不存在');
    return;
  }

  try {
    savingScheduleId.value = row.item.id;
    const updateDto: MaterialScheduleDto = {
      id: row.item.id,
      deliveryDate: row.item.deliveryDate,
      remark: row.item.remark
    };
    const saved = await materialScheduleApi.saveSchedule(props.plan.id, updateDto);
    row.item = {...saved};
    row.isEditing = false;
    row.originalItem = undefined;
    Notifier.messageSuccess('采购计划已更新');
    await querySchedules();
    await refreshPlan();
    emits('changed');
  } catch (e) {
    console.error('保存采购计划失败:', e);
  } finally {
    savingScheduleId.value = undefined;
  }
};

const handleDelete = async (schedule: MaterialScheduleDto) => {
  if (props.plan.purchaseCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许删除采购计划');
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

watch(()=>props.plan.acquiredQty, async (newValue, oldValue) => {
  await  querySchedules()
})

</script>
