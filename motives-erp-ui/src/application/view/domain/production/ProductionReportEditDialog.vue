<template>
  <app-window v-model="visible" :title="reportEditor.isEdit ? `编辑日报 #${reportEditor.data.id}` : '新建日报'" width="800px" height="600px" @close="handleClose">
    <div v-if="reportEditor.data" class="h-full flex flex-col p-4">
      <el-form ref="reportFormRef" :model="reportEditor.data" label-width="7em" @submit.prevent class="flex-1 overflow-y-auto space-y-4">
        <div class="grid grid-cols-2 gap-x-4 gap-y-2">
          <el-form-item label="日期" prop="reportDate" :rules="[{required: true, message: '请选择日报日期', trigger: 'change'}]">
            <el-date-picker v-model="reportEditor.data.reportDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日报日期" :disabled="reportEditor.isEdit || !canEdit" class="report-form-input" style="width: 200px;"/>
          </el-form-item>
          <el-form-item label="工厂" prop="factoryId" :rules="[{required: true, message: '请选择工厂', trigger: 'change'}]">
            <el-select v-model="reportEditor.data.factoryId" placeholder="请选择工厂" :disabled="true" class="report-form-input">
              <el-option v-for="factory in availableFactories" :key="factory.id" :label="factory.shortName" :value="factory.id"/>
            </el-select>
          </el-form-item>
          <el-form-item label="颜色" prop="color">
            <el-input v-model="reportEditor.data.color" placeholder="请输入颜色" :disabled="!canEdit" class="report-form-input" maxlength="50"/>
          </el-form-item>
          <el-form-item label="生产班组" prop="productionTeam">
            <el-input v-model="reportEditor.data.productionTeam" :disabled="!canEdit" placeholder="请输入生产班组" maxlength="50" class="report-form-input"/>
          </el-form-item>
          <el-form-item label="在册人数" prop="registeredCount">
            <el-input v-model.number="reportEditor.data.registeredCount" type="number" :disabled="!canEdit" placeholder="请输入在册人数" class="report-form-input"/>
          </el-form-item>
          <el-form-item label="出勤人数" prop="attendanceCount">
            <el-input v-model.number="reportEditor.data.attendanceCount" type="number" :disabled="!canEdit" placeholder="请输入出勤人数" class="report-form-input"/>
          </el-form-item>
          <el-form-item label="裁剪数量" prop="cuttingQuantity">
            <el-input v-model.number="reportEditor.data.cuttingQuantity" type="number" :disabled="!canEdit" placeholder="请输入裁剪数量" class="report-form-input"/>
          </el-form-item>
          <el-form-item label="上线数量" prop="onlineQuantity">
            <el-input v-model.number="reportEditor.data.onlineQuantity" type="number" :disabled="!canEdit" placeholder="请输入上线数量" class="report-form-input"/>
          </el-form-item>
          <el-form-item label="下线数量" prop="offlineQuantity">
            <el-input v-model.number="reportEditor.data.offlineQuantity" type="number" :disabled="!canEdit" placeholder="请输入下线数量" class="report-form-input"/>
          </el-form-item>
          <el-form-item label="整熨数量" prop="ironingQuantity">
            <el-input v-model.number="reportEditor.data.ironingQuantity" type="number" :disabled="!canEdit" placeholder="请输入整熨数量" class="report-form-input"/>
          </el-form-item>
          <el-form-item label="包装数量" prop="packagingQuantity">
            <el-input v-model.number="reportEditor.data.packagingQuantity" type="number" :disabled="!canEdit" placeholder="请输入包装数量" class="report-form-input"/>
          </el-form-item>
          <el-form-item label="备注" prop="remark" class="col-span-2">
            <el-input v-model="reportEditor.data.remark" type="textarea" :rows="3" :disabled="!canEdit" placeholder="请输入备注" maxlength="500" show-word-limit class="report-form-textarea"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="flex justify-end space-x-2 pt-4 mt-4">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="danger" :icon="Delete" @click="handleDelete" v-if="reportEditor.isEdit && canEdit">删除</el-button>
        <el-button type="primary" :icon="Save" :loading="reportEditor.isWriting" @click="handleSave" :disabled="!canSave">{{ reportEditor.isEdit ? '更新' : '保存' }}</el-button>
      </div>
    </div>
  </app-window>
</template>

<script setup lang="ts">
import {computed, useTemplateRef, watch} from "vue";
import {Delete, Save} from "@icon-park/vue-next";
import AppWindow from "@/framework/component/AppWindow.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import type {FormInstance} from "element-plus";
import type ProductionReportDto from "@/application/model/dto/ProductionReportDto.ts";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto.ts";
import type FactoryDto from "@/application/model/dto/FactoryDto.ts";
import productionReportApi from "@/application/api/productionReportApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import dayjs from "dayjs";

const props = defineProps<{
  plan: ProductionPlanDto;
  availableFactories: FactoryDto[];
  scheduleId?: number;
  modelValue: boolean;
}>();

const emits = defineEmits<{
  'update:modelValue': [value: boolean];
  saved: [];
  deleted: [];
}>();

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emits('update:modelValue', value)
});

const reportEditor = useDataEditor<ProductionReportDto>();
const reportFormRef = useTemplateRef<FormInstance>('reportFormRef');

const canEdit = computed(() => {
  return props.plan && !props.plan.productionCompleted;
});

const canSave = computed(() => {
  return canEdit.value && reportEditor.data.reportDate && reportEditor.data.factoryId;
});

const handleClose = () => {
  visible.value = false;
  reportEditor.close();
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
    emits('saved');
    handleClose();
  } catch (error: any) {
    console.error('保存日报失败:', error);
    if (error?.isClientError && error?.httpResponse?.message) {
      return;
    }
    const errorMessage = error?.httpResponse?.message || error?.response?.data?.message || error?.message || '保存日报失败';
    if (errorMessage !== '保存日报失败') {
      Notifier.messageError(errorMessage);
    }
  } finally {
    reportEditor.finishWriting();
  }
};

const handleDelete = async () => {
  if (!reportEditor.data.id) {
    return;
  }
  if (!canEdit.value) {
    Notifier.messageWarning('生产计划已完成，不允许删除日报');
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该日报吗？');
    await productionReportApi.delete(reportEditor.data.id);
    Notifier.messageSuccess('删除成功');
    handleClose();
    emits('deleted');
  } catch (error) {
    console.error('删除日报失败:', error);
  }
};

const openNew = () => {
    reportEditor.edit({
      reportDate: dayjs().format('YYYY-MM-DD'),
      planId: props.plan.id,
      scheduleId: props.scheduleId,
      factoryId: props.availableFactories[0]?.id,
      color: undefined,
      productionTeam: undefined,
    registeredCount: 0,
    attendanceCount: 0,
    cuttingQuantity: 0,
    onlineQuantity: 0,
    offlineQuantity: 0,
    ironingQuantity: 0,
    packagingQuantity: 0,
    remark: ''
  } as ProductionReportDto);
  visible.value = true;
};

const openEdit = (report: ProductionReportDto) => {
  reportEditor.edit({
    ...report,
    scheduleId: report.scheduleId || props.scheduleId
  });
  visible.value = true;
};

defineExpose({
  openNew,
  openEdit
});

watch(visible, (newVal) => {
  if (!newVal) {
    reportEditor.close();
  }
});
</script>

<style scoped>
.report-form-input {
  width: 200px;
}

.report-form-input[style*="width: 200px"] {
  width: 200px !important;
  max-width: 200px !important;
  min-width: 200px !important;
}

.report-form-input[style*="width: 200px"] :deep(*) {
  box-sizing: border-box;
}

.report-form-textarea {
  width: 100%;
}

</style>
