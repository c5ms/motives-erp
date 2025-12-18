<template>
  <div class="p-4">
    <app-panel title="排产记录" :icon="List">
      <template #buttons>
        <el-button type="primary" :icon="Plus" @click="handleAdd" :disabled="!plan?.id">新增排产</el-button>
      </template>

      <el-table :data="plan.schedules" border empty-text="暂无排产记录" native-scrollbar show-overflow-tooltip row-key="id">
        <el-table-column type="expand" width="50" v-slot="{row}">
          <div class="p-4  float-right">
            <el-table :data="row.items" border style="width: 100%">
              <el-table-column label="颜色" prop="salesOrderItem.color" width="100"/>
              <el-table-column label="尺码" prop="salesOrderItem.size" width="80"/>
              <el-table-column label="订单数量" prop="salesOrderItem.totalQuantity" width="100" align="right"/>
              <el-table-column label="已排数量" prop="planItem.scheduled" width="100" align="right"/>
              <el-table-column label="排产数量" prop="quantity" width="185">
                <template #default="{row}">
                  <el-input-number v-model="row.quantity" :step="1"/>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-table-column>
        <el-table-column label="ID" prop="id" width="60" />
        <el-table-column label="工厂" prop="factory.name" width="200" :formatter="appGridFormatter.link(handleEdit)"/>
        <el-table-column label="工厂简称" prop="factory.shortName" width="120" />
        <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ProductionScheduleStatus)"/>
        <el-table-column label="排产数量" prop="quantity" width="120" align="right" :formatter="appGridFormatter.number(2)"/>
        <el-table-column label="操作" width="200" align="center" fixed="right" v-slot="{row}">
          <el-button-group>
            <el-button v-if="productionScheduleService.canEdit(row)" type="primary" :icon="Edit" @click="handleEdit(row)" size="small">修改</el-button>
            <el-button v-if="productionScheduleService.canSubmit(row)" type="success" :icon="Check" @click="handleSubmit(row)" size="small">提交</el-button>
            <el-button v-if="productionScheduleService.canCancel(row)" type="warning" :icon="Close" @click="handleCancel(row)" size="small">撤销</el-button>
            <el-button v-if="productionScheduleService.canDelete(row)" type="danger" :icon="Delete" @click="handleDelete(row)" size="small">删除</el-button>
          </el-button-group>
        </el-table-column>
      </el-table>
    </app-panel>

    <app-editor-window width="800px" height="500px" :editor="scheduleEditor" title="排产记录">
      <app-editor-view :editor="scheduleEditor" @save="saveSchedule" show-logs>
        <template #buttons>
          <el-button-group>
            <el-button :loading="scheduleEditor.isWriting" @click="saveSchedule"  :icon="Save" :disabled="!productionScheduleService.canEdit(scheduleEditor.data)">保存排产</el-button>
          </el-button-group>
        </template>
        <div class="px-4">
          <el-form ref="scheduleFormRef" :model="scheduleEditor.data" @submit.prevent label-width="6em">
            <el-form-item label="生产工厂" prop="factoryId" :rules="[{required: true, message: '请选择工厂', trigger: 'change'}]">
              <factory-select v-model="scheduleEditor.data.factoryId" placeholder="请选择工厂" style="width: 100%"/>
            </el-form-item>
            <el-table :data="scheduleEditor.data.items" border style="width: 100%">
              <el-table-column label="颜色" prop="salesOrderItem.color" width="100"/>
              <el-table-column label="尺码" prop="salesOrderItem.size" width="80"/>
              <el-table-column label="订单数量" prop="salesOrderItem.totalQuantity" width="100" align="right"/>
              <el-table-column label="已排数量" prop="planItem.scheduled" width="100" align="right"/>
              <el-table-column label="排产数量" prop="quantity" width="200">
                <template #default="{row}">
                  <el-input-number v-model="row.quantity" :step="1"/>
                </template>
              </el-table-column>
            </el-table>
          </el-form>
        </div>
      </app-editor-view>
    </app-editor-window>
  </div>
</template>

<script setup lang="ts">
import Notifier from "@/framework/util/Notifier.ts";
import {useTemplateRef} from "vue";
import {Check, Close, Delete, Edit, List, Plus, Save} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import type ProductionScheduleItemDto from "@/application/model/dto/ProductionScheduleItemDto.ts";
import type ProductionPlanItemDto from "@/application/model/dto/ProductionPlanItemDto.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import productionPlanApi from "@/application/api/productionPlanApi.ts";
import FactorySelect from "@/application/view/component/select/FactorySelect.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import productionScheduleService from "@/application/service/ProductionScheduleService.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import type {FormInstance} from "element-plus";

import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto.ts";
import ProductionScheduleStatus from "@/application/model/enums/ProductionScheduleStatus.ts";

const props = defineProps<{
  plan: ProductionPlanDto;
}>()

const emits = defineEmits(['refresh']);

const scheduleEditor = useDataEditor<ProductionScheduleDto>();
const scheduleFormRef = useTemplateRef<FormInstance>('scheduleFormRef');

const handleAdd = () => {
  const items = props.plan.items?.map((planItem: ProductionPlanItemDto) => ({
    planItemId: planItem.id,
    salesOrderItemId: planItem.salesOrderItemId,
    salesOrderItem: planItem.salesOrderItem,
    planItem: planItem,
    quantity: (planItem.demand || 0) - (planItem.scheduled || 0)
  } as ProductionScheduleItemDto))

  scheduleEditor.edit({
    factoryId: undefined,
    status: ProductionScheduleStatus.DRAFT.name,
    items: items
  });
};

const handleEdit = (schedule: ProductionScheduleDto) => {
  scheduleEditor.edit(schedule);
};

const saveSchedule = async () => {
  if (!scheduleFormRef.value) return;
  try {
    await scheduleFormRef.value.validate();
    if (!scheduleEditor.data.items || scheduleEditor.data.items.length === 0) {
      Notifier.messageWarning('没有可排产的项目');
      return;
    }
    const hasQuantity = scheduleEditor.data.items.some(item => (item.quantity || 0) > 0);
    if (!hasQuantity) {
      Notifier.messageWarning('请至少设置一条排产数量大于0的明细');
      return;
    }
    if (!props.plan?.id) {
      Notifier.messageError('生产计划ID不存在');
      return;
    }
    scheduleEditor.startWriting();
    const itemsToSave = scheduleEditor.data.items.filter(item => (item.quantity || 0) > 0);
    const saved = await productionPlanApi.saveSchedule(props.plan.id, {
      ...scheduleEditor.data,
      items: itemsToSave
    });
    scheduleEditor.merge(saved);
    Notifier.messageSuccess(scheduleEditor.data.id ? '排产记录已更新' : '排产记录已创建');
    emits('refresh');
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存排产记录失败:', e);
      scheduleEditor.addError(e as Error);
    }
  } finally {
    scheduleEditor.finishWriting();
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
