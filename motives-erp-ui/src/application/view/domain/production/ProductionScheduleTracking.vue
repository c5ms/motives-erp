<template>
  <div class="p-1 h-full flex flex-col space-y-1">
    <app-panel title="生产详情" :isLoading="scheduleLoading.isLoading">
      <template #buttons>
        <el-button-group>
          <el-button type="success" :icon="Check" @click="handleSaveSchedule" v-if="isScheduleEditing" :loading="scheduleEditor.isWriting">保存</el-button>
          <el-button type="primary" :icon="Edit" @click="handleStartEditSchedule" v-if="!isScheduleEditing" :loading="scheduleEditor.isWriting">编辑</el-button>
          <el-button type="primary" :icon="Back" @click="handleCancelEditSchedule" v-if="isScheduleEditing" :loading="scheduleEditor.isWriting">取消</el-button>
        </el-button-group>
      </template>
      <el-descriptions :column="3" border v-if="schedule" class="schedule-descriptions">
        <el-descriptions-item label="排产ID">{{ schedule.id }}</el-descriptions-item>
        <el-descriptions-item label="加工厂">{{ schedule.factory?.shortName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="订单编号">
          <bulk-order-detail-link v-if="schedule.bulkOrder?.no" :no="schedule.bulkOrder.no"/>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="客户订单号">
          {{ schedule.bulkOrder?.customerOrderNo }}{{ schedule.bulkOrder?.customerOrderItemNo ? '-' + schedule.bulkOrder.customerOrderItemNo : '' }}
        </el-descriptions-item>
        <el-descriptions-item label="款号">{{ schedule.bulkOrder?.styleNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="工厂交期">
          {{ schedule.deliveryDate ? utils.formatter.date(schedule.deliveryDate, SystemFormats.date) : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="主面料到场日">
          {{ schedule.fabricArrivalDate ? utils.formatter.date(schedule.fabricArrivalDate, SystemFormats.date) : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="加工数量">{{ schedule.quantity || 0 }}</el-descriptions-item>
        <el-descriptions-item label="加工费单价">
          {{ schedule.unitPrice && schedule.currency ? utils.formatter.money(schedule.unitPrice, {currency: schedule.currency}) : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="加工费合计">
          {{ schedule.totalAmount && schedule.currency ? utils.formatter.money(schedule.totalAmount, {currency: schedule.currency}) : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="合同状态">
          <app-dict-render :dictionary="SysDictionary.ProductionScheduleContractStatus" :value="schedule.contractStatus"/>
        </el-descriptions-item>
        <el-descriptions-item label="合同编号" v-if="schedule.contractNo">
          <production-contract-detail-link v-if="schedule.contractId" :contract-id="schedule.contractId" :contract-no="schedule.contractNo">
            {{ schedule.contractNo }}
          </production-contract-detail-link>
          <span v-else>{{ schedule.contractNo }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="开裁日" class-name="schedule-item-fixed">
          <div class="schedule-date-picker-wrapper">
            <el-date-picker v-model="scheduleEditor.data.actualCuttingDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择实际裁剪日" :disabled="!isScheduleEditing" class="schedule-date-picker"/>
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="日产量（第一周）" class-name="schedule-item-fixed">
          <div class="schedule-input-wrapper">
            <el-input-number v-model="scheduleEditor.data.firstWeekCapacity" :step="1" :min="0" :disabled="!isScheduleEditing" placeholder="请输入日产量" class="schedule-input-number"/>
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="日产量（第二周）" class-name="schedule-item-fixed">
          <div class="schedule-input-wrapper">
            <el-input-number v-model="scheduleEditor.data.secondWeekCapacity" :step="1" :min="0" :disabled="!isScheduleEditing" placeholder="请输入日产量" class="schedule-input-number"/>
          </div>
        </el-descriptions-item>
      </el-descriptions>
    </app-panel>

    <div class="flex-1 flex gap-1 grow">
      <app-panel title="日报列表" :isLoading="reportLoading.isLoading" class="flex-3">
        <template #buttons>
          <el-button v-if="isDev" type="warning" :icon="MagicStick" size="small" :loading="isRandomFilling" @click="handleRandomFill">随机填写</el-button>
          <el-button type="primary" :icon="Refresh" size="small" :loading="reportLoading.isLoading" @click="queryReports()">刷新</el-button>
        </template>
        <div class="space-y-2">
          <production-report-chart :reports="reports"/>
          <el-table row-key="id" border :data="reports" highlight-current-row show-overflow-tooltip @row-click="handleSelectReport">
            <el-table-column label="#" prop="id" width="60" align="center"/>
            <el-table-column label="日期" prop="reportDate" width="110" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
            <el-table-column label="工厂" prop="factory.shortName"/>
            <el-table-column label="生产数量" width="100" align="right" v-slot="{row}">
              <span class="font-semibold text-blue-600">{{ row.quantity || 0 }}</span>
            </el-table-column>
            <el-table-column label="B品数量" width="100" align="right" v-slot="{row}">
              <span class="font-semibold text-red-600">{{ row.defectiveQuantity || 0 }}</span>
            </el-table-column>
            <el-table-column label="备注" prop="remark" min-width="150" show-overflow-tooltip>
              <template #default="{row}">
                <span class="text-gray-600">{{ row.remark || '-' }}</span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </app-panel>
      <app-panel class="flex-2">
        <template #title>
          {{reportEditor.isEdit ? `编辑日报 #${reportEditor.data.id}` : '新建日报'}}
        </template>
        <template #buttons>
          <el-button type="primary" :icon="AddOne" size="small" @click="handleNew" v-if="reportEditor.isEdit" :disabled="!canEdit">新建</el-button>
          <el-button type="danger" :icon="Delete" size="small" @click="handleDelete(reportEditor.data)" v-if="reportEditor.isEdit && canEdit">删除</el-button>
          <el-button type="primary" :icon="Save" size="small" :loading="reportEditor.isWriting" @click="handleSaveReport" :disabled="!canSave">{{ reportEditor.isEdit ? '更新' : '保存' }}</el-button>
        </template>
        <el-form ref="reportFormRef" :model="reportEditor.data" label-width="4em" @submit.prevent>
          <el-form-item label="日期" prop="reportDate" :rules="[{required: true, message: '请选择日报日期', trigger: 'change'}]">
            <el-date-picker v-model="reportEditor.data.reportDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日报日期" :disabled="reportEditor.isEdit || !canEdit"/>
          </el-form-item>
          <el-form-item label="工厂" prop="factoryId" :rules="[{required: true, message: '请选择工厂', trigger: 'change'}]">
            <el-select v-model="reportEditor.data.factoryId" placeholder="请选择工厂" :disabled="reportEditor.isEdit || !canEdit">
              <el-option v-for="factory in availableFactories" :key="factory.id" :label="factory.shortName" :value="factory.id"/>
            </el-select>
          </el-form-item>
          <el-form-item label="颜色" prop="selectedColor">
            <el-select v-model="reportEditor.data.selectedColor" placeholder="不选择颜色（默认）" clearable :disabled="!canEdit">
              <el-option v-for="color in availableColors" :key="color" :label="color" :value="color"/>
            </el-select>
          </el-form-item>
          <el-form-item label="生产数量" prop="quantity" :rules="[{required: true, message: '请输入生产数量', trigger: 'blur'}]">
            <el-input-number v-model="reportEditor.data.quantity" :step="1" :min="0" :disabled="!canEdit" placeholder="请输入生产数量" style="width: 100%"/>
          </el-form-item>
          <el-form-item label="B品数量" prop="defectiveQuantity">
            <el-input-number v-model="reportEditor.data.defectiveQuantity" :step="1" :min="0" :disabled="!canEdit" placeholder="请输入B品数量" style="width: 100%"/>
          </el-form-item>
          <el-form-item label="备注" prop="remark">
            <el-input v-model="reportEditor.data.remark" type="textarea" :rows="3" :disabled="!canEdit" placeholder="请输入备注" maxlength="500" show-word-limit/>
          </el-form-item>
        </el-form>
      </app-panel>
    </div>
  </div>
</template>

<script setup lang="ts">
import {ref, onMounted, watch, computed, useTemplateRef} from "vue";
import {Back, Check, Delete, Edit, Save, Refresh, AddOne} from "@icon-park/vue-next";
import {MagicStick} from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import productionScheduleApi from "@/application/api/productionScheduleApi.ts";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import productionPlanApi from "@/application/api/productionPlanApi.ts";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto.ts";
import {SystemFormats} from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import productionReportApi from "@/application/api/productionReportApi.ts";
import type ProductionReportDto from "@/application/model/dto/ProductionReportDto.ts";
import type ProductionReportItemDto from "@/application/model/dto/ProductionReportItemDto.ts";
import type FactoryDto from "@/application/model/dto/FactoryDto.ts";
import type {FormInstance} from "element-plus";
import dayjs from "dayjs";
import ProductionReportChart from "./ProductionReportChart.vue";

const props = defineProps<{
  scheduleId: number;
}>();

const schedule = ref<ProductionScheduleDto | null>(null);
const plan = ref<ProductionPlanDto | null>(null);
const scheduleLoading = useLoading();
const scheduleEditor = useDataEditor<ProductionScheduleDto & {actualCuttingDate?: string; firstWeekCapacity?: number; secondWeekCapacity?: number}>();
const isScheduleEditing = ref(false);
const reportLoading = useLoading();
const reports = ref<ProductionReportDto[]>([]);
const isRandomFilling = ref(false);
const availableFactories = ref<FactoryDto[]>([]);
const reportEditor = useDataEditor<ProductionReportDto & {selectedColor?: string}>();
const reportFormRef = useTemplateRef<FormInstance>('reportFormRef');

const isDev = !import.meta.env.PROD;

const canEdit = computed(() => {
  return plan.value && !plan.value.productionCompleted;
});

const canSave = computed(() => {
  return canEdit.value && reportEditor.data.reportDate && reportEditor.data.factoryId && reportEditor.data.quantity != null && reportEditor.data.quantity > 0;
});

const availableColors = computed(() => {
  if (!plan.value?.items) return [];
  const colors = new Set<string>();
  plan.value.items.forEach(item => {
    if (item.bulkOrderItem?.color) {
      colors.add(item.bulkOrderItem.color);
    }
  });
  return Array.from(colors).sort();
});

const loadSchedule = async () => {
  try {
    scheduleLoading.startLoading();
    const scheduleData = await productionScheduleApi.getById(props.scheduleId);
    if (scheduleData) {
      schedule.value = scheduleData;
      scheduleEditor.edit({
        ...scheduleData,
        actualCuttingDate: scheduleData.actualCuttingDate,
        firstWeekCapacity: scheduleData.firstWeekCapacity,
        secondWeekCapacity: scheduleData.secondWeekCapacity
      });
      isScheduleEditing.value = false;
      if (scheduleData.planId) {
        const planData = await productionPlanApi.getById(scheduleData.planId);
        if (planData) {
          plan.value = planData;
        }
      }
    }
  } catch (e) {
    console.error('加载排产详情失败:', e);
    Notifier.messageError('加载排产详情失败');
  } finally {
    scheduleLoading.finishLoading();
  }
};

const handleStartEditSchedule = () => {
  isScheduleEditing.value = true;
};

const handleCancelEditSchedule = () => {
  if (schedule.value) {
    scheduleEditor.edit({
      ...schedule.value,
      actualCuttingDate: schedule.value.actualCuttingDate,
      firstWeekCapacity: schedule.value.firstWeekCapacity,
      secondWeekCapacity: schedule.value.secondWeekCapacity
    });
  }
  isScheduleEditing.value = false;
};

const handleSaveSchedule = async () => {
  if (!schedule.value) return;
  try {
    scheduleEditor.startWriting();
    const updated = await productionScheduleApi.updateActualCuttingDate(
      props.scheduleId,
      scheduleEditor.data.actualCuttingDate || undefined,
      scheduleEditor.data.firstWeekCapacity,
      scheduleEditor.data.secondWeekCapacity
    );
    if (updated) {
      schedule.value = updated;
      scheduleEditor.merge(updated);
      isScheduleEditing.value = false;
      Notifier.messageSuccess('保存成功');
    }
  } catch (e) {
    console.error('保存失败:', e);
    Notifier.messageError('保存失败');
  } finally {
    scheduleEditor.finishWriting();
  }
};

const queryReports = async () => {
  if (!plan.value?.id) return;
  try {
    reportLoading.startLoading();
    reports.value = await productionReportApi.listByPlanId(plan.value.id);
  } finally {
    reportLoading.finishLoading();
  }
};

const loadAvailableFactories = async () => {
  if (!plan.value?.id) return;
  try {
    availableFactories.value = await productionReportApi.getAvailableFactories(plan.value.id);
  } catch (e) {
    console.error('加载可报工工厂列表失败:', e);
    Notifier.messageError('加载可报工工厂列表失败');
  }
};

const handleNew = () => {
  if (!canEdit.value) {
    Notifier.messageWarning('生产计划已完成，不允许新建日报');
    return;
  }
  reportEditor.edit({
    reportDate: dayjs().format('YYYY-MM-DD'),
    planId: plan.value!.id,
    factoryId: availableFactories.value[0]?.id,
    selectedColor: undefined,
    quantity: 0,
    defectiveQuantity: 0,
    remark: '',
    items: []
  } as ProductionReportDto & {selectedColor?: string});
};

const handleSelectReport = (report: ProductionReportDto) => {
  const reportData = {...report} as ProductionReportDto & {selectedColor?: string};
  if (report.items && report.items.length > 0) {
    reportData.quantity = report.items.reduce((sum, item) => sum + (item.quantity || 0), 0);
    reportData.defectiveQuantity = report.items.reduce((sum, item) => sum + (item.defectiveQuantity || 0), 0);
    const firstItem = report.items[0];
    if (firstItem.bulkOrderItem?.color) {
      reportData.selectedColor = firstItem.bulkOrderItem.color;
    }
  }
  reportEditor.edit(reportData);
};

const handleSaveReport = async () => {
  if (!reportFormRef.value) return;
  if (!canEdit.value) {
    Notifier.messageWarning('生产计划已完成，不允许保存日报');
    return;
  }
  try {
    await reportFormRef.value.validate();
    if (!reportEditor.data.quantity || reportEditor.data.quantity <= 0) {
      Notifier.messageWarning('请输入生产数量');
      return;
    }
    const saveData = {...reportEditor.data} as ProductionReportDto & {selectedColor?: string};
    const selectedColor = (saveData as any).selectedColor;
    let targetPlanItem = plan.value!.items?.[0];
    if (selectedColor) {
      const selectedPlanItem = plan.value!.items?.find(item => item.bulkOrderItem?.color === selectedColor);
      if (selectedPlanItem) {
        targetPlanItem = selectedPlanItem;
      }
    }
    if (targetPlanItem) {
      saveData.items = [{
        planItemId: targetPlanItem.id,
        planItem: targetPlanItem,
        bulkOrderItemId: targetPlanItem.bulkOrderItemId,
        bulkOrderItem: targetPlanItem.bulkOrderItem,
        quantity: saveData.quantity || 0,
        defectiveQuantity: saveData.defectiveQuantity || 0
      } as ProductionReportItemDto];
    }
    delete (saveData as any).selectedColor;
    reportEditor.startWriting();
    const saved = await productionReportApi.save(saveData);
    reportEditor.merge(saved);
    Notifier.messageSuccess(reportEditor.isEdit ? '日报已更新' : '日报已创建');
    await queryReports();
  } finally {
    reportEditor.finishWriting();
  }
};

const handleDelete = async (report: ProductionReportDto) => {
  if (!report.id) {
    return;
  }
  if (!canEdit.value) {
    Notifier.messageWarning('生产计划已完成，不允许删除日报');
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该日报吗？');
    reportLoading.startLoading();
    await productionReportApi.delete(report.id);
    Notifier.messageSuccess('删除成功');
    await queryReports();
    if (reportEditor.data.id === report.id) {
      handleNew();
    }
  } finally {
    reportLoading.finishLoading();
  }
};

const handleRandomFill = async () => {
  if (!plan.value?.id) return;
  try {
    await Notifier.messageConfirm('确认随机填写日报吗？将生成最近7天的随机日报数据。');
    isRandomFilling.value = true;
    await productionReportApi.randomFill(plan.value.id);
    Notifier.messageSuccess('随机填写完成');
    await queryReports();
  } finally {
    isRandomFilling.value = false;
  }
};

watch(() => props.scheduleId, () => {
  if (props.scheduleId) {
    loadSchedule();
  }
}, {immediate: true});

onMounted(async () => {
  if (props.scheduleId) {
    await loadSchedule();
    if (plan.value) {
      await queryReports();
      await loadAvailableFactories();
      if (canEdit.value) {
        handleNew();
      }
    }
  }
});
</script>

<style scoped>
.schedule-descriptions :deep(.el-descriptions__table) {
  table-layout: fixed;
}

.schedule-descriptions :deep(.schedule-item-fixed) {
  width: 33.33%;
}

.schedule-descriptions :deep(.schedule-item-fixed .el-descriptions__content) {
  min-width: 0;
  width: 100%;
  box-sizing: border-box;
  overflow: hidden;
}

.schedule-date-picker-wrapper,
.schedule-input-wrapper {
  width: 100%;
  max-width: 200px;
  display: block;
  min-width: 0;
  box-sizing: border-box;
}

.schedule-date-picker,
.schedule-input-number {
  width: 100%;
  min-width: 0;
  max-width: 200px;
  box-sizing: border-box;
}

.schedule-date-picker :deep(.el-input__wrapper),
.schedule-input-number :deep(.el-input__wrapper) {
  transition: box-shadow 0.2s cubic-bezier(0.645, 0.045, 0.355, 1);
  box-sizing: border-box;
  width: 100%;
}

.schedule-date-picker :deep(.el-input__wrapper:hover),
.schedule-input-number :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px var(--el-input-hover-border-color, var(--el-border-color-hover)) inset !important;
}

.schedule-date-picker :deep(.el-input),
.schedule-input-number :deep(.el-input) {
  width: 100%;
  box-sizing: border-box;
}
</style>
