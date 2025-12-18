<template>
  <div class="p-4 bg-blue-50">
    <app-panel title="排产记录" :icon="List">
      <template #buttons>
        <el-button type="primary" :icon="Plus" @click="handleAdd" :disabled="!planId">新增排产</el-button>
      </template>

      <el-table :data="schedules" border empty-text="暂无排产记录" native-scrollbar show-overflow-tooltip row-key="id">
        <el-table-column label="ID" prop="id" width="80" align="right"/>
        <el-table-column label="工厂" width="200" v-slot="{row}">
          <span v-if="row.factory?.name">{{ row.factory.name }}</span>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column label="工厂简称" width="120" v-slot="{row}">
          <span v-if="row.factory?.shortName">{{ row.factory.shortName }}</span>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ProductionScheduleStatus)"/>
        <el-table-column label="总排产数量" prop="quantity" width="120" align="right" :formatter="appGridFormatter.number(2)"/>
        <el-table-column label="排产明细数量" width="120" align="right" v-slot="{row}">
          <span>{{ row.items?.length || 0 }}</span>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right" v-slot="{row}">
          <el-button-group>
            <el-button type="primary" :icon="Edit" @click="handleEdit(row)" :disabled="!productionScheduleService.canEdit(row)" size="small">编辑</el-button>
            <el-button type="success" :icon="Check" @click="handleSubmit(row)" :disabled="!productionScheduleService.canSubmit(row)" size="small">提交</el-button>
            <el-button type="warning" :icon="Close" @click="handleCancel(row)" :disabled="!productionScheduleService.canCancel(row)" size="small">撤销</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete(row)" :disabled="!productionScheduleService.canDelete(row)" size="small">删除</el-button>
          </el-button-group>
        </el-table-column>
      </el-table>

    </app-panel>

    <el-dialog v-model="showEditDialog" :title="editingSchedule?.id ? '编辑排产记录' : '新增排产记录'" width="800px" :close-on-click-modal="false">
      <el-form ref="scheduleFormRef" :model="scheduleForm" :rules="scheduleFormRules" label-width="120px">
        <el-form-item label="工厂" prop="factoryId">
          <factory-select v-model="scheduleForm.factoryId" placeholder="请选择工厂" style="width: 100%"/>
        </el-form-item>
        <el-form-item label="排产明细">
          <el-table :data="scheduleForm.items" border style="width: 100%">
            <el-table-column label="生产需求" width="200" v-slot="{row, $index}">
              <el-select v-model="row.planItemId" placeholder="请选择生产需求" clearable style="width: 100%" @change="handlePlanItemChange($index)">
                <el-option v-for="item in availablePlanItems" :key="item.id" :value="item.id" :label="getPlanItemLabel(item)"/>
              </el-select>
            </el-table-column>
            <el-table-column label="排产数量" prop="quantity" width="150">
              <template #default="{row}">
                <el-input-number v-model="row.quantity" :precision="2" :min="0" :step="1" style="width: 100%"/>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" align="center">
              <template #default="{row, $index}">
                <el-button type="danger" :icon="Delete" @click="removeScheduleItem($index)" size="small" text>删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-button type="primary" :icon="Plus" @click="addScheduleItem" class="mt-2">添加明细</el-button>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import {ref, computed, useTemplateRef} from "vue";
import {List, Plus, Edit, Delete, Check, Close} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import type ProductionScheduleItemDto from "@/application/model/dto/ProductionScheduleItemDto.ts";
import type ProductionPlanItemDto from "@/application/model/dto/ProductionPlanItemDto.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import productionPlanApi from "@/application/api/productionPlanApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import FactorySelect from "@/application/view/component/select/FactorySelect.vue";
import ProductionScheduleStatus from "@/application/model/enums/ProductionScheduleStatus.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import productionScheduleService from "@/application/service/ProductionScheduleService.ts";
import type {FormInstance, FormRules} from "element-plus";

const props = defineProps<{
  schedules?: ProductionScheduleDto[];
  planId?: number;
  planItems?: ProductionPlanItemDto[];
}>()

const emits = defineEmits(['refresh']);

const showEditDialog = ref(false);
const editingSchedule = ref<ProductionScheduleDto | null>(null);
const saving = ref(false);
const scheduleFormRef = useTemplateRef<FormInstance>('scheduleFormRef');

const scheduleForm = ref<ProductionScheduleDto>({
  factoryId: undefined,
  items: []
});

const scheduleFormRules: FormRules = {
  factoryId: [{required: true, message: '请选择工厂', trigger: 'change'}]
};

const availablePlanItems = computed(() => {
  return props.planItems || [];
});

const getPlanItemLabel = (item: ProductionPlanItemDto) => {
  if (!item.salesOrderItem) {
    return `需求ID: ${item.id}`;
  }
  const so = item.salesOrderItem;
  return `${so.color || '-'} / ${so.size || '-'} (需求: ${item.demand || 0}, 已排: ${item.scheduled || 0})`;
};


const handleAdd = () => {
  editingSchedule.value = null;
  scheduleForm.value = {
    factoryId: undefined,
    items: []
  };
  showEditDialog.value = true;
};

const handleEdit = (schedule: ProductionScheduleDto) => {
  editingSchedule.value = schedule;
  scheduleForm.value = {
    id: schedule.id,
    factoryId: schedule.factoryId,
    items: schedule.items ? schedule.items.map(item => ({
      id: item.id,
      planItemId: item.planItemId,
      quantity: item.quantity
    })) : []
  };
  showEditDialog.value = true;
};

const addScheduleItem = () => {
  if (!scheduleForm.value.items) {
    scheduleForm.value.items = [];
  }
  scheduleForm.value.items.push({
    planItemId: undefined,
    quantity: 0
  });
};

const removeScheduleItem = (index: number) => {
  if (scheduleForm.value.items) {
    scheduleForm.value.items.splice(index, 1);
  }
};

const handlePlanItemChange = (index: number) => {
  const item = scheduleForm.value.items?.[index];
  if (item && !item.quantity) {
    const planItem = availablePlanItems.value.find(p => p.id === item.planItemId);
    if (planItem) {
      const remaining = (planItem.demand || 0) - (planItem.scheduled || 0);
      item.quantity = Math.max(0, remaining);
    }
  }
};

const handleSave = async () => {
  if (!scheduleFormRef.value) return;
  try {
    await scheduleFormRef.value.validate();
    if (!scheduleForm.value.items || scheduleForm.value.items.length === 0) {
      Notifier.messageWarning('请至少添加一条排产明细');
      return;
    }
    if (!props.planId) {
      Notifier.messageError('生产计划ID不存在');
      return;
    }
    saving.value = true;
    const saved = await productionPlanApi.saveSchedule(props.planId, scheduleForm.value);
    Notifier.messageSuccess(editingSchedule.value?.id ? '排产记录已更新' : '排产记录已创建');
    showEditDialog.value = false;
    emits('refresh');
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存排产记录失败:', e);
      Notifier.messageError('保存失败: ' + (e as Error).message);
    }
  } finally {
    saving.value = false;
  }
};

const handleDelete = async (schedule: ProductionScheduleDto) => {
  try {
    await Notifier.messageConfirm('确认删除该排产记录吗？');
    await productionPlanApi.deleteSchedule(schedule.id!);
    Notifier.messageSuccess('排产记录已删除');
    emits('refresh');
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除排产记录失败:', e);
    }
  }
};

const handleSubmit = async (schedule: ProductionScheduleDto) => {
  try {
    await Notifier.messageConfirm('确认提交该排产记录吗？提交后将生效并更新生产计划的排产数量。');
    await productionPlanApi.submitSchedule(schedule.id!);
    Notifier.messageSuccess('排产记录已提交');
    emits('refresh');
  } catch (e) {
    if (e !== 'cancel') {
      console.error('提交排产记录失败:', e);
    }
  }
};

const handleCancel = async (schedule: ProductionScheduleDto) => {
  try {
    await Notifier.messageConfirm('确认撤销该排产记录吗？撤销后将重新计算生产计划的排产数量。');
    await productionPlanApi.cancelSchedule(schedule.id!);
    Notifier.messageSuccess('排产记录已撤销');
    emits('refresh');
  } catch (e) {
    if (e !== 'cancel') {
      console.error('撤销排产记录失败:', e);
    }
  }
};
</script>
