<template>
  <div class="p-1 h-full flex flex-col space-y-1">
    <el-descriptions :column="2" border size="small">
      <el-descriptions-item label="订单编号">
        <sales-order-detail-link v-if="props.plan.salesOrder?.no" :no="props.plan.salesOrder.no"/>
        <span v-else class="text-gray-400">-</span>
      </el-descriptions-item>
      <el-descriptions-item label="客户订单号">
        <span class="font-semibold">{{ props.plan.salesOrder?.customerOrderNo || '-' }}{{ props.plan.salesOrder?.customerOrderItemNo ? '-' + props.plan.salesOrder.customerOrderItemNo : '' }}</span>
      </el-descriptions-item>
      <el-descriptions-item label="客户">{{ props.plan.customer?.shortName || '-' }}</el-descriptions-item>
      <el-descriptions-item label="款号">
        <span class="font-mono font-semibold">{{ props.plan.styleNo || '-' }}</span>
      </el-descriptions-item>
      <el-descriptions-item label="订单件数">
        <span class="font-semibold text-blue-600">{{ props.plan.salesOrder?.totalQuantity || 0 }}</span>
      </el-descriptions-item>
      <el-descriptions-item label="订单交期">
        <span class="font-semibold">{{ plan.salesOrder?.deliveryDate || '-' }}</span>
      </el-descriptions-item>
    </el-descriptions>

    <div class="flex justify-center items-center space-x-1 border p-1 border-gray-200 bg-blue-50 w-full">
      <div class="w-12">
        <app-tag v-if="plan.productionCompleted" type="success">已完成</app-tag>
        <app-tag v-if="!plan.productionCompleted" type="primary">未完成</app-tag>
      </div>
      <div class="grow">
        <progress-line :value="plan.produced || 0" :total="plan.demand || 0"  warning-if-overflow/>
      </div>
      <el-button type="primary" :icon="Check" @click="handleCompleteProduction" v-if="!plan.productionCompleted" :disabled="plan.productionCompleted">完成生产</el-button>
      <el-button type="primary" :icon="Undo" @click="handlePendingProduction" v-if="plan.productionCompleted" :disabled="!plan.productionCompleted">继续生产</el-button>
    </div>

    <div class="flex-1 flex gap-1 grow">
      <app-panel title="日报列表" :isLoading="isLoading" class="flex-3">
        <template #buttons>
          <el-button v-if="isDev" type="warning" :icon="MagicStick" size="small" :loading="isRandomFilling" @click="handleRandomFill">随机填写</el-button>
          <el-button type="primary" :icon="Refresh" size="small" :loading="isLoading" @click="queryReports()">刷新</el-button>
        </template>
        <div class="space-y-2">
          <production-report-chart :reports="reports"/>
          <el-table height="auto" row-key="id" border :data="reports" highlight-current-row show-overflow-tooltip @row-click="handleSelectReport">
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
      <app-panel  class="flex-2">
        <template #title>
          {{reportEditor.isEdit ? `编辑日报 #${reportEditor.data.id}` : '新建日报'}}
        </template>
        <template #buttons>
          <el-button type="primary" :icon="AddOne" size="small" @click="handleNew" v-if="reportEditor.isEdit" :disabled="!canEdit">新建</el-button>
          <el-button type="danger" :icon="Delete" size="small" @click="handleDelete(reportEditor.data)" v-if="reportEditor.isEdit && canEdit">删除</el-button>
          <el-button type="primary" :icon="Save" size="small" :loading="reportEditor.isWriting" @click="handleSave" :disabled="!canSave">{{ reportEditor.isEdit ? '更新' : '保存' }}</el-button>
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
          <el-form-item label="备注" prop="remark">
            <el-input v-model="reportEditor.data.remark" type="textarea" :rows="3" :disabled="!canEdit" placeholder="请输入备注" maxlength="500" show-word-limit/>
          </el-form-item>
          <el-form-item label="项目" v-if="reportEditor.data.items && reportEditor.data.items.length > 0">
            <el-table :data="reportEditor.data.items" border stripe size="small">
              <el-table-column label="颜色" prop="salesOrderItem.color" width="90" align="center" class-name="font-semibold"/>
              <el-table-column label="尺码" prop="salesOrderItem.size" width="80" align="center" class-name="font-semibold"/>
              <el-table-column label="生产数量" prop="quantity" min-width="80" align="left">
                <template #default="{row}">
                  <el-input-number v-model="row.quantity" :step="1" :min="0"  :disabled="!canEdit"/>
                </template>
              </el-table-column>
              <el-table-column label="B品数量" prop="defectiveQuantity" min-width="80" align="left">
                <template #default="{row}">
                  <el-input-number v-model="row.defectiveQuantity" :step="1" :min="0"  :disabled="!canEdit"/>
                </template>
              </el-table-column>
            </el-table>
            <div v-if="reportEditor.data.items && reportEditor.data.items.length > 0" class="bg-gray-50 px-3 py-2 border border-gray-200 mt-1">
              <div class="flex items-center justify-between text-sm">
                <span class="text-gray-600">生产数量合计：</span>
                <span class="font-bold text-blue-600 text-lg">{{ getTotalReportQuantity() }} 件</span>
              </div>
            </div>
          </el-form-item>
        </el-form>
      </app-panel>
    </div>
  </div>
</template>

<script setup lang="ts">
import {AddOne, Check, Delete, Refresh, Save, Undo} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import productionReportApi from "@/application/api/productionReportApi.ts";
import type ProductionReportDto from "@/application/model/dto/ProductionReportDto.ts";
import type ProductionReportItemDto from "@/application/model/dto/ProductionReportItemDto.ts";
import SalesOrderDetailLink from "@/application/view/component/order/SalesOrderDetailLink.vue";
import {SystemFormats} from "@/application/common/const.ts";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto.ts";
import type FactoryDto from "@/application/model/dto/FactoryDto.ts";
import {computed, onMounted, ref, useTemplateRef, watch} from "vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import Notifier from "@/framework/util/Notifier.ts";
import type {FormInstance} from "element-plus";
import ProductionReportChart from "./ProductionReportChart.vue";
import ProgressLine from "@/application/view/component/common/ProgressLine.vue";
import AppTag from "@/framework/component/AppTag.vue";
import productionPlanApi from "@/application/api/productionPlanApi.ts";
import dayjs from "dayjs";
import {MagicStick} from "@element-plus/icons-vue";

const props = defineProps<{
  plan: ProductionPlanDto;
}>();

const emits = defineEmits<{
  changed: [];
}>();

const plan = ref<ProductionPlanDto>(props.plan);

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
  return canEdit.value && reportEditor.data.reportDate && reportEditor.data.factoryId && reportEditor.data.items && reportEditor.data.items.length > 0;
});

const queryReports = async () => {
  try {
    isLoading.value = true;
    reports.value = await productionReportApi.listByPlanId(props.plan.id!);
  } finally {
    isLoading.value = false;
  }
};

const getTotalReportQuantity = () => {
  if (!reportEditor.data.items) return 0;
  return reportEditor.data.items.reduce((sum, item) => sum + (item.quantity || 0), 0);
};

const loadAvailableFactories = async () => {
  try {
    availableFactories.value = await productionReportApi.getAvailableFactories(props.plan.id!);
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
    planId: props.plan.id,
    factoryId: availableFactories.value[0]?.id,
    remark: '',
    items: props.plan.items?.map((planItem) => ({
      planItemId: planItem.id,
      planItem: planItem,
      salesOrderItemId: planItem.salesOrderItemId,
      salesOrderItem: planItem.salesOrderItem,
      quantity: 0,
      defectiveQuantity: 0
    } as ProductionReportItemDto))
  } as ProductionReportDto);
};

const handleSelectReport = (report: ProductionReportDto) => {
  reportEditor.edit(report);
  if (report.items && report.items.length > 0) {
    reportEditor.data.items = report.items.map(item => ({
      ...item
    }));
  }
};

const handleSave = async () => {
  if (!reportFormRef.value) return;
  if (!canEdit.value) {
    Notifier.messageWarning('生产计划已完成，不允许保存日报');
    return;
  }
  try {
    await reportFormRef.value.validate();
    if (!reportEditor.data.items || reportEditor.data.items.length === 0) {
      Notifier.messageWarning('没有可填报的项目');
      return;
    }
    const hasQuantity = reportEditor.data.items.some(item => (item.quantity || 0) > 0);
    if (!hasQuantity) {
      Notifier.messageWarning('请至少设置一条生产数量大于0的明细');
      return;
    }
    reportEditor.startWriting();
    const saved = await productionReportApi.save(reportEditor.data);
    reportEditor.merge(saved);
    Notifier.messageSuccess(reportEditor.isEdit ? '日报已更新' : '日报已创建')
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
  const updated = await productionPlanApi.completeProduction(plan.value.id!);
  Object.assign(plan.value, updated);
  emits('changed');
};

const handlePendingProduction = async () => {
  await Notifier.messageConfirm('确认继续生产吗？继续后将允许修改该生产计划的生产记录。');
  const updated = await productionPlanApi.pendingProduction(plan.value.id!);
  Object.assign(plan.value, updated);
  handleNew();
  emits('changed');
};

const handleRandomFill = async () => {
  try {
    await Notifier.messageConfirm('确认随机填写日报吗？将生成最近7天的随机日报数据。');
    isRandomFilling.value = true;
    await productionReportApi.randomFill(props.plan.id!);
    Notifier.messageSuccess('随机填写完成');
    await queryReports();
    emits('changed');
  } finally {
    isRandomFilling.value = false;
  }
};

watch(() => props.plan, (newPlan) => {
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
