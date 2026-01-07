<template>
  <app-window v-model="visible" :title="reportEditor.isEdit ? `编辑日报 #${reportEditor.data.id}` : '新建日报'" width="800px" height="600px" @close="handleClose">
    <div v-if="reportEditor.data" class="h-full flex flex-col p-4">
      <el-form ref="reportFormRef" :model="reportEditor.data" label-width="7em" @submit.prevent class="flex-1 overflow-y-auto space-y-4">
        <div class="grid grid-cols-2 gap-x-4 gap-y-2">
          <el-form-item label="日期" prop="reportDate" :rules="[{required: true, message: '请选择日报日期', trigger: 'change'}]">
            <el-date-picker v-model="reportEditor.data.reportDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日报日期" :disabled="reportEditor.isEdit || !canEdit" class="report-form-input" style="width: 200px;"/>
          </el-form-item>
          <el-form-item label="工厂" prop="factoryId" :rules="[{required: true, message: '请选择工厂', trigger: 'change'}]">
            <el-select v-model="reportEditor.data.factoryId" placeholder="请选择工厂" :disabled="reportEditor.isEdit || !canEdit" class="report-form-input">
              <el-option v-for="factory in availableFactories" :key="factory.id" :label="factory.shortName" :value="factory.id"/>
            </el-select>
          </el-form-item>
          <el-form-item label="颜色" prop="selectedColor">
            <el-select v-model="reportEditor.data.selectedColor" placeholder="不选择颜色（默认）" clearable :disabled="!canEdit" class="report-form-input">
              <el-option v-for="color in availableColors" :key="color" :label="color" :value="color"/>
            </el-select>
          </el-form-item>
          <el-form-item label="生产数量" prop="quantity" :rules="[{required: true, message: '请输入生产数量', trigger: 'blur'}]">
            <el-input-number v-model="reportEditor.data.quantity" :step="1" :min="0" :disabled="!canEdit" placeholder="请输入生产数量" class="report-form-input"/>
          </el-form-item>
          <el-form-item label="B品数量" prop="defectiveQuantity">
            <el-input-number v-model="reportEditor.data.defectiveQuantity" :step="1" :min="0" :disabled="!canEdit" placeholder="请输入B品数量" class="report-form-input"/>
          </el-form-item>
          <el-form-item label="放料日期" prop="materialReleaseDate">
            <el-date-picker v-model="reportEditor.data.materialReleaseDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择放料日期" :disabled="!canEdit" class="report-form-input" style="width: 200px;"/>
          </el-form-item>
          <el-form-item label="投产日期" prop="productionStartDate">
            <el-date-picker v-model="reportEditor.data.productionStartDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择投产日期" :disabled="!canEdit" class="report-form-input" style="width: 200px;"/>
          </el-form-item>
          <el-form-item label="生产班组" prop="productionTeam">
            <el-input v-model="reportEditor.data.productionTeam" :disabled="!canEdit" placeholder="请输入生产班组" maxlength="50" class="report-form-input"/>
          </el-form-item>
          <el-form-item label="在册人数" prop="registeredCount">
            <el-input-number v-model="reportEditor.data.registeredCount" :step="1" :min="0" :disabled="!canEdit" placeholder="请输入在册人数" class="report-form-input"/>
          </el-form-item>
          <el-form-item label="出勤人数" prop="attendanceCount">
            <el-input-number v-model="reportEditor.data.attendanceCount" :step="1" :min="0" :disabled="!canEdit" placeholder="请输入出勤人数" class="report-form-input"/>
          </el-form-item>
          <el-form-item label="裁剪数量" prop="cuttingQuantity">
            <el-input-number v-model="reportEditor.data.cuttingQuantity" :step="1" :min="0" :disabled="!canEdit" placeholder="请输入裁剪数量" class="report-form-input"/>
          </el-form-item>
          <el-form-item label="上线数量" prop="onlineQuantity">
            <el-input-number v-model="reportEditor.data.onlineQuantity" :step="1" :min="0" :disabled="!canEdit" placeholder="请输入上线数量" class="report-form-input"/>
          </el-form-item>
          <el-form-item label="下线数量" prop="offlineQuantity">
            <el-input-number v-model="reportEditor.data.offlineQuantity" :step="1" :min="0" :disabled="!canEdit" placeholder="请输入下线数量" class="report-form-input"/>
          </el-form-item>
          <el-form-item label="成品数量" prop="finishedQuantity">
            <el-input-number v-model="reportEditor.data.finishedQuantity" :step="1" :min="0" :disabled="!canEdit" placeholder="请输入成品数量" class="report-form-input"/>
          </el-form-item>
          <el-form-item label="整熨数量" prop="ironingQuantity">
            <el-input-number v-model="reportEditor.data.ironingQuantity" :step="1" :min="0" :disabled="!canEdit" placeholder="请输入整熨数量" class="report-form-input"/>
          </el-form-item>
          <el-form-item label="包装数量" prop="packagingQuantity">
            <el-input-number v-model="reportEditor.data.packagingQuantity" :step="1" :min="0" :disabled="!canEdit" placeholder="请输入包装数量" class="report-form-input"/>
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
import type ProductionReportItemDto from "@/application/model/dto/ProductionReportItemDto.ts";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto.ts";
import type FactoryDto from "@/application/model/dto/FactoryDto.ts";
import productionReportApi from "@/application/api/productionReportApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import dayjs from "dayjs";

const props = defineProps<{
  plan: ProductionPlanDto;
  availableFactories: FactoryDto[];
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

const reportEditor = useDataEditor<ProductionReportDto & {selectedColor?: string}>();
const reportFormRef = useTemplateRef<FormInstance>('reportFormRef');

const canEdit = computed(() => {
  return props.plan && !props.plan.productionCompleted;
});

const canSave = computed(() => {
  return canEdit.value && reportEditor.data.reportDate && reportEditor.data.factoryId && reportEditor.data.quantity != null && reportEditor.data.quantity > 0;
});

const availableColors = computed(() => {
  if (!props.plan.items) return [];
  const colors = new Set<string>();
  props.plan.items.forEach(item => {
    if (item.bulkOrderItem?.color) {
      colors.add(item.bulkOrderItem.color);
    }
  });
  return Array.from(colors).sort();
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
    if (!reportEditor.data.quantity || reportEditor.data.quantity <= 0) {
      Notifier.messageWarning('请输入生产数量');
      return;
    }
    const saveData = {...reportEditor.data} as ProductionReportDto & {selectedColor?: string};
    const selectedColor = (saveData as any).selectedColor;
    let targetPlanItem = props.plan.items?.[0];
    if (selectedColor) {
      const selectedPlanItem = props.plan.items?.find(item => item.bulkOrderItem?.color === selectedColor);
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
    emits('saved');
    handleClose();
  } catch (error) {
    console.error('保存日报失败:', error);
    Notifier.messageError('保存日报失败');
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
    factoryId: props.availableFactories[0]?.id,
    selectedColor: undefined,
    quantity: 0,
    defectiveQuantity: 0,
    materialReleaseDate: undefined,
    productionStartDate: undefined,
    productionTeam: undefined,
    registeredCount: 0,
    attendanceCount: 0,
    cuttingQuantity: 0,
    onlineQuantity: 0,
    offlineQuantity: 0,
    finishedQuantity: 0,
    ironingQuantity: 0,
    packagingQuantity: 0,
    remark: '',
    items: []
  } as ProductionReportDto & {selectedColor?: string});
  visible.value = true;
};

const openEdit = (report: ProductionReportDto) => {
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

.report-form-input :deep(.el-input),
.report-form-input :deep(.el-select),
.report-form-input :deep(.el-input-number) {
  width: 200px !important;
  max-width: 200px !important;
  min-width: 200px !important;
  box-sizing: border-box;
}

.report-form-input :deep(.el-select .el-input__wrapper) {
  width: 200px !important;
  max-width: 200px !important;
  min-width: 200px !important;
  box-sizing: border-box;
}

.report-form-input :deep(.el-input-number .el-input__wrapper) {
  width: 200px !important;
  max-width: 200px !important;
  min-width: 200px !important;
  box-sizing: border-box;
}

.report-form-input :deep(.el-date-editor) {
  width: 200px !important;
  min-width: 200px !important;
  max-width: 200px !important;
  box-sizing: border-box;
}

.report-form-input :deep(.el-date-editor.el-input) {
  width: 200px !important;
  min-width: 200px !important;
  max-width: 200px !important;
  box-sizing: border-box;
}

.report-form-input :deep(.el-date-editor .el-input__wrapper) {
  width: 200px !important;
  min-width: 200px !important;
  max-width: 200px !important;
  box-sizing: border-box;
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

.report-form-textarea :deep(.el-textarea__inner) {
  width: 100%;
}
</style>
