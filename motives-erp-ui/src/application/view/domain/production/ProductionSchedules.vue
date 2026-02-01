<template>
  <div class="p-1 h-full flex flex-col space-y-1">
    <app-panel :isLoading="isLoading" class="flex-2" title="排产列表">
      <template #buttons>
        <el-button :disabled="!canSchedule" :icon="AddOne" type="primary" @click="handleNew">新建排产</el-button>
        <el-button v-if="isDev" :icon="MagicStick" :loading="isRandomFilling" type="warning" @click="handleRandomFill">随机排产</el-button>
        <el-button :icon="Refresh" :loading="isLoading" type="primary" @click="querySchedules()">刷新</el-button>
      </template>
      <div class="space-y-2">
        <el-table :data="schedules" :row-class-name="getRowClassName" border highlight-current-row row-key="id" show-overflow-tooltip @row-click="handleSelectSchedule">
          <el-table-column align="center" label="#" prop="id" width="60"/>
          <el-table-column v-slot="{row}" label="工厂" prop="factory.shortName" width="130">
            <span class="font-semibold text-blue-500">{{ row.factory?.shortName || '-' }}</span>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="工厂交期" prop="deliveryDate" width="120"/>
          <el-table-column v-slot="{row}" align="right" label="排产数量" prop="quantity" width="110">
            <span class="font-semibold text-orange-600">{{ utils.formatter.number(row.quantity || 0) }}</span>
          </el-table-column>
          <el-table-column v-slot="{row}" align="right" label="加工单价" width="150">
            <span class="text-orange-600">{{ row.unitPrice ? formatMoney(row.unitPrice, row.currency) : '待定' }}</span>
          </el-table-column>
          <el-table-column v-slot="{row}" align="right" label="总金额" width="150">
            <span class="font-bold text-orange-600">{{ row.totalAmount ? formatMoney(row.totalAmount, row.currency) : '-' }}</span>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="齐料日" prop="materialReadyDate" width="100"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="放料日" prop="materialReleaseDate" width="100"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="开裁日" prop="actualCuttingDate" width="100"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="投产日" prop="productionStartDate" width="100"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.ProductionScheduleContractStatus)" align="center" label="合同状态" prop="contractStatus" width="80"/>
          <el-table-column align="center" fixed="right" label="操作" width="180">
            <template #default="{row}">
              <el-button :disabled="!canSchedule || !permissions.edit(row)" :icon="Edit" size="small" type="primary" @click.stop="handleEdit(row)">编辑</el-button>
              <el-button :disabled="!canSchedule || !permissions.delete(row)" :icon="Delete" size="small" type="danger" @click.stop="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </app-panel>
    <production-schedule-edit-dialog ref="editDialogRef" v-model="editDialogVisible" :plan="plan" @deleted="handleDialogDeleted" @saved="handleDialogSaved"/>
  </div>
</template>

<script lang="ts" setup>
import {AddOne, Delete, Edit, Refresh} from "@icon-park/vue-next";
import {MagicStick} from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import {SystemFormats} from "@/application/common/const.ts";
import productionScheduleApi from "@/application/api/productionScheduleApi.ts";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import type ProductionRequestDto from "@/application/model/dto/ProductionRequestDto.ts";
import {computed, onMounted, ref, useTemplateRef} from "vue";
import Notifier from "@/framework/util/Notifier.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import ProductionScheduleService from "@/application/service/ProductionScheduleService.ts";
import ProductionPlanService from "@/application/service/ProductionRequestService.ts";
import utils from "@/framework/util/Utils.ts";
import ProductionScheduleEditDialog from "./ProductionScheduleEditDialog.vue";

const props = defineProps<{
  plan: ProductionRequestDto;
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
