<template>
  <div class="p-1 h-full flex flex-col space-y-1">
    <app-panel title="排产列表" :isLoading="isLoading" class="flex-1">
      <template #buttons>
        <el-button type="primary" :icon="AddOne" @click="handleNew" :disabled="!canSchedule">新建排产</el-button>
        <el-button v-if="isDev" type="warning" :icon="MagicStick"  :loading="isRandomFilling" @click="handleRandomFill">随机排产</el-button>
        <el-button type="primary" :icon="Refresh"  :loading="isLoading" @click="querySchedules()">刷新</el-button>
      </template>
      <div class="space-y-2">
        <el-table  row-key="id" border :data="schedules" highlight-current-row show-overflow-tooltip @row-click="handleSelectSchedule" :row-class-name="getRowClassName">
          <el-table-column label="#" prop="id" width="60" align="center"/>
          <el-table-column label="工厂" prop="factory.shortName" width="120"  v-slot="{row}">
            <span class="font-semibold text-blue-500">{{ row.factory?.shortName || '-' }}</span>
          </el-table-column>
          <el-table-column label="工厂交期" prop="deliveryDate" width="120" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="面料到场" prop="fabricArrivalDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="排产数量" prop="quantity" width="80" align="right" v-slot="{row}">
            <span class="font-semibold text-orange-600">{{ utils.formatter.number(row.quantity || 0) }}</span>
          </el-table-column>
          <el-table-column label="加工单价" width="100" align="right" v-slot="{row}">
            <span class="text-orange-600">{{ row.unitPrice ? formatMoney(row.unitPrice, row.currency) : '-' }}</span>
          </el-table-column>
          <el-table-column label="总金额" width="120" align="right" v-slot="{row}">
            <span class="font-bold text-orange-600">{{ row.totalAmount ? formatMoney(row.totalAmount, row.currency) : '-' }}</span>
          </el-table-column>
          <el-table-column label="齐料日" prop="materialReadyDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="放料日" prop="materialReleaseDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="开裁日" prop="actualCuttingDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="投产日" prop="productionStartDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="日产量（第一周）" prop="firstWeekCapacity" width="130" align="right" v-slot="{row}">
            <span>{{ row.firstWeekCapacity ? utils.formatter.number(row.firstWeekCapacity) : '-' }}</span>
          </el-table-column>
          <el-table-column label="日产量（第二周）" prop="secondWeekCapacity" width="130" align="right" v-slot="{row}">
            <span>{{ row.secondWeekCapacity ? utils.formatter.number(row.secondWeekCapacity) : '-' }}</span>
          </el-table-column>
          <el-table-column label="合同状态" prop="contractStatus" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.ProductionScheduleContractStatus)" />
          <el-table-column label="操作" width="180" align="center" fixed="right">
            <template #default="{row}">
              <el-button type="primary" :icon="Edit" size="small" @click.stop="handleEdit(row)" :disabled="!canSchedule || !permissions.edit(row)">编辑</el-button>
              <el-button type="danger" :icon="Delete" size="small" @click.stop="handleDelete(row)" :disabled="!canSchedule || !permissions.delete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </app-panel>
    <production-schedule-edit-dialog ref="editDialogRef" v-model="editDialogVisible" :plan="plan" @saved="handleDialogSaved" @deleted="handleDialogDeleted"/>
  </div>
</template>

<script setup lang="ts">
import {AddOne, Check, Delete, Edit, Play, Refresh} from "@icon-park/vue-next";
import {MagicStick} from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import {SystemFormats} from "@/application/common/const.ts";
import productionScheduleApi from "@/application/api/productionScheduleApi.ts";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto.ts";
import {computed, onMounted, ref, useTemplateRef} from "vue";
import Notifier from "@/framework/util/Notifier.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import ProductionScheduleService from "@/application/service/ProductionScheduleService.ts";
import ProductionPlanService from "@/application/service/ProductionPlanService.ts";
import productionPlanApi from "@/application/api/productionPlanApi.ts";
import utils from "@/framework/util/Utils.ts";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import ProductionScheduleEditDialog from "./ProductionScheduleEditDialog.vue";

const props = defineProps<{
  plan: ProductionPlanDto;
}>();

const emits = defineEmits<{
  changed: [];
}>();

const schedules = ref<ProductionScheduleDto[]>([]);
const isLoading = ref(false);
const isRandomFilling = ref(false);
const editDialogRef = useTemplateRef<InstanceType<typeof ProductionScheduleEditDialog>>('editDialogRef');
const editDialogVisible = ref(false);
const selectedSchedule = ref<ProductionScheduleDto | null>(null);

const isDev = !import.meta.env.PROD;

const canSchedule = computed(() => {
  return ProductionPlanService.canSchedule(props.plan);
});

const permissions = {
  edit(schedule: ProductionScheduleDto) {
    return canSchedule.value && ProductionScheduleService.canEdit(schedule);
  },
  delete(schedule: ProductionScheduleDto) {
    return canSchedule.value && ProductionScheduleService.canDelete(schedule);
  }
};

const formatMoney = (amount: number, currency?: string) => {
  return utils.formatter.money(amount, {currency: currency || 'CNY'});
};

const querySchedules = async () => {
  try {
    isLoading.value = true;
    schedules.value = await productionScheduleApi.listByPlanId(props.plan.id!);
  } finally {
    isLoading.value = false;
  }
};

const handleNew = () => {
  if (!canSchedule.value) {
    Notifier.messageWarning('生产计划已排产完成，不允许新建排产');
    return;
  }
  editDialogRef.value?.openNew();
};

const getRowClassName = ({row}: { row: ProductionScheduleDto }) => {
  return row.id === selectedSchedule.value?.id ? 'current-row' : '';
};

const handleSelectSchedule = (schedule: ProductionScheduleDto) => {
  selectedSchedule.value = schedule;
};

const handleEdit = (schedule: ProductionScheduleDto) => {
  if (!canSchedule.value) {
    Notifier.messageWarning('生产计划已排产完成，不允许编辑排产');
    return;
  }
  if (!permissions.edit(schedule)) {
    Notifier.messageWarning('不允许编辑该排产记录');
    return;
  }
  editDialogRef.value?.openEdit(schedule);
};

const handleDelete = async (schedule: ProductionScheduleDto) => {
  if (!schedule.id) {
    return;
  }
  if (!canSchedule.value) {
    Notifier.messageWarning('生产计划已排产完成，不允许删除排产');
    return;
  }
  if (!permissions.delete(schedule)) {
    Notifier.messageWarning('不允许删除该排产记录');
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该排产记录吗？');
    isLoading.value = true;
    await productionScheduleApi.deleteSchedule(schedule.id);
    Notifier.messageSuccess('删除成功');
    await querySchedules();
    selectedSchedule.value = null;
    emits('changed');
  } finally {
    isLoading.value = false;
  }
};

const handleDialogSaved = async () => {
  await querySchedules();
  emits('changed');
};

const handleDialogDeleted = async () => {
  await querySchedules();
  selectedSchedule.value = null;
  emits('changed');
};

const handleCompleteSchedule = async () => {
  await Notifier.messageConfirm('确认完成排产吗？完成后将标记该生产计划的排产状态为已完成。');
  const updated = await productionPlanApi.completeSchedule(props.plan.id!);
  Object.assign(props.plan, updated);
  emits('changed');
};

const handlePendingSchedule = async () => {
  await Notifier.messageConfirm('确认重排吗？重排后将允许修改该生产计划的排产记录。');
  const updated = await productionPlanApi.pendingSchedule(props.plan.id!);
  Object.assign(props.plan, updated);
  emits('changed');
};


const handleRandomFill = async () => {
  try {
    await Notifier.messageConfirm('确认随机排产吗？将生成4条随机排产记录，尽量分配给不同工厂。');
    isRandomFilling.value = true;
    await productionScheduleApi.randomFill(props.plan.id!);
    Notifier.messageSuccess('随机排产完成');
    await querySchedules();
    emits('changed');
  } finally {
    isRandomFilling.value = false;
  }
};

onMounted(async () => {
  await querySchedules();
});

</script>
