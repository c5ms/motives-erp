<template>
  <div class="p-1 h-full flex flex-col space-y-1">
    <bulk-order-cell :bulk-order="props.request.bulkOrder!" :customer="props.request.customer"/>

    <div class="flex justify-center items-center space-x-1 border p-1 border-gray-200 bg-blue-50 w-full">
      <div class="w-12">
        <app-tag v-if="plan.productionCompleted" type="success">已完成</app-tag>
        <app-tag v-if="!plan.productionCompleted" type="primary">未完成</app-tag>
      </div>
      <div class="grow">
        <progress-line :total="plan.demand || 0" :value="plan.produced || 0" warning-if-overflow/>
      </div>
      <el-button v-if="!plan.productionCompleted" :disabled="plan.productionCompleted" :icon="Check" type="primary" @click="handleCompleteProduction">完成生产</el-button>
      <el-button v-if="plan.productionCompleted" :disabled="!plan.productionCompleted" :icon="Play" type="primary" @click="handlePendingProduction">继续生产</el-button>
    </div>

    <div class="flex-1 flex gap-1 grow">
      <app-panel :isLoading="isLoading" class="flex-3" title="日报列表">
        <template #buttons>
          <el-button v-if="isDev" :icon="MagicStick" :loading="isRandomFilling" type="warning" @click="handleRandomFill">随机填写</el-button>
          <el-button :icon="Refresh" :loading="isLoading" type="primary" @click="queryReports()">刷新</el-button>
        </template>
        <div class="space-y-2">
          <production-report-chart :reports="reports"/>
          <el-table :data="reports" border highlight-current-row row-key="id" show-overflow-tooltip @row-click="handleSelectReport">
            <el-table-column align="center" label="#" prop="id" width="60"/>
            <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="日期" prop="reportDate" width="110"/>
            <el-table-column label="工厂" prop="factory.shortName"/>
            <el-table-column label="备注" min-width="150" prop="remark" show-overflow-tooltip>
              <template #default="{row}">
                <span class="text-gray-600">{{ row.remark || '-' }}</span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </app-panel>
      <app-panel class="flex-2">
        <template #title>
          {{ reportEditor.isEdit ? `编辑日报 #${reportEditor.data.id}` : '新建日报' }}
        </template>
        <template #buttons>
          <el-button v-if="reportEditor.isEdit" :disabled="!canEdit" :icon="AddOne" type="primary" @click="handleNew">新建</el-button>
          <el-button v-if="reportEditor.isEdit && canEdit" :icon="Delete" type="danger" @click="handleDelete(reportEditor.data)">删除</el-button>
          <el-button :disabled="!canSave" :icon="Save" :loading="reportEditor.isWriting" type="primary" @click="handleSave">{{ reportEditor.isEdit ? '更新' : '保存' }}</el-button>
        </template>
        <el-form ref="reportFormRef" :model="reportEditor.data" label-width="4em" @submit.prevent>
          <el-form-item :rules="[{required: true, message: '请选择日报日期', trigger: 'change'}]" label="日期" prop="reportDate">
            <el-date-picker v-model="reportEditor.data.reportDate" :disabled="reportEditor.isEdit || !canEdit" format="YYYY-MM-DD" placeholder="选择日报日期" type="date" value-format="YYYY-MM-DD"/>
          </el-form-item>
          <el-form-item :rules="[{required: true, message: '请选择工厂', trigger: 'change'}]" label="工厂" prop="factoryId">
            <el-select v-model="reportEditor.data.factoryId" :disabled="reportEditor.isEdit || !canEdit" placeholder="请选择工厂">
              <el-option v-for="factory in availableFactories" :key="factory.id" :label="factory.shortName" :value="factory.id"/>
            </el-select>
          </el-form-item>
          <el-form-item label="颜色" prop="color">
            <el-select v-model="reportEditor.data.color" :disabled="!canEdit" clearable placeholder="不选择颜色（默认）">
              <el-option v-for="color in availableColors" :key="color" :label="color" :value="color"/>
            </el-select>
          </el-form-item>
          <el-form-item label="备注" prop="remark">
            <el-input v-model="reportEditor.data.remark" :disabled="!canEdit" :rows="3" maxlength="500" placeholder="请输入备注" show-word-limit type="textarea"/>
          </el-form-item>
        </el-form>
      </app-panel>
    </div>
  </div>
</template>

<script lang="ts" setup>
import {AddOne, Check, Delete, Play, Refresh, Save} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import productionReportApi from "@/application/api/productionReportApi.ts";
import type { ProductionReportDto } from "@/application/model/dto/ProductionReportDto"
import {SystemFormats} from "@/application/common/const.ts";
import type { ProductionRequestDto } from "@/application/model/dto/ProductionRequestDto"
import type { FactoryDto } from "@/application/model/dto/FactoryDto"
import {computed, onMounted, ref, useTemplateRef, watch} from "vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import Notifier from "@/framework/util/Notifier.ts";
import type {FormInstance} from "element-plus";
import ProductionReportChart from "./ProductionReportChart.vue";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import AppTag from "@/framework/component/AppTag.vue";
import productionRequestApi from "@/application/api/productionRequestApi.ts";
import dayjs from "dayjs";
import {MagicStick} from "@element-plus/icons-vue";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";

const props = defineProps<{
  plan: ProductionRequestDto;
}>();

const emits = defineEmits<{
  changed: [];
}>();

const plan = ref<ProductionRequestDto>(props.request);

const reports = ref<ProductionReportDto[]>([]);
const isLoading = ref(false);
const isRandomFilling = ref(false);
const availableFactories = ref<FactoryDto[]>([]);
const reportEditor = useDataEditor<ProductionReportDto>();
const reportFormRef = useTemplateRef<FormInstance>('reportFormRef');

const isDev = !import.meta.env.PROD;

const canEdit = computed(() => {
  return !plan.value.productionCompleted;
});

const canSave = computed(() => {
  return canEdit.value && reportEditor.data.reportDate && reportEditor.data.factoryId;
});

const availableColors = computed(() => {
  if (!props.request.items) return [];
  const colors = new Set<string>();
  props.request.items.forEach(item => {
    if (item.bulkOrderItem?.color) {
      colors.add(item.bulkOrderItem.color);
    }
  });
  return Array.from(colors).sort();
});

const queryReports = async () => {
  try {
    isLoading.value = true;
    reports.value = await productionReportApi.listByPlanId(props.request.id!);
  } finally {
    isLoading.value = false;
  }
};


const loadAvailableFactories = async () => {
  try {
    availableFactories.value = await productionReportApi.getAvailableFactories(props.request.id!);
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
    planId: props.request.id,
    factoryId: availableFactories.value[0]?.id,
    color: undefined,
    remark: ''
  } as ProductionReportDto);
};

const handleSelectReport = (report: ProductionReportDto) => {
  reportEditor.edit({...report});
};

const handleSave = async () => {
  if (!reportFormRef.value) return;
  if (!canEdit.value) {
    Notifier.messageWarning('生产计划已完成，不允许保存日报');
    return;
  }
  try {
    await reportFormRef.value.validate();
    const saveData = {...reportEditor.data} as ProductionReportDto;
    reportEditor.startWriting();
    const saved = await productionReportApi.save(saveData);
    reportEditor.merge(saved);
    Notifier.messageSuccess(reportEditor.isEdit ? '日报已更新' : '日报已创建');
    await queryReports();
    emits('changed');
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
    isLoading.value = true;
    await productionReportApi.delete(report.id);
    Notifier.messageSuccess('删除成功');
    await queryReports();
    if (reportEditor.data.id === report.id) {
      handleNew();
    }
    emits('changed');
  } finally {
    isLoading.value = false;
  }
};


const handleCompleteProduction = async () => {
  await Notifier.messageConfirm('确认完成生产吗？完成后将标记该生产计划的生产状态为已完成。');
  const updated = await productionRequestApi.completeProduction(plan.value.id!);
  Object.assign(plan.value, updated);
  emits('changed');
};

const handlePendingProduction = async () => {
  await Notifier.messageConfirm('确认继续生产吗？继续后将允许修改该生产计划的生产记录。');
  const updated = await productionRequestApi.pendingProduction(plan.value.id!);
  Object.assign(plan.value, updated);
  handleNew();
  emits('changed');
};

const handleRandomFill = async () => {
  try {
    await Notifier.messageConfirm('确认随机填写日报吗？将生成最近7天的随机日报数据。');
    isRandomFilling.value = true;
    await productionReportApi.randomFill(props.request.id!);
    Notifier.messageSuccess('随机填写完成');
    await queryReports();
    emits('changed');
  } finally {
    isRandomFilling.value = false;
  }
};

watch(() => props.request, (newPlan) => {
  Object.assign(plan.value, newPlan);
}, {deep: true});

onMounted(async () => {
  await queryReports();
  await loadAvailableFactories();
  if (canEdit.value) {
    handleNew();
  }
});

</script>
