<template>
  <app-window v-model="visible" :title="reportEditor.isEdit ? `编辑日报 #${reportEditor.data.id}` : '新建日报'" height="600px" width="800px" @close="handleClose">
    <div v-if="reportEditor.data" class="h-full flex flex-col p-4">
      <el-form ref="reportFormRef" :model="reportEditor.data" class="flex-1 overflow-y-auto space-y-4" label-width="7em" @submit.prevent>
        <div class="grid grid-cols-2 gap-x-4 gap-y-2">
          <el-form-item :rules="[{required: true, message: '请选择日报日期', trigger: 'change'}]" label="日期" prop="reportDate">
            <el-date-picker v-model="reportEditor.data.reportDate" :disabled="reportEditor.isEdit || !canEdit" class="report-form-input" format="YYYY-MM-DD" placeholder="选择日报日期" style="width: 200px;" type="date" value-format="YYYY-MM-DD"/>
          </el-form-item>
          <el-form-item :rules="[{required: true, message: '请选择工厂', trigger: 'change'}]" label="工厂" prop="factoryId">
            <el-select v-model="reportEditor.data.factoryId" :disabled="true" class="report-form-input" placeholder="请选择工厂">
              <el-option v-for="factory in availableFactories" :key="factory.id" :label="factory.shortName" :value="factory.id"/>
            </el-select>
          </el-form-item>
          <el-form-item label="款名" prop="styleName">
            <span>{{ plan.style?.styleName || '-' }}</span>
          </el-form-item>
          <el-form-item label="颜色" prop="color">
            <el-input v-model="reportEditor.data.color" :disabled="!canEdit" class="report-form-input" maxlength="50" placeholder="请输入颜色"/>
          </el-form-item>
          <el-form-item label="生产班组" prop="productionTeam">
            <el-input v-model="reportEditor.data.productionTeam" :disabled="!canEdit" class="report-form-input" maxlength="50" placeholder="请输入生产班组"/>
          </el-form-item>
          <el-form-item label="在册人数" prop="registeredCount">
            <el-input v-model.number="reportEditor.data.registeredCount" :disabled="!canEdit" class="report-form-input" placeholder="请输入在册人数" type="number"/>
          </el-form-item>
          <el-form-item label="出勤人数" prop="attendanceCount">
            <el-input v-model.number="reportEditor.data.attendanceCount" :disabled="!canEdit" class="report-form-input" placeholder="请输入出勤人数" type="number"/>
          </el-form-item>
          <el-form-item label="裁剪数量" prop="additionalQuantity">
            <el-input v-model.number="reportEditor.data.additionalQuantity" :disabled="!canEdit" class="report-form-input" placeholder="请输入裁剪数量" type="number"/>
          </el-form-item>
          <el-form-item label="上线数量" prop="onlineQuantity">
            <el-input v-model.number="reportEditor.data.onlineQuantity" :disabled="!canEdit" class="report-form-input" placeholder="请输入上线数量" type="number"/>
          </el-form-item>
          <el-form-item label="下线数量" prop="offlineQuantity">
            <el-input v-model.number="reportEditor.data.offlineQuantity" :disabled="!canEdit" class="report-form-input" placeholder="请输入下线数量" type="number"/>
          </el-form-item>
          <el-form-item label="整熨数量" prop="ironingQuantity">
            <el-input v-model.number="reportEditor.data.ironingQuantity" :disabled="!canEdit" class="report-form-input" placeholder="请输入整熨数量" type="number"/>
          </el-form-item>
          <el-form-item label="包装数量" prop="packagingQuantity">
            <el-input v-model.number="reportEditor.data.packagingQuantity" :disabled="!canEdit" class="report-form-input" placeholder="请输入包装数量" type="number"/>
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model="reportEditor.data.remark" :disabled="!canEdit" :rows="3" class="report-form-textarea" maxlength="500" placeholder="请输入备注" show-word-limit type="textarea"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="flex justify-end space-x-2 pt-4 mt-4">
        <el-button @click="handleClose">取消</el-button>
        <el-button v-if="reportEditor.isEdit && canEdit" :icon="Delete" type="danger" @click="handleDelete">删除</el-button>
        <el-button :disabled="!canSave" :icon="Save" :loading="reportEditor.isWriting" type="primary" @click="handleSave">{{ reportEditor.isEdit ? '更新' : '保存' }}</el-button>
      </div>
    </div>
  </app-window>
</template>

<script lang="ts" setup>
import {computed, useTemplateRef, watch} from "vue";
import {Delete, Save} from "@icon-park/vue-next";
import AppWindow from "@/framework/component/AppWindow.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import type {FormInstance} from "element-plus";
import type { ProductionReportDto } from "@/application/model/dto/ProductionReportDto"
import type { ProductionRequestDto } from "@/application/model/dto/ProductionRequestDto"
import type { FactoryDto } from "@/application/model/dto/FactoryDto"
import productionReportApi from "@/application/api/productionReportApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import dayjs from "dayjs";

const props = defineProps<{
  plan: ProductionRequestDto;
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
    additionalQuantity: 0,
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
