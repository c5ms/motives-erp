<template>
  <el-drawer v-model="visible" :title="scheduleEditor.isEdit ? `编辑排产 #${scheduleEditor.data.id}` : '新建排产'" append-to-body size="700px" @close="handleClose">
    <div v-if="scheduleEditor.data" class="h-full flex flex-col p-4">
      <el-form ref="scheduleFormRef" :model="scheduleEditor.data" class="flex-1 overflow-y-auto space-y-4" label-width="7em" @submit.prevent>
        <el-form-item :rules="[{required: true, message: '请选择工厂', trigger: 'change'}]" label="生产工厂" prop="factoryId">
          <factory-select v-if="scheduleEditor.isCreate" v-model="scheduleEditor.data.factoryId" :disabled="scheduleEditor.isEdit || !canSchedule" placeholder="请选择工厂"/>
          <span v-else>{{ scheduleEditor.data.factory?.shortName || '-' }}</span>
        </el-form-item>
        <el-form-item :rules="[{required: true, message: '请选择工厂交期', trigger: 'change'}]" label="工厂交期" prop="deliveryDate">
          <el-date-picker v-model="scheduleEditor.data.deliveryDate" :disabled="scheduleEditor.isEdit || !canSchedule" format="YYYY-MM-DD" placeholder="选择交期" type="date" value-format="YYYY-MM-DD"/>
        </el-form-item>
        <el-form-item label="加工费币种" prop="currency">
          <app-dict-select v-model="scheduleEditor.data.currency" :dictionary="bizDictionary.Currency" :disabled="scheduleEditor.isEdit || !canSchedule" placeholder="请选择币种"/>
        </el-form-item>
        <el-form-item label="加工费单价" prop="unitPrice">
          <el-input type="number" v-model="scheduleEditor.data.unitPrice" :controls="false" :disabled="scheduleEditor.isEdit || !canSchedule" :min="0" :precision="2" placeholder="请输入单价" style="width: 100%"/>
        </el-form-item>
        <el-form-item :rules="[{required: true, message: '请输入排产数量', trigger: 'blur'}]" label="排产数量" prop="quantity">
          <el-input-number v-model="scheduleEditor.data.quantity" :controls="false" :disabled="scheduleEditor.isEdit || !canSchedule" :min="0" :precision="0" placeholder="请输入排产数量" style="width: 100%"/>
        <el-form-item v-if="scheduleEditor.data.items && scheduleEditor.data.items.length > 0" label="排产项目">
          <el-table :data="scheduleEditor.data.items" border stripe>
            <el-table-column align="center" class-name="font-semibold" label="#" prop="bulkOrderItem.id" width="100"/>
            <el-table-column align="center" class-name="font-semibold" label="颜色" prop="bulkOrderItem.color" width="100"/>
            <el-table-column align="right" class-name="text-gray-600" label="订单数量" prop="bulkOrderItem.totalQuantity" width="80"/>
            <el-table-column align="right" class-name="text-blue-500" label="已排数量" prop="planItem.scheduled" width="80"/>
            <el-table-column v-slot="{row}" align="right" class-name="text-orange-600 font-semibold" label="待排数量" width="80">
              {{ (row.planItem?.demand || 0) - (row.planItem?.scheduled || 0) }}
            </el-table-column>
            <el-table-column align="left" label="排产数量" min-width="80" prop="quantity">
              <template #header>
                <div class="flex justify-between">
                  <span>排产数量</span>
                  <el-button :disabled="!canSchedule" :icon="UpSquare" :loading="scheduleEditor.isWriting" text @click="handleMaxSchedule">全量排产</el-button>
                </div>
              </template>
              <template #default="{row}">
                <el-input v-model.number="row.quantity" :disabled="!canSchedule" placeholder="请输入排产数量" type="number"/>
              </template>
            </el-table-column>
          </el-table>
          <production-schedule-item-stat-line v-if="scheduleEditor.data.items && scheduleEditor.data.items.length > 0" :currency="scheduleEditor.data.currency" :items="scheduleEditor.data.items" :unit-price="scheduleEditor.data.unitPrice"/>
        </el-form-item>
      </el-form>
      <div class="flex justify-end space-x-2 pt-4">
        <el-button @click="handleClose">取消</el-button>
        <el-button v-if="scheduleEditor.isEdit && permissions.delete(scheduleEditor.data)" :icon="Delete" type="danger" @click="handleDelete">删除</el-button>
        <el-button v-if="canSchedule" :icon="Save" :loading="scheduleEditor.isWriting" type="primary" @click="handleSave">{{ scheduleEditor.isEdit ? '更新' : '保存' }}</el-button>
      </div>
    </div>
  </el-drawer>
</template>

<script lang="ts" setup>
import {computed, useTemplateRef, watch} from "vue";
import {Delete, Save} from "@icon-park/vue-next";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import type {FormInstance} from "element-plus";
import FactorySelect from "@/application/view/support/select/FactorySelect.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import ProductionScheduleService from "@/application/service/ProductionScheduleService.ts";
import ProductionPlanService from "@/application/service/ProductionPlanService.ts";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto.ts";
import productionScheduleApi from "@/application/api/productionScheduleApi.ts";
import Notifier from "@/framework/util/Notifier.ts";

const props = defineProps<{
  plan: ProductionPlanDto;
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

const scheduleEditor = useDataEditor<ProductionScheduleDto>();
const scheduleFormRef = useTemplateRef<FormInstance>('scheduleFormRef');

const canSchedule = computed(() => {
  return ProductionPlanService.canSchedule(props.plan);
});

const permissions = {
  delete(schedule: ProductionScheduleDto) {
    return canSchedule.value && ProductionScheduleService.canDelete(schedule);
  }
};

const handleClose = () => {
  visible.value = false;
  scheduleEditor.close();
};



const handleSave = async () => {
  if (!scheduleFormRef.value) return;
  if (!canSchedule.value) {
    Notifier.messageWarning('生产计划已排产完成，不允许保存排产');
    return;
  }
  try {
    await scheduleFormRef.value.validate();
    if (!props.plan?.id) {
      Notifier.messageError('生产计划ID不存在');
      return;
    }
    if (!scheduleEditor.data.quantity || scheduleEditor.data.quantity <= 0) {
      Notifier.messageWarning('请输入排产数量');
      return;
    }

    const scheduleDataToSave = {
      ...scheduleEditor.data,
    };

    scheduleEditor.startWriting();
    const saved = await productionScheduleApi.saveSchedule(props.plan.id, scheduleDataToSave);
    if (saved) {
      scheduleEditor.merge(saved);
    }
    Notifier.messageSuccess(scheduleEditor.isEdit ? '排产记录已更新' : '排产记录已创建');
    handleClose();
    emits('saved');
  } finally {
    scheduleEditor.finishWriting();
  }
};

const handleDelete = async () => {
  if (!scheduleEditor.data.id) {
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该排产记录吗？');
    await productionScheduleApi.deleteSchedule(scheduleEditor.data.id);
    Notifier.messageSuccess('删除成功');
    handleClose();
    emits('deleted');
  } catch (error) {
    console.error('删除排产失败:', error);
  }
};

const openNew = () => {
  const totalDemand = props.plan.demand || 0;
  const totalScheduled = props.plan.scheduled || 0;
  const pendingQty = Math.max(0, totalDemand - totalScheduled);

  scheduleEditor.edit({
    factoryId: undefined,
    currency: undefined,
    unitPrice: undefined,
    quantity: pendingQty,
  } as ProductionScheduleDto);
  visible.value = true;
};

const openEdit = (schedule: ProductionScheduleDto) => {
  scheduleEditor.edit(schedule);
  visible.value = true;
};

defineExpose({
  openNew,
  openEdit
});

watch(visible, (newVal) => {
  if (!newVal) {
    scheduleEditor.close();
  }
});
</script>
