<template>
  <app-panel title="采购计划" :icon="List" :isLoading="isLoading" >
    <template #buttons>
      <el-button type="primary" :icon="Plus"  :loading="isLoading" @click="handleAddNew" :disabled="plan.purchaseCompleted">新增采购</el-button>
      <el-button  :icon="Refresh"  :loading="isLoading" @click="querySchedules()" link/>
    </template>
    <el-table  row-key="id" border :data="editableSchedules" highlight-current-row show-overflow-tooltip native-scrollbar @row-dblclick="handleEdit">
      <el-table-column label="#" prop="item.id" width="60" align="center" v-slot="{row}">
        <span v-if="row.item.id">{{ row.item.id }}</span>
        <app-tag type="info"  v-else>新建</app-tag>
      </el-table-column>
      <el-table-column label="采购交期" width="140" v-slot="{row}">
        <el-date-picker v-if="row.isEditing && !isContracted(row.item.status) && !plan.purchaseCompleted" v-model="row.item.deliveryDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择交期" @change="handleScheduleChange(row)"/>
        <span v-else>{{ row.item.deliveryDate || '-' }}</span>
      </el-table-column>
      <el-table-column label="采购币种" width="80" align="center" v-slot="{row}">
        <app-dict-select v-if="row.isEditing && !isContracted(row.item.status) && !plan.purchaseCompleted" v-model="row.item.currency" :dictionary="bizDictionary.Currency" placeholder="请选择币种" @change="handleScheduleChange(row)"/>
        <app-dict-render v-else :dictionary="bizDictionary.Currency" :value="row.item.currency"/>
      </el-table-column>
      <el-table-column label="采购数量" width="130" align="right" v-slot="{row}">
        <div class="flex items-center justify-end gap-1">
          <el-input-number v-if="row.isEditing && !isContracted(row.item.status) && !plan.purchaseCompleted" v-model="row.item.quantity" :precision="2" :min="0" :controls="false" @change="handleScheduleChange(row)" align="left" class="flex-1"/>
          <el-button v-if="row.isEditing && !isContracted(row.item.status) && !plan.purchaseCompleted" :icon="UpSquare" link @click="handleSetMaxQuantity(row)" title="设置为最大数量"/>
          <span v-if="!row.isEditing || isContracted(row.item.status) || plan.purchaseCompleted" class="font-semibold text-orange-600">{{ utils.formatter.number(row.item.quantity) || 0 }}</span>
        </div>
      </el-table-column>
      <el-table-column label="采购单价" width="100" align="right" v-slot="{row}">
        <el-input-number v-if="row.isEditing && !isContracted(row.item.status) && !plan.purchaseCompleted" v-model="row.item.unitPrice" :precision="2" :min="0" :controls="false" @change="handleScheduleChange(row)" align="left"/>
        <span v-else class="font-semibold text-orange-600">{{ row.item.unitPrice ? formatMoney(row.item.unitPrice, row.item.currency) : '-' }}</span>
      </el-table-column>
      <el-table-column label="总金额" width="100" align="right" v-slot="{row}">
        <span class="font-bold text-orange-600">{{ row.item.totalAmount ? formatMoney(row.item.totalAmount, row.item.currency) : '-' }}</span>
      </el-table-column>
      <el-table-column label="状态" width="100" align="center" v-slot="{row}">
        <app-dict-render :dictionary="SysDictionary.MaterialScheduleStatus" :value="row.item.status"/>
      </el-table-column>
      <el-table-column label="合同编号" prop="item.contract.no" width="140" v-slot="{row}">
        <purchase-contract-detail-link v-if="row.item.contractId" :contract-id="row.item.contractId" :contract-no="row.item.contract?.no"/>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="备注" min-width="150" align="left" v-slot="{row}">
        <el-input v-if="row.isEditing && !isContracted(row.item.status) && !plan.purchaseCompleted" v-model.trim="row.item.remark" placeholder="请输入备注" maxlength="500" show-word-limit @change="handleScheduleChange(row)"/>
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
import {Check, Close, Delete, Edit, List, Plus, Refresh, UpSquare} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import {SystemDefaults} from "@/application/common/const.ts";
import materialScheduleApi from "@/application/api/materialScheduleApi.ts";
import type MaterialScheduleDto from "@/application/model/dto/MaterialScheduleDto.ts";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto.ts";
import {onMounted, ref} from "vue";
import Notifier from "@/framework/util/Notifier.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";
import materialPlanApi from "@/application/api/materialPlanApi.ts";
import utils from "@/framework/util/Utils.ts";
import XEUtils from "xe-utils/ctor";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import PurchaseContractDetailLink from "@/application/view/component/purchase/PurchaseContractDetailLink.vue";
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
let nextNewId = 0;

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

const handleAddNew = () => {
  if (props.plan.purchaseCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许新增采购计划');
    return;
  }
  const pendingQty = Math.max(0, (Number(props.plan.pendingQty) || 0));
  const newSchedule: MaterialScheduleDto = {
    supplierId: props.plan.supplier?.id,
    supplier: props.plan.supplier,
    currency: SystemDefaults.currency,
    quantity: pendingQty,
    unitPrice: undefined,
    materialColor: props.plan.materialColor,
    materialSize: props.plan.materialSize
  };

  editableSchedules.value.unshift({
    id: nextNewId--,
    item: newSchedule,
    isEditing: true,
    originalItem: undefined
  });
  savingScheduleId.value = -1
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
  } else {
    const index = editableSchedules.value.findIndex(s => s === row);
    if (index !== -1) {
      editableSchedules.value.splice(index, 1);
    }
  }
  row.isEditing = false;
  row.originalItem = undefined;
};

const handleScheduleChange = (row: EditableSchedule) => {
  calculateTotalAmount(row.item);
};

const handleSetMaxQuantity = (row: EditableSchedule) => {
  row.item.quantity = Math.max(0, (Number(props.plan.demandQty) || 0));
  handleScheduleChange(row);
};

const calculateTotalAmount = (schedule: MaterialScheduleDto) => {
  const quantity = Number(schedule.quantity) || 0;
  const unitPrice = Number(schedule.unitPrice) || 0;
  schedule.totalAmount = quantity > 0 && unitPrice > 0 ? quantity * unitPrice : undefined;
};

const handleSave = async (row: EditableSchedule) => {
  if (props.plan.purchaseCompleted) {
    Notifier.messageWarning('该物料计划已完成，不允许保存采购计划');
    return;
  }
  if (!props.plan.supplier?.id) {
    Notifier.messageWarning('物料未关联供应商，无法创建采购计划');
    return;
  }
  if (!row.item.deliveryDate) {
    Notifier.messageWarning('请选择交期');
    return;
  }
  if (!row.item.currency) {
    Notifier.messageWarning('请选择币种');
    return;
  }
  if (!row.item.quantity || Number(row.item.quantity) <= 0) {
    Notifier.messageWarning('请设置采购数量');
    return;
  }
  if (!props.plan?.id) {
    Notifier.messageError('物料需求计划ID不存在');
    return;
  }

  try {
    savingScheduleId.value = row.item.id;
    if (!row.item.supplierId && props.plan.supplier?.id) {
      row.item.supplierId = props.plan.supplier.id;
      row.item.supplier = props.plan.supplier;
    }
    const saved = await materialScheduleApi.saveSchedule(props.plan.id, row.item);
    row.item = {...saved};
    row.isEditing = false;
    row.originalItem = undefined;
    Notifier.messageSuccess(row.item.id ? '采购计划已更新' : '采购计划已创建');
    await querySchedules();
    await refreshPlan();
    emits('changed');
  } catch (e) {
    console.error('保存采购计划失败:', e);
  } finally {
    savingScheduleId.value = -1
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

</script>
